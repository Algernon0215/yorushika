package com.onlinemall.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API 网关启动类：Spring Cloud Gateway，路由 {@code /auth/**} 至 {@code mall-auth}、其余至 {@code mall-demo}，并启用全局 JWT 校验（与 mall-auth 同密钥）。
 */
@SpringBootApplication
@EnableDiscoveryClient
@ConfigurationPropertiesScan("com.onlinemall.gateway.config")
public class MallGatewayApplication {

    /**
     * Spring Boot 应用启动入口。
     */
    public static void main(String[] args) {
        SpringApplication.run(MallGatewayApplication.class, args);
    }
}
