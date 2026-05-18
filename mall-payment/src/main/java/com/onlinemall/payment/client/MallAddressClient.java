package com.onlinemall.payment.client;

import com.onlinemall.common.api.R;
import com.onlinemall.common.dto.MallAddressItem;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * OpenFeign 客户端，调用其它微服务内部 API。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@FeignClient(name = "mall-address", contextId = "paymentMallAddress", path = "/api/address")
public interface MallAddressClient {

    /** 与购物车一致：透传用户 JWT，由 mall-address 解析 userId。 */
    @GetMapping("/default")
    /**
     * 获取 Default 配置或属性。
     */
    R<MallAddressItem> getDefault(@RequestHeader("Authorization") String authorization);
}
