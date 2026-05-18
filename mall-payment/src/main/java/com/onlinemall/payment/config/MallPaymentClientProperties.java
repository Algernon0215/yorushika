package com.onlinemall.payment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 绑定 application.yml 中的配置项（@ConfigurationProperties）。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@Data
@ConfigurationProperties(prefix = "mall.payment")
public class MallPaymentClientProperties {

    private String productInternalSecret = "online-mall-internal-inventory-secret-change-me!!";

    private long orderPendingTtlMs = 15_000L;
}
