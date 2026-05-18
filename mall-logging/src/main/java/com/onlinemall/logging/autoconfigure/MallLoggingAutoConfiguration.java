package com.onlinemall.logging.autoconfigure;

import com.onlinemall.logging.MallLoggingProperties;
import com.onlinemall.logging.servlet.HttpAccessLogFilter;
import com.onlinemall.logging.servlet.TraceIdMdcFilter;
import jakarta.servlet.DispatcherType;
import java.util.EnumSet;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Boot 自动配置：注册访问日志与 traceId 过滤器。
 * <p>所属模块：日志模块：HTTP 访问日志、traceId 写入 MDC，供各微服务自动装配。
 */
@AutoConfiguration
@EnableConfigurationProperties(MallLoggingProperties.class)
@ConditionalOnProperty(prefix = "mall.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MallLoggingAutoConfiguration {

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    static class ServletMallLogging {

        @Bean
        @ConditionalOnProperty(
                prefix = "mall.logging.trace",
                name = "enabled",
                havingValue = "true",
                matchIfMissing = true)
        FilterRegistrationBean<TraceIdMdcFilter> mallTraceIdMdcFilter(MallLoggingProperties properties) {
            TraceIdMdcFilter filter = new TraceIdMdcFilter(properties);
            FilterRegistrationBean<TraceIdMdcFilter> bean = new FilterRegistrationBean<>(filter);
            bean.setOrder(filter.getOrder());
            bean.addUrlPatterns("/*");
            bean.setDispatcherTypes(EnumSet.of(DispatcherType.REQUEST, DispatcherType.ASYNC, DispatcherType.ERROR));
            return bean;
        }

        @Bean
        @ConditionalOnProperty(
                prefix = "mall.logging.access",
                name = "enabled",
                havingValue = "true",
                matchIfMissing = true)
        FilterRegistrationBean<HttpAccessLogFilter> mallHttpAccessLogFilter(MallLoggingProperties properties) {
            HttpAccessLogFilter filter = new HttpAccessLogFilter(properties);
            FilterRegistrationBean<HttpAccessLogFilter> bean = new FilterRegistrationBean<>(filter);
            bean.setOrder(filter.getOrder());
            bean.addUrlPatterns("/*");
            bean.setDispatcherTypes(EnumSet.of(DispatcherType.REQUEST, DispatcherType.ASYNC, DispatcherType.ERROR));
            return bean;
        }
    }
}
