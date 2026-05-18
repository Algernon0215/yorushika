package com.onlinemall.auth.web.dto;

/**
 * 登录成功后的令牌与用户信息载荷，供前端或网关保存并在请求头中携带 {@code Authorization: Bearer}。
 */
public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        Long userId,
        String username,
        String nickname) {}
