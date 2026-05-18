package com.onlinemall.auth.service;

import com.onlinemall.auth.domain.AuthUser;
import com.onlinemall.auth.mapper.AuthUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 业务服务层，封装 mall-auth 核心领域逻辑与事务边界。
 * <p>所属模块：认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。
 */
@Service
@RequiredArgsConstructor
public class AuthUserQueryService {

    private final AuthUserMapper authUserMapper;

    /**
     * 业务方法：requireByUsername。
     */
    public AuthUser requireByUsername(String username) {
        return authUserMapper.findByUsername(username);
    }

    /**
     * 业务方法：requireById。
     */
    public AuthUser requireById(Long id) {
        return authUserMapper.findById(id);
    }

    /**
     * 业务方法：existsUsername。
     */
    public boolean existsUsername(String username) {
        return authUserMapper.countByUsername(username) > 0;
    }
}
