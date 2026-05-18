package com.onlinemall.auth.mapper;

import com.onlinemall.auth.domain.AuthUser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

/**
 * MyBatis Mapper，负责数据库读写。
 * <p>所属模块：认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。
 */
@Mapper
public interface AuthUserMapper {

    @Select(
            "SELECT id, username, password_hash AS passwordHash, nickname, status, create_time AS createTime, "
                    + "update_time AS updateTime FROM sys_user WHERE username = #{username}")
    /**
     * 按条件查询 ByUsername。
     */
    AuthUser findByUsername(String username);

    /**
     * 按条件查询 ById。
     */
    @Select(
            "SELECT id, username, password_hash AS passwordHash, nickname, status, create_time AS createTime, "
                    + "update_time AS updateTime FROM sys_user WHERE id = #{id}")
    AuthUser findById(Long id);

    @Select("SELECT COUNT(1) FROM sys_user WHERE username = #{username}")
    /**
     * 业务方法：countByUsername。
     */
    int countByUsername(String username);

    /**
     * 业务方法：insert。
     */
    @Insert(
            "INSERT INTO sys_user (username, password_hash, nickname, status) VALUES (#{username}, #{passwordHash}, #{nickname}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AuthUser user);
}
