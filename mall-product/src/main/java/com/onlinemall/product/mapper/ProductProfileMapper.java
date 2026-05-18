package com.onlinemall.product.mapper;

import com.onlinemall.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis Mapper，负责数据库读写。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Mapper
public interface ProductProfileMapper {

    /** 插入或更新展示/营销字段；{@link Product#getId()} 须为已存在的商品 id。 */
    int upsertProfile(Product row);
}
