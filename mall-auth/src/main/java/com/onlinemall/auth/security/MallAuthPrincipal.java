package com.onlinemall.auth.security;

import java.io.Serializable;

/**
 * 已认证用户主体信息记录类，存放于 {@code SecurityContext}，由 JWT 声明映射而来。
 */
public record MallAuthPrincipal(Long userId, String username, String role) implements Serializable {}
