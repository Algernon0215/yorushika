package com.onlinemall.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

/**
 * API 传输对象：请求参数或响应视图。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Data
public class ProductUpsertRequest {

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 200, message = "名称过长")
    private String name;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于 0")
    private BigDecimal price;

    @NotBlank(message = "分类标签不能为空")
    @Size(max = 64, message = "标签过长")
    private String tag;

    @Size(max = 128, message = "分类路径过长")
    private String categoryPath;

    @Min(value = 0, message = "销量不能为负")
    private Integer salesCount;

    @Min(0)
    @Max(100)
    private Integer ratingPercent;

    /** 1 显示自营角标 */
    @Min(0)
    @Max(1)
    private Integer selfOperated;

    /** 1 显示物流角标 */
    @Min(0)
    @Max(1)
    private Integer logisticsBadge;

    @Size(max = 200, message = "营销文案过长")
    private String promoLine;

    @Size(max = 200, message = "底部活动文案过长")
    private String footerPromo;

    @NotBlank(message = "封面样式类不能为空")
    @Size(max = 64, message = "封面类名过长")
    private String coverClass;

    @Size(max = 512, message = "封面图路径过长")
    private String coverImage;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负")
    private Integer stock;

    /** 1 上架 0 下架 */
    @NotNull(message = "状态不能为空")
    @Min(0)
    @Max(1)
    private Integer status;
}
