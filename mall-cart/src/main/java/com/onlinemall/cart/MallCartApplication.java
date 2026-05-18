package com.onlinemall.cart;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * mall-cart 微服务 Spring Boot 启动类，注册 Nacos 并加载本模块配置。
 * <p>所属模块：购物车服务：登录用户购物车 CRUD，Redis 存储。
 */
@SpringBootApplication
@EnableRabbit
@ConfigurationPropertiesScan("com.onlinemall.cart.config")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.onlinemall.cart")
public class MallCartApplication {

    /**
     * Spring Boot 应用启动入口。
     */
    public static void main(String[] args) {
        SpringApplication.run(MallCartApplication.class, args);
    }
}
