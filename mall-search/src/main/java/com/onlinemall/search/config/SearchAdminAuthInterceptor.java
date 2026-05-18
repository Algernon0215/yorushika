package com.onlinemall.search.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Spring MVC 拦截器：鉴权或内部密钥校验。
 * <p>所属模块：搜索服务：Elasticsearch 商品检索与联想、全量重建索引。
 */
@Component
@RequiredArgsConstructor
public class SearchAdminAuthInterceptor implements HandlerInterceptor {

    public static final String HEADER = "X-Mall-Search-Admin";

    private final MallSearchProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String expected = properties.getAdminSecret();
        if (expected == null || expected.isBlank()) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(
                    response.getWriter(),
                    R.fail(ResultCode.INTERNAL_ERROR.getCode(), "未配置 mall.search.admin-secret"));
            return false;
        }
        String actual = request.getHeader(HEADER);
        if (actual == null || !expected.equals(actual)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getWriter(), R.fail(ResultCode.FORBIDDEN));
            return false;
        }
        return true;
    }
}
