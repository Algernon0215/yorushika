package com.onlinemall.demo.web;

import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.dto.MallProductItem;
import com.onlinemall.demo.client.MallProductClient;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST 控制器，对外暴露 mall-demo 相关 HTTP API（经网关路由）。
 * <p>所属模块：演示聚合：静态商城页、Feign 调用、搜索降级兜底。
 */
@RestController
@RequestMapping("/api/demo/catalog")
@RequiredArgsConstructor
@Slf4j
public class CatalogController {

    private final MallProductClient mallProductClient;

    @GetMapping("/products")
    /**
     * 业务方法：products。
     */
    public R<List<MallProductItem>> products() {
        try {
            return mallProductClient.listProducts();
        } catch (Exception e) {
            log.warn("调用 mall-product 失败: {}", e.getMessage());
            return R.fail(ResultCode.INTERNAL_ERROR.getCode(), "商品服务暂不可用，请确认 mall-product 已启动并注册到 Nacos");
        }
    }
}
