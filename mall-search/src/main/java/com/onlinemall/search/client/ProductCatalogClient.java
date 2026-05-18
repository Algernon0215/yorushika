package com.onlinemall.search.client;

import com.onlinemall.common.api.R;
import com.onlinemall.common.dto.MallProductItem;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Feign 拉取 mall-product 上架商品构建索引。
 * <p>所属模块：搜索服务：Elasticsearch 商品检索与联想、全量重建索引。
 */
@FeignClient(name = "mall-product", contextId = "searchProductCatalog", path = "/api/product/internal")
public interface ProductCatalogClient {

    @GetMapping("/search-index")
    /**
     * 业务方法：fetchSearchIndex。
     */
    R<List<MallProductItem>> fetchSearchIndex(@RequestHeader("X-Mall-Product-Internal") String productInternalSecret);
}
