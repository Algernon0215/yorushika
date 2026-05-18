package com.onlinemall.address.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 解析 Bearer JWT，注入当前 userId。
 * <p>所属模块：收货地址服务：用户地址 CRUD，供下单快照。
 */
@Component
@RequiredArgsConstructor
public class AddressAuthInterceptor implements HandlerInterceptor {

    public static final String LOGIN_USER_ID = "LOGIN_USER_ID";

    private final MallAddressJwtProperties jwtProperties;
    private final ObjectMapper objectMapper;

    private SecretKey secretKey;

    @PostConstruct
    /**
     * 业务方法：initKey。
     */
    void initKey() {
        byte[] bytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("mall.jwt.secret 长度至少 32 字节（UTF-8），须与 mall-auth 一致");
        }
        this.secretKey = Keys.hmacShaKeyFor(bytes);
    }

    /**
     * 接口/父类方法实现：getMethod。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            writeUnauthorized(response);
            return false;
        }
        String token = auth.substring(7).trim();
        try {
            var claims = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
            Long userId = Long.parseLong(claims.getSubject());
            request.setAttribute(LOGIN_USER_ID, userId);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            writeUnauthorized(response);
            return false;
        }
    }

    /**
     * 业务方法：writeUnauthorized。
     */
    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), R.fail(ResultCode.UNAUTHORIZED));
    }
}
