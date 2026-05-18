package com.onlinemall.address.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring 配置类：注册 Bean、拦截器、资源映射等。
 * <p>所属模块：收货地址服务：用户地址 CRUD，供下单快照。
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AddressAuthInterceptor addressAuthInterceptor;

    @Override
    /**
     * 注册 MVC 拦截器及拦截路径。
     */
    public void addInterceptors(InterceptorRegistry registry) {
        registry
                .addInterceptor(addressAuthInterceptor)
                .addPathPatterns("/api/address", "/api/address/**");
    }
}
