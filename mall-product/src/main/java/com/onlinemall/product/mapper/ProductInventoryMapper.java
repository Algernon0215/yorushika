package com.onlinemall.product.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 可售库存表 mall_product_inventory 访问。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Mapper
public interface ProductInventoryMapper {

    /** 写入或更新可售数量（一行一品）。 */
    int upsertAvailable(@Param("productId") long productId, @Param("availableQuantity") int availableQuantity);

    /** 扣减可售库存；受影响行数为 0 表示库存不足或不存在该行。 */
    int decreaseAvailable(@Param("productId") long productId, @Param("quantity") int quantity);
}
