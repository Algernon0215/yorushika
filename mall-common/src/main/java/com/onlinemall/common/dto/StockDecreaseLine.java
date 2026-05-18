package com.onlinemall.common.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.io.Serializable;

/** 支付成功后扣减库存：单行（商品 id + 数量）。 */
public record StockDecreaseLine(@Positive long productId, @NotNull @Min(1) Integer quantity)
        implements Serializable {}
