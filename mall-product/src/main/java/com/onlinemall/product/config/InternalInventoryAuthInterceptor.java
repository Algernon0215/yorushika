package com.onlinemall.product.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Spring MVC 拦截器：鉴权或内部密钥校验。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Component
@RequiredArgsConstructor
public class InternalInventoryAuthInterceptor implements HandlerInterceptor {

    public static final String HEADER = "X-Mall-Product-Internal";

    private final MallProductAdminProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String expected = properties.getInternalInventorySecret();
        if (expected == null || expected.isBlank()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(
                    response.getWriter(),
                    R.fail(ResultCode.FORBIDDEN.getCode(), "未配置 mall.product.internal-inventory-secret"));
            return false;
        }
        String got = request.getHeader(HEADER);
        if (!expected.equals(got)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(
                    response.getWriter(), R.fail(ResultCode.FORBIDDEN.getCode(), "内部接口鉴权失败"));
            return false;
        }
        return true;
    }
}
