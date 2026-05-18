package com.onlinemall.demo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * MyBatis Mapper，负责数据库读写。
 * <p>所属模块：演示聚合：静态商城页、Feign 调用、搜索降级兜底。
 */
@Mapper
public interface PingMapper {

    @Select("SELECT 1")
    /**
     * 业务方法：pingDb。
     */
    Integer pingDb();
}
