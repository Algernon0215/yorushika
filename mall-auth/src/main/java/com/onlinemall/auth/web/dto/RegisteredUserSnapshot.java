package com.onlinemall.auth.web.dto;

/**
 * 注册成功后写入 Redis 的用户快照（不含密码与令牌），供缓存或运维查询。
 */
public record RegisteredUserSnapshot(
        Long userId, String username, String nickname, Integer status, String registeredAt) {}
