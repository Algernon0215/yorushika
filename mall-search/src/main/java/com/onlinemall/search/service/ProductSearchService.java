package com.onlinemall.search.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.mapping.Property;
import co.elastic.clients.elasticsearch._types.mapping.TypeMapping;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.search.CompletionSuggest;
import co.elastic.clients.elasticsearch.core.search.CompletionSuggestOption;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.Suggestion;
import co.elastic.clients.elasticsearch.core.search.TotalHits;
import co.elastic.clients.json.JsonData;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.dto.MallProductItem;
import com.onlinemall.common.exception.BusinessException;
import com.onlinemall.search.client.ProductCatalogClient;
import com.onlinemall.search.config.MallSearchProperties;
import com.onlinemall.search.dto.SearchProductPageView;
import com.onlinemall.search.dto.SearchReindexResult;
import com.onlinemall.search.dto.SearchSuggestItem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * ES 索引维护、商品搜索、completion 联想。
 * <p>所属模块：搜索服务：Elasticsearch 商品检索与联想、全量重建索引。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductSearchService {

    private static final int BULK_CHUNK = 80;

    private final ElasticsearchClient elasticsearchClient;
    private final ObjectMapper objectMapper;
    private final ProductCatalogClient productCatalogClient;
    private final MallSearchProperties searchProperties;

    /**
     * 业务方法：ensureIndex。
     */
    public void ensureIndex() throws IOException {
        String index = searchProperties.getProductIndex();
        boolean exists = elasticsearchClient.indices().exists(e -> e.index(index)).value();
        if (!exists) {
            try {
                elasticsearchClient
                        .indices()
                        .create(c -> c.index(index)
                                .settings(s -> s.numberOfShards("1").numberOfReplicas("0"))
                                .mappings(productMapping()));
                log.info("created elasticsearch index {}", index);
            } catch (ElasticsearchException e) {
                if (!isResourceAlreadyExists(e)) {
                    throw new IOException(e.getMessage(), e);
                }
                log.debug("index {} already exists, skipping create (concurrent or stale exists)", index);
            }
        }
        ensureCompletionMapping(index);
    }

    /**
     * 判断 ResourceAlreadyExists 是否成立。
     */
    private static boolean isResourceAlreadyExists(ElasticsearchException e) {
        return e.error() != null && "resource_already_exists_exception".equals(e.error().type());
    }

    /**
     * 旧索引无 {@code nameCompletion} 时补 mapping；新建索引已在 {@link #productMapping()} 中包含该字段。
     */
    private void ensureCompletionMapping(String index) {
        try {
            if (!elasticsearchClient.indices().exists(e -> e.index(index)).value()) {
                return;
            }
            elasticsearchClient.indices().putMapping(pm -> pm.index(index)
                    .properties("nameCompletion", Property.of(p -> p.completion(c -> c))));
            log.debug("ensured nameCompletion mapping on index {}", index);
        } catch (IOException e) {
            log.warn("putMapping nameCompletion on {}: {}", index, e.getMessage());
        }
    }

    /**
     * 业务方法：productMapping。
     */
    private static TypeMapping productMapping() {
        Property text = Property.of(p -> p.text(t -> t.analyzer("standard")));
        Property keyword = Property.of(p -> p.keyword(k -> k.ignoreAbove(512)));
        return TypeMapping.of(m -> m.properties("id", Property.of(p -> p.long_(l -> l)))
                .properties("name", text)
                .properties("price", Property.of(p -> p.double_(d -> d)))
                .properties("tag", text)
                .properties("coverClass", keyword)
                .properties("coverImage", keyword)
                .properties("stock", Property.of(p -> p.integer(i -> i)))
                .properties("categoryPath", text)
                .properties("salesCount", Property.of(p -> p.integer(i -> i)))
                .properties("ratingPercent", Property.of(p -> p.integer(i -> i)))
                .properties("selfOperated", Property.of(p -> p.boolean_(b -> b)))
                .properties("logisticsBadge", Property.of(p -> p.boolean_(b -> b)))
                .properties("promoLine", text)
                .properties("footerPromo", text)
                .properties("nameCompletion", Property.of(p -> p.completion(c -> c))));
    }

    /** 从 mall-product 拉取上架商品并 bulk 写入 ES（覆盖同 id 文档）。 */
    public SearchReindexResult fullReindexFromProduct() {
        String index = searchProperties.getProductIndex();
        try {
            ensureIndex();
        } catch (IOException e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "创建索引失败: " + e.getMessage());
        }
        R<List<MallProductItem>> r =
                productCatalogClient.fetchSearchIndex(searchProperties.getProductInternalSecret());
        if (r == null || r.getCode() != ResultCode.SUCCESS.getCode() || r.getData() == null) {
            String msg = r != null && r.getMessage() != null ? r.getMessage() : "mall-product 返回异常";
            throw new BusinessException(ResultCode.BAD_REQUEST, "拉取商品目录失败: " + msg);
        }
        List<MallProductItem> items = r.getData();
        if (items.isEmpty()) {
            return new SearchReindexResult(0, index);
        }
        List<BulkOperation> ops = new ArrayList<>(Math.min(items.size(), BULK_CHUNK));
        int total = 0;
        try {
            for (MallProductItem it : items) {
                Map<String, Object> doc = objectMapper.convertValue(it, new TypeReference<>() {});
                attachNameCompletion(doc, it.name());
                ops.add(BulkOperation.of(
                        b -> b.index(i -> i.index(index).id(String.valueOf(it.id())).document(JsonData.of(doc)))));
                if (ops.size() >= BULK_CHUNK) {
                    flushBulk(ops);
                    total += ops.size();
                    ops.clear();
                }
            }
            if (!ops.isEmpty()) {
                flushBulk(ops);
                total += ops.size();
                ops.clear();
            }
            elasticsearchClient.indices().refresh(ref -> ref.index(index));
        } catch (IOException e) {
            log.error("bulk index failed", e);
            throw new BusinessException(ResultCode.BAD_REQUEST, "写入 ES 失败: " + e.getMessage());
        }
        log.info("search reindex done index={} count={}", index, total);
        return new SearchReindexResult(total, index);
    }

    private static final int MAX_COMPLETION_INPUTS = 64;

    /**
     * 业务方法：attachNameCompletion。
     */
    private static void attachNameCompletion(Map<String, Object> doc, String productName) {
        if (productName == null) {
            return;
        }
        String n = productName.trim();
        if (n.isEmpty()) {
            return;
        }
        List<String> inputs = completionInputsFromName(n);
        if (!inputs.isEmpty()) {
            doc.put("nameCompletion", Map.of("input", inputs));
        }
    }

    /** 自每个码点起至句尾的后缀；过长时均匀抽样，避免单文档 input 过多。 */
    private static List<String> completionInputsFromName(String n) {
        List<String> suffixes = new ArrayList<>();
        for (int i = 0; i < n.length(); ) {
            int cp = n.codePointAt(i);
            suffixes.add(n.substring(i));
            i += Character.charCount(cp);
        }
        if (suffixes.size() <= MAX_COMPLETION_INPUTS) {
            return suffixes;
        }
        LinkedHashSet<String> pick = new LinkedHashSet<>();
        pick.add(suffixes.get(0));
        int last = suffixes.size() - 1;
        for (int k = 1; k < MAX_COMPLETION_INPUTS; k++) {
            int idx = k * last / (MAX_COMPLETION_INPUTS - 1);
            pick.add(suffixes.get(idx));
        }
        return List.copyOf(pick);
    }

    /**
     * 商品名前缀联想（completion），仅中文/字面前缀，不含拼音。
     *
     * @param q 用户已输入前缀，trim 后至少 1 个字符才查 ES
     * @param limit 最大条数，限制在 1～20
     */
    public List<SearchSuggestItem> suggest(String q, int limit) {
        String prefix = q == null ? "" : q.trim();
        if (prefix.isEmpty()) {
            return List.of();
        }
        int lim = Math.min(20, Math.max(1, limit));
        String index = searchProperties.getProductIndex();
        try {
            ensureIndex();
        } catch (IOException e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "创建索引失败: " + e.getMessage());
        }
        try {
            SearchResponse<JsonData> resp = elasticsearchClient.search(
                    se -> se.index(index)
                            .size(0)
                            .suggest(su -> su.suggesters(
                                    "productSuggest",
                                    fs -> fs.prefix(prefix)
                                            .completion(c -> c.field("nameCompletion")
                                                    .size(lim)
                                                    .skipDuplicates(true)))),
                    JsonData.class);
            List<SearchSuggestItem> fromEs = extractCompletionSuggest(resp);
            if (!fromEs.isEmpty()) {
                return fromEs;
            }
            return suggestFromProductCatalog(prefix, lim);
        } catch (ElasticsearchException e) {
            log.warn("elasticsearch suggest failed: {}", e.getMessage());
            throw new BusinessException(ResultCode.BAD_REQUEST, "联想服务暂不可用: " + e.getMessage());
        } catch (IOException e) {
            log.warn("elasticsearch suggest failed: {}", e.getMessage());
            throw new BusinessException(ResultCode.BAD_REQUEST, "联想服务暂不可用，请确认 Elasticsearch 已启动且已执行索引重建");
        }
    }

    /**
     * 业务方法：extractCompletionSuggest。
     */
    private static List<SearchSuggestItem> extractCompletionSuggest(SearchResponse<JsonData> resp) {
        var bucket = resp.suggest() == null ? null : resp.suggest().get("productSuggest");
        if (bucket == null || bucket.isEmpty()) {
            return List.of();
        }
        Map<String, SearchSuggestItem> dedupe = new LinkedHashMap<>();
        for (Suggestion<JsonData> suggestion : bucket) {
            if (!suggestion.isCompletion()) {
                continue;
            }
            CompletionSuggest<JsonData> completion = suggestion.completion();
            if (completion == null || completion.options() == null) {
                continue;
            }
            for (CompletionSuggestOption<JsonData> opt : completion.options()) {
                if (opt == null || opt.text() == null || opt.text().isEmpty()) {
                    continue;
                }
                long pid = parseProductId(opt.id());
                String key = pid > 0 ? "id:" + pid : "t:" + opt.text();
                dedupe.putIfAbsent(key, new SearchSuggestItem(pid, opt.text()));
            }
        }
        return List.copyOf(dedupe.values());
    }

    /** ES 无命中或索引未写入 completion 时，从 mall-product 拉目录按商品名包含关键字降级联想。 */
    private List<SearchSuggestItem> suggestFromProductCatalog(String prefix, int lim) {
        try {
            R<List<MallProductItem>> r =
                    productCatalogClient.fetchSearchIndex(searchProperties.getProductInternalSecret());
            if (r == null || r.getCode() != ResultCode.SUCCESS.getCode() || r.getData() == null) {
                return List.of();
            }
            Map<String, SearchSuggestItem> dedupe = new LinkedHashMap<>();
            for (MallProductItem p : r.getData()) {
                if (p.name() == null) {
                    continue;
                }
                String name = p.name().trim();
                if (name.isEmpty() || !name.contains(prefix)) {
                    continue;
                }
                dedupe.putIfAbsent("id:" + p.id(), new SearchSuggestItem(p.id(), name));
                if (dedupe.size() >= lim) {
                    break;
                }
            }
            return new ArrayList<>(dedupe.values());
        } catch (Exception e) {
            log.warn("suggestFromProductCatalog: {}", e.getMessage());
            return List.of();
        }
    }

    /**
     * 业务方法：parseProductId。
     */
    private static long parseProductId(String docId) {
        if (docId == null || docId.isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(docId);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    /**
     * 业务方法：flushBulk。
     */
    private void flushBulk(List<BulkOperation> ops) throws IOException {
        var resp = elasticsearchClient.bulk(BulkRequest.of(b -> b.operations(ops)));
        if (resp.errors()) {
            log.warn("bulk had errors: {}", resp.items().stream()
                    .filter(i -> i.error() != null)
                    .findFirst()
                    .map(i -> i.error().reason())
                    .orElse("unknown"));
        }
    }

    /**
     * 业务方法：search。
     */
    public SearchProductPageView search(String q, int page, int size) {
        String keyword = q == null ? "" : q.trim();
        if (keyword.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "关键词不能为空");
        }
        int p = Math.max(0, page);
        int s = Math.min(50, Math.max(1, size));
        String index = searchProperties.getProductIndex();
        try {
            ensureIndex();
        } catch (IOException e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "创建索引失败: " + e.getMessage());
        }
        try {
            SearchResponse<JsonData> resp = elasticsearchClient.search(
                    se -> se.index(index)
                            .from(p * s)
                            .size(s)
                            .query(query -> query.multiMatch(mm -> {
                                mm.query(keyword)
                                        .fields(
                                                "name^2", "tag", "categoryPath", "promoLine", "footerPromo");
                                if (keyword.length() >= 3) {
                                    mm.fuzziness("AUTO");
                                }
                                return mm;
                            })),
                    JsonData.class);
            TotalHits th = resp.hits().total();
            long total = th == null ? 0L : th.value();
            List<MallProductItem> content = new ArrayList<>();
            for (Hit<JsonData> hit : resp.hits().hits()) {
                if (hit.source() == null) {
                    continue;
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> src = hit.source().to(Map.class);
                content.add(objectMapper.convertValue(src, MallProductItem.class));
            }
            int totalPages = total == 0 ? 0 : (int) Math.ceil(total / (double) s);
            return new SearchProductPageView(content, total, totalPages, p, s);
        } catch (ElasticsearchException e) {
            log.warn("elasticsearch search failed: {}", e.getMessage());
            throw new BusinessException(ResultCode.BAD_REQUEST, "搜索服务暂不可用: " + e.getMessage());
        } catch (IOException e) {
            log.warn("elasticsearch search failed: {}", e.getMessage());
            throw new BusinessException(ResultCode.BAD_REQUEST, "搜索服务暂不可用，请确认 Elasticsearch 已启动且已执行索引重建");
        }
    }
}
