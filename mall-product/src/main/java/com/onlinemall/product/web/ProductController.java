package com.onlinemall.product.web;

import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.dto.MallProductItem;
import com.onlinemall.common.dto.StockDecreaseRequest;
import com.onlinemall.product.dto.HomePagePayload;
import com.onlinemall.product.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST 控制器，对外暴露 mall-product 相关 HTTP API（经网关路由）。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /** 首页聚合：分类、轮播、促销卡、上架商品列表。 */
    @GetMapping("/home")
    /**
     * 业务方法：home。
     */
    public R<HomePagePayload> home() {
        return R.ok(productService.loadHomePage());
    }

    /**
     * HTTP GET 接口：listProducts。
     */
    @GetMapping("/products")
    /**
     * 查询 Products 列表。
     */
    public R<List<MallProductItem>> listProducts() {
        return R.ok(productService.listOnShelf());
    }

    /**
     * HTTP GET 接口：getProduct。
     */
    @GetMapping("/products/{id}")
    /**
     * 获取 Product 配置或属性。
     */
    public R<MallProductItem> getProduct(@PathVariable long id) {
        return productService
                .findPublicById(id)
                .map(R::ok)
                .orElseGet(() -> R.fail(ResultCode.NOT_FOUND));
    }

    /**
     * 支付成功后扣减可售库存；须携带合法 {@code X-Mall-Product-Internal}，见 {@code application.yml}。
     * <p>与 mall-cart 的 Feign 基路径 {@code /api/product} + {@code /internal/...} 一致，避免内部接口 404。
     */
    @PostMapping("/internal/inventory/decrease")
    /**
     * 业务方法：decreaseInventoryAfterPay。
     */
    public R<Void> decreaseInventoryAfterPay(@Valid @RequestBody StockDecreaseRequest request) {
        productService.decreaseStockForPaidOrder(request);
        return R.ok();
    }
}
