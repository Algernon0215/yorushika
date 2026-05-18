package com.onlinemall.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 绑定 application.yml 中的配置项（@ConfigurationProperties）。
 * <p>所属模块：认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。
 */
@Data
@ConfigurationProperties(prefix = "mall.auth.redis")
public class AuthRedisSessionProperties {

    /** 关闭后登录成功不再写 Redis（便于本地无 Redis 排障） */
    private boolean saveLoginSession = true;

    /** 单用户会话键前缀，完整键为 prefix + userId */
    private String loginSessionKeyPrefix = "mall:auth:login:";

    /** 关闭后注册成功不再写 Redis */
    private boolean saveRegistrationSnapshot = true;

    /** 注册成功后用户信息快照键前缀，完整键为 prefix + userId */
    private String registrationSnapshotKeyPrefix = "mall:auth:register:";

    /** 注册快照 TTL（秒），默认 30 天 */
    private long registrationSnapshotTtlSeconds = 2592000L;
}
