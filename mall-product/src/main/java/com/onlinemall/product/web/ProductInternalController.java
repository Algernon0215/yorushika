package com.onlinemall.product.web;

import com.onlinemall.common.api.R;
import com.onlinemall.common.dto.MallProductItem;
import com.onlinemall.product.service.ProductService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST 控制器，对外暴露 mall-product 相关 HTTP API（经网关路由）。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@RestController
@RequestMapping("/api/product/internal")
@RequiredArgsConstructor
public class ProductInternalController {

    private final ProductService productService;

    @GetMapping("/verify/{id}")
    /**
     * 业务方法：verifyForCart。
     */
    public R<MallProductItem> verifyForCart(@PathVariable long id) {
        return productService.verifyForCart(id);
    }

    /** 供 mall-search 全量构建 ES 索引：仅上架商品；须 {@code X-Mall-Product-Internal} 与扣库存内部接口一致。 */
    @GetMapping("/search-index")
    /**
     * 业务方法：catalogForSearchIndex。
     */
    public R<List<MallProductItem>> catalogForSearchIndex() {
        return R.ok(productService.listOnShelf());
    }
}
