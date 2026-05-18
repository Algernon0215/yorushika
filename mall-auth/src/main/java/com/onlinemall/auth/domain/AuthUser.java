package com.onlinemall.auth.domain;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * AuthUser，属于 mall-auth 模块。
 * <p>所属模块：认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。
 */
@Data
public class AuthUser {

    private Long id;
    private String username;
    private String passwordHash;
    private String nickname;
    /** 1 正常 0 禁用 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
