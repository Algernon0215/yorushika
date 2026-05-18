package com.onlinemall.common.domain;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * Product，属于 mall-common 模块。
 * <p>所属模块：公共模块：统一 API 响应 R、错误码、跨服务 DTO、MQ 消息体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Product extends BaseEntity {

    @NotBlank
    private String name;

    private String description;

    @NotNull
    @Min(0)
    private BigDecimal price;

    /** 0-下架 1-上架 */
    private Integer status;
}
