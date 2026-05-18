package com.onlinemall.search.web;

import com.onlinemall.common.api.R;
import com.onlinemall.search.dto.SearchReindexResult;
import com.onlinemall.search.service.ProductSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 搜索管理 API：须携带请求头 {@code X-Mall-Search-Admin}，值与 {@code mall.search.admin-secret} 一致（由
 * {@link com.onlinemall.search.config.SearchAdminAuthInterceptor} 校验）。
 */
@RestController
@RequestMapping("/api/search/admin")
@RequiredArgsConstructor
public class SearchAdminController {

    private final ProductSearchService productSearchService;

    /** 从 mall-product 拉取上架商品并全量写入 ES（覆盖同 id）。 */
    @PostMapping("/reindex")
    /**
     * 业务方法：reindex。
     */
    public R<SearchReindexResult> reindex() {
        return R.ok(productSearchService.fullReindexFromProduct());
    }
}
