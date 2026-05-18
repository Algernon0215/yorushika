package com.onlinemall.payment.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 支付单表 pay_order 实体，含购物车/地址快照 JSON。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@Data
public class PayOrder {

    private Long id;
    private Long userId;
    private BigDecimal amount;
    private String currency;
    /** PENDING / PAID / EXPIRED（超时未支付由 RabbitMQ 关单）。 */
    private String status;
    private String cartSnapshotJson;
    /** 创建订单时从 mall-address 拉取的默认地址 JSON（{@link com.onlinemall.common.dto.MallAddressItem}）。 */
    private String addressSnapshotJson;
    private String outTradeNo;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
