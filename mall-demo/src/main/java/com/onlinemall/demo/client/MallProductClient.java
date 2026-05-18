package com.onlinemall.demo.client;

import com.onlinemall.common.api.R;
import com.onlinemall.common.dto.MallProductItem;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * OpenFeign 客户端，调用其它微服务内部 API。
 * <p>所属模块：演示聚合：静态商城页、Feign 调用、搜索降级兜底。
 */
@FeignClient(name = "mall-product", contextId = "demoMallProduct", path = "/api/product")
public interface MallProductClient {

    @GetMapping("/products")
    /**
     * 查询 Products 列表。
     */
    R<List<MallProductItem>> listProducts();
}
