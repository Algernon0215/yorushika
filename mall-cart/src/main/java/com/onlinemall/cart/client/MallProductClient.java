package com.onlinemall.cart.client;

import com.onlinemall.common.api.R;
import com.onlinemall.common.dto.MallProductItem;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * OpenFeign 客户端，调用其它微服务内部 API。
 * <p>所属模块：购物车服务：登录用户购物车 CRUD，Redis 存储。
 */
@FeignClient(name = "mall-product", contextId = "cartMallProduct", path = "/api/product")
public interface MallProductClient {

    @GetMapping("/internal/verify/{id}")
    /**
     * 业务方法：verifyForCart。
     */
    R<MallProductItem> verifyForCart(@PathVariable("id") long id);
}
