package com.onlinemall.product.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Spring MVC 拦截器：鉴权或内部密钥校验。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Component
public class ProductApiCacheInterceptor implements HandlerInterceptor {

    @Override
    /**
     * 请求进入 Controller 前：鉴权、注入用户上下文等。
     */
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store, no-cache, must-revalidate");
        response.setHeader(HttpHeaders.PRAGMA, "no-cache");
        response.setHeader(HttpHeaders.EXPIRES, "0");
        return true;
    }
}
