package com.onlinemall.auth.web;

import com.onlinemall.auth.domain.AuthUser;
import com.onlinemall.auth.security.MallAuthPrincipal;
import com.onlinemall.auth.service.AuthAccountService;
import com.onlinemall.auth.service.AuthUserQueryService;
import com.onlinemall.auth.web.dto.LoginRequest;
import com.onlinemall.auth.web.dto.LoginResponse;
import com.onlinemall.auth.web.dto.RegisterRequest;
import com.onlinemall.auth.web.dto.UserInfoResponse;
import com.onlinemall.common.api.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST 控制器，对外暴露 mall-auth 相关 HTTP API（经网关路由）。
 * <p>所属模块：认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthAccountService authAccountService;
    private final AuthUserQueryService authUserQueryService;

    @PostMapping("/login")
    /**
     * 业务方法：login。
     */
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return R.ok(authAccountService.login(request));
    }

    /**
     * HTTP POST 接口：register。
     */
    @PostMapping("/register")
    /**
     * 业务方法：register。
     */
    public R<Void> register(@Valid @RequestBody RegisterRequest request) {
        authAccountService.register(request);
        return R.ok();
    }

    /**
     * HTTP GET 接口：me。
     */
    @GetMapping("/me")
    /**
     * 业务方法：me。
     */
    public R<UserInfoResponse> me(@AuthenticationPrincipal MallAuthPrincipal principal) {
        AuthUser user = authUserQueryService.requireById(principal.userId());
        String nick =
                user.getNickname() == null || user.getNickname().isBlank()
                        ? user.getUsername()
                        : user.getNickname();
        return R.ok(
                new UserInfoResponse(
                        user.getId(), user.getUsername(), nick, principal.role()));
    }
}
