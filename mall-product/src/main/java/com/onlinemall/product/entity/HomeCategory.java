package com.onlinemall.product.entity;

import lombok.Data;

/**
 * 首页左侧分类导航实体。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Data
public class HomeCategory {

    private Long id;
    private String label;
    private String iconClass;
    private Integer sortOrder;
}
