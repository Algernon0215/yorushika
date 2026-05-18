package com.onlinemall.auth.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinemall.auth.config.AuthRedisSessionProperties;
import com.onlinemall.auth.domain.AuthUser;
import com.onlinemall.auth.web.dto.LoginResponse;
import com.onlinemall.auth.web.dto.RegisteredUserSnapshot;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 业务服务层，封装 mall-auth 核心领域逻辑与事务边界。
 * <p>所属模块：认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthLoginSessionRedisService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AuthRedisSessionProperties redisSessionProperties;

    /**
     * 业务方法：saveLoginSession。
     */
    public void saveLoginSession(LoginResponse loginResponse) {
        if (!redisSessionProperties.isSaveLoginSession()) {
            return;
        }
        if (loginResponse.userId() == null) {
            return;
        }
        String key = redisSessionProperties.getLoginSessionKeyPrefix() + loginResponse.userId();
        long ttlSeconds = Math.max(1L, loginResponse.expiresInSeconds());
        try {
            String json = objectMapper.writeValueAsString(loginResponse);
            stringRedisTemplate.opsForValue().set(key, json, Duration.ofSeconds(ttlSeconds));
        } catch (JsonProcessingException e) {
            log.warn("登录会话序列化失败，跳过写入 Redis: userId={}", loginResponse.userId(), e);
        } catch (Exception e) {
            log.warn("登录会话写入 Redis 失败（不影响登录响应）: userId={}", loginResponse.userId(), e);
        }
    }

    /** 注册落库成功后写入用户基本信息快照（无 JWT、无密码哈希）。 */
    public void saveRegistrationSnapshot(AuthUser user) {
        if (!redisSessionProperties.isSaveRegistrationSnapshot()) {
            return;
        }
        if (user == null || user.getId() == null) {
            return;
        }
        String nick =
                user.getNickname() == null || user.getNickname().isBlank()
                        ? user.getUsername()
                        : user.getNickname();
        var snapshot =
                new RegisteredUserSnapshot(
                        user.getId(),
                        user.getUsername(),
                        nick,
                        user.getStatus(),
                        Instant.now().toString());
        String key = redisSessionProperties.getRegistrationSnapshotKeyPrefix() + user.getId();
        long ttl = Math.max(60L, redisSessionProperties.getRegistrationSnapshotTtlSeconds());
        try {
            String json = objectMapper.writeValueAsString(snapshot);
            stringRedisTemplate.opsForValue().set(key, json, Duration.ofSeconds(ttl));
        } catch (JsonProcessingException e) {
            log.warn("注册快照序列化失败，跳过写入 Redis: userId={}", user.getId(), e);
        } catch (Exception e) {
            log.warn("注册快照写入 Redis 失败（不影响注册响应）: userId={}", user.getId(), e);
        }
    }
}
