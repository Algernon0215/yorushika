package com.onlinemall.search.web;

import com.onlinemall.common.api.R;
import com.onlinemall.search.dto.SearchProductPageView;
import com.onlinemall.search.dto.SearchSuggestItem;
import com.onlinemall.search.service.ProductSearchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST 控制器，对外暴露 mall-search 相关 HTTP API（经网关路由）。
 * <p>所属模块：搜索服务：Elasticsearch 商品检索与联想、全量重建索引。
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchProductController {

    private final ProductSearchService productSearchService;

    /**
     * 商品关键字分页搜索（Elasticsearch）。
     */
    @GetMapping("/products")
    public R<SearchProductPageView> searchProducts(
            @RequestParam("q") String q,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size) {
        return R.ok(productSearchService.search(q, page, size));
    }

    /** 商品名 completion 前缀联想（不含拼音）；{@code q} 为空时返回空列表。 */
    @GetMapping("/suggest")
    public R<List<SearchSuggestItem>> suggest(
            @RequestParam(value = "q", required = false, defaultValue = "") String q,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return R.ok(productSearchService.suggest(q, limit));
    }
}
