package com.onlinemall.common.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/** mall-payment 调用 mall-product 批量扣减可售库存。 */
public record StockDecreaseRequest(@NotEmpty @Valid List<StockDecreaseLine> lines)
        implements Serializable {}
