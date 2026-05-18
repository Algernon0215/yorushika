package com.onlinemall.product.web;

import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.dto.MallProductItem;
import com.onlinemall.product.dto.ProductUpsertRequest;
import com.onlinemall.product.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST 控制器，对外暴露 mall-product 相关 HTTP API（经网关路由）。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@RestController
@RequestMapping("/api/product/admin")
@RequiredArgsConstructor
public class ProductAdminController {

    private final ProductService productService;

    @GetMapping("/products")
    /**
     * 查询 All 列表。
     */
    public R<List<MallProductItem>> listAll() {
        return R.ok(productService.listAllForAdmin());
    }

    /**
     * HTTP POST 接口：create。
     */
    @PostMapping("/products")
    /**
     * 创建/新增 资源。
     */
    public R<Long> create(@Valid @RequestBody ProductUpsertRequest request) {
        return R.ok(productService.create(request));
    }

    /**
     * HTTP PUT 接口：update。
     */
    @PutMapping("/products/{id}")
    /**
     * 更新 。
     */
    public R<Void> update(@PathVariable long id, @Valid @RequestBody ProductUpsertRequest request) {
        if (!productService.update(id, request)) {
            return R.fail(ResultCode.NOT_FOUND);
        }
        return R.ok();
    }

    /**
     * HTTP DELETE 接口：delete。
     */
    @DeleteMapping("/products/{id}")
    /**
     * 删除 资源。
     */
    public R<Void> delete(@PathVariable long id) {
        if (!productService.delete(id)) {
            return R.fail(ResultCode.NOT_FOUND);
        }
        return R.ok();
    }
}
