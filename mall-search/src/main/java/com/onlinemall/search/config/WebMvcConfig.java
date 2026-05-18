package com.onlinemall.search.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring 配置类：注册 Bean、拦截器、资源映射等。
 * <p>所属模块：搜索服务：Elasticsearch 商品检索与联想、全量重建索引。
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final SearchAdminAuthInterceptor searchAdminAuthInterceptor;

    @Override
    /**
     * 注册 MVC 拦截器及拦截路径。
     */
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(searchAdminAuthInterceptor).addPathPatterns("/api/search/admin/**");
    }
}
