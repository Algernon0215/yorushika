package com.onlinemall.demo.web;

import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.dto.MallProductItem;
import com.onlinemall.demo.client.MallProductClient;
import com.onlinemall.demo.dto.SearchSuggestItem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 搜索联想降级：当网关未转发到 mall-search（例如 mall-search 未启动/未注册）时，请求会落到
 * mall-demo 的 {@code /**}，此处提供与 mall-search 同路径的接口，避免 404；数据来自 mall-product
 * 列表，仅按商品名「前缀」匹配（无 ES completion）。
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Slf4j
public class SearchFallbackController {

    private final MallProductClient mallProductClient;

    @GetMapping("/suggest")
    public R<List<SearchSuggestItem>> suggest(
            @RequestParam(value = "q", required = false, defaultValue = "") String q,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        String prefix = q == null ? "" : q.trim();
        if (prefix.isEmpty()) {
            return R.ok(List.of());
        }
        int lim = Math.min(20, Math.max(1, limit));
        try {
            R<List<MallProductItem>> r = mallProductClient.listProducts();
            if (r == null || r.getCode() != ResultCode.SUCCESS.getCode() || r.getData() == null) {
                return R.ok(List.of());
            }
            Map<String, SearchSuggestItem> dedupe = new LinkedHashMap<>();
            for (MallProductItem p : r.getData()) {
                if (p.name() == null) {
                    continue;
                }
                String name = p.name().trim();
                if (name.isEmpty() || !name.startsWith(prefix)) {
                    continue;
                }
                dedupe.putIfAbsent("id:" + p.id(), new SearchSuggestItem(p.id(), name));
                if (dedupe.size() >= lim) {
                    break;
                }
            }
            return R.ok(new ArrayList<>(dedupe.values()));
        } catch (Exception e) {
            log.warn("search suggest fallback: mall-product 不可用: {}", e.getMessage());
            return R.ok(List.of());
        }
    }
}
