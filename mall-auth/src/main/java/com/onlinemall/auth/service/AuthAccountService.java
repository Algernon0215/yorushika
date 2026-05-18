package com.onlinemall.auth.service;

import com.onlinemall.auth.domain.AuthUser;
import com.onlinemall.auth.mapper.AuthUserMapper;
import com.onlinemall.auth.security.JwtTokenProvider;
import com.onlinemall.auth.web.dto.LoginRequest;
import com.onlinemall.auth.web.dto.LoginResponse;
import com.onlinemall.auth.web.dto.RegisterRequest;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 业务服务层，封装 mall-auth 核心领域逻辑与事务边界。
 * <p>所属模块：认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。
 */
@Service
@RequiredArgsConstructor
public class AuthAccountService {

    private static final String DEFAULT_ROLE = "USER";

    private final AuthUserMapper authUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthUserQueryService authUserQueryService;
    private final AuthLoginSessionRedisService authLoginSessionRedisService;

    /**
     * 业务方法：login。
     */
    public LoginResponse login(LoginRequest request) {
        AuthUser user = authUserQueryService.requireByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }
        String token =
                jwtTokenProvider.createAccessToken(user.getId(), user.getUsername(), DEFAULT_ROLE);
        LoginResponse response =
                new LoginResponse(
                        token,
                        "Bearer",
                        jwtTokenProvider.getAccessTokenValiditySeconds(),
                        user.getId(),
                        user.getUsername(),
                        user.getNickname());
        authLoginSessionRedisService.saveLoginSession(response);
        return response;
    }

    @Transactional(rollbackFor = Exception.class)
    /**
     * 业务方法：register。
     */
    public void register(RegisterRequest request) {
        if (authUserQueryService.existsUsername(request.getUsername())) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }
        AuthUser user = new AuthUser();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setNickname(
                request.getNickname() == null || request.getNickname().isBlank()
                        ? request.getUsername()
                        : request.getNickname());
        user.setStatus(1);
        authUserMapper.insert(user);
        authLoginSessionRedisService.saveRegistrationSnapshot(user);
    }
}
