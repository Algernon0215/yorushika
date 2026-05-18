package com.onlinemall.product.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring 配置类：注册 Bean、拦截器、资源映射等。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final ProductApiCacheInterceptor productApiCacheInterceptor;
    private final AdminProductAuthInterceptor adminProductAuthInterceptor;
    private final InternalInventoryAuthInterceptor internalInventoryAuthInterceptor;

    @Override
    /**
     * 注册 MVC 拦截器及拦截路径。
     */
    public void addInterceptors(InterceptorRegistry registry) {
        registry
                .addInterceptor(productApiCacheInterceptor)
                .addPathPatterns("/api/product/**")
                .order(0);
        registry.addInterceptor(adminProductAuthInterceptor).addPathPatterns("/api/product/admin/**");
        registry
                .addInterceptor(internalInventoryAuthInterceptor)
                .addPathPatterns("/api/product/internal/inventory/**", "/api/product/internal/search-index");
    }
}
