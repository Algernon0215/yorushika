package com.onlinemall.product.mapper;

import com.onlinemall.product.entity.Product;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品主表 mall_product 访问。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Mapper
public interface ProductMapper {

    /**
     * 业务方法：selectOnShelf。
     */
    List<Product> selectOnShelf();

    /**
     * 业务方法：Param。
     */
    Product selectById(@Param("id") long id);

    /**
     * 业务方法：insert。
     */
    int insert(Product row);

    /**
     * 更新 ById。
     */
    int updateById(Product row);

    int deleteById(@Param("id") long id);

    /**
     * 业务方法：countAll。
     */
    long countAll();

    /**
     * 业务方法：selectAllOrderByIdDesc。
     */
    List<Product> selectAllOrderByIdDesc();
}
