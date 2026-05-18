package com.onlinemall.product.entity;

import lombok.Data;

/**
 * 首页轮播图实体。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Data
public class HomeBanner {

    private Long id;
    private String headline;
    private String subline;
    private String badge;
    private String bgClass;
    private Integer sortOrder;
}
