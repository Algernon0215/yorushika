package com.onlinemall.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 绑定 application.yml 中的配置项（@ConfigurationProperties）。
 * <p>所属模块：认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。
 */
@Data
@ConfigurationProperties(prefix = "mall.jwt")
public class JwtProperties {

    /** HS256 密钥字节长度建议 ≥32；此处为配置字符串，将按 UTF-8 转字节 */
    private String secret = "change-me-please-use-at-least-32-characters-long";

    private long accessTokenValiditySeconds = 86400;
}
