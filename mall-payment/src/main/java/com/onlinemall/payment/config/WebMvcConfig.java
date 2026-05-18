package com.onlinemall.payment.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring 配置类：注册 Bean、拦截器、资源映射等。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final PaymentAuthInterceptor paymentAuthInterceptor;

    @Override
    /**
     * 注册 MVC 拦截器及拦截路径。
     */
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(paymentAuthInterceptor).addPathPatterns("/api/payment/**");
    }
}
