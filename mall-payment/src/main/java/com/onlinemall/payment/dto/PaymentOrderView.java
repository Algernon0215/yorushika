package com.onlinemall.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 支付单对外视图（假支付演示）。 */
public record PaymentOrderView(
        long id,
        String outTradeNo,
        BigDecimal amount,
        String currency,
        String status,
        LocalDateTime paidAt,
        LocalDateTime createdAt,
        /** 下单时地址快照摘要，便于订单中心展示。 */
        String shipToSummary) {}
