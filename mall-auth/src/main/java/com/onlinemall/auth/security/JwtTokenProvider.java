package com.onlinemall.auth.security;

import com.onlinemall.auth.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

/**
 * JwtTokenProvider，属于 mall-auth 模块。
 * <p>所属模块：认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。
 */
@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long accessTokenValiditySeconds;

    /**
     * 构造 JwtTokenProvider，注入依赖或初始化组件。
     */
    public JwtTokenProvider(JwtProperties properties) {
        byte[] bytes = properties.getSecret().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("mall.jwt.secret 长度至少 32 字节（UTF-8）以满足 HS256");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.accessTokenValiditySeconds = properties.getAccessTokenValiditySeconds();
    }

    /**
     * 创建/新增 AccessToken。
     */
    public String createAccessToken(Long userId, String username, String role) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(accessTokenValiditySeconds);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    /**
     * 业务方法：parseClaims。
     */
    public Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    /**
     * 获取 UserId 配置或属性。
     */
    public Long getUserId(Claims claims) {
        return Long.parseLong(claims.getSubject());
    }

    /**
     * 获取 Username 配置或属性。
     */
    public String getUsername(Claims claims) {
        return claims.get("username", String.class);
    }

    /**
     * 获取 AccessTokenValiditySeconds 配置或属性。
     */
    public long getAccessTokenValiditySeconds() {
        return accessTokenValiditySeconds;
    }
}
