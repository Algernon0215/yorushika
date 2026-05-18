package com.onlinemall.cart.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring 配置类：注册 Bean、拦截器、资源映射等。
 * <p>所属模块：购物车服务：登录用户购物车 CRUD，Redis 存储。
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final CartAuthInterceptor cartAuthInterceptor;

    @Override
    /**
     * 注册 MVC 拦截器及拦截路径。
     */
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(cartAuthInterceptor).addPathPatterns("/api/cart/**");
    }
}
