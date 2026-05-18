package com.onlinemall.product.entity;

import lombok.Data;

/**
 * 首页右侧促销位实体。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Data
public class HomePromo {

    private Long id;
    private String title;
    private String descriptionLine;
    private String imageUrl;
    private Integer sortOrder;
}
