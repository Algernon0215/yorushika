package com.onlinemall.auth.web.dto;

/**
 * 当前登录用户简要信息响应体，用于 {@code /auth/me} 接口返回。
 */
public record UserInfoResponse(Long userId, String username, String nickname, String role) {}
