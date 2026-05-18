package com.onlinemall.payment.dto;

import java.util.List;

/** 当前用户支付单分页结果。 */
public record PaymentOrderPageView(
        List<PaymentOrderView> content,
        long totalElements,
        int totalPages,
        int page,
        int size) {}
