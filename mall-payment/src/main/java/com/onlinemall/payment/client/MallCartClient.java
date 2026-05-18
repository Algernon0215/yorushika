package com.onlinemall.payment.client;

import com.onlinemall.common.api.R;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * OpenFeign 客户端，调用其它微服务内部 API。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@FeignClient(name = "mall-cart", contextId = "paymentMallCart", path = "/api/cart")
public interface MallCartClient {

    @GetMapping
    /**
     * 获取 Cart 配置或属性。
     */
    R<List<RemoteCartLine>> getCart(@RequestHeader("Authorization") String authorization);

    /**
     * HTTP DELETE 接口：RequestHeader。
     */
    @DeleteMapping
    /**
     * 业务方法：clearCart。
     */
    R<Void> clearCart(@RequestHeader("Authorization") String authorization);
}
