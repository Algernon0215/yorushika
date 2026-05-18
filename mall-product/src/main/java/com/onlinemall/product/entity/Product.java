package com.onlinemall.product.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 数据库表映射实体（与 MyBatis 配合）。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Data
public class Product {

    private Long id;
    private String name;
    private BigDecimal price;
    private String tag;
    private String categoryPath;
    private Integer salesCount;
    private Integer ratingPercent;
    /** 1 自营角标 */
    private Integer selfOperated;
    /** 1 物流角标 */
    private Integer logisticsBadge;
    private String promoLine;
    private String footerPromo;
    private String coverClass;
    /** 封面图路径，如 /piture/1.jpg */
    private String coverImage;
    private Integer stock;
    /** 1 上架 0 下架 */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
