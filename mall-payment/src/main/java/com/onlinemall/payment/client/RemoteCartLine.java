package com.onlinemall.payment.client;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/**
 * 与 mall-cart 返回的 {@code CartItem} JSON 字段一致，供 Feign 反序列化及支付单快照解析。
 * <p>兼容历史/外部写入 Redis 的 snake_case 字段名。
 */
public record RemoteCartLine(
        @JsonProperty("productId") @JsonAlias("product_id") long productId,
        @JsonProperty("productName") @JsonAlias("product_name") String productName,
        @JsonProperty("unitPrice") @JsonAlias("unit_price") BigDecimal unitPrice,
        @JsonProperty("quantity") int quantity) {}
