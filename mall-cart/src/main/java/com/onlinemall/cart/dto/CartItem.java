package com.onlinemall.cart.dto;

import java.math.BigDecimal;

/** 购物车单行项：商品标识、展示名称、单价快照与数量。 */
public record CartItem(long productId, String productName, BigDecimal unitPrice, int quantity) {}
