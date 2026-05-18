package com.onlinemall.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * mall-auth 微服务 Spring Boot 启动类，注册 Nacos 并加载本模块配置。
 * <p>所属模块：认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.onlinemall.auth.mapper")
@ConfigurationPropertiesScan("com.onlinemall.auth.config")
public class MallAuthApplication {

    /**
     * Spring Boot 应用启动入口。
     */
    public static void main(String[] args) {
        SpringApplication.run(MallAuthApplication.class, args);
    }
}
