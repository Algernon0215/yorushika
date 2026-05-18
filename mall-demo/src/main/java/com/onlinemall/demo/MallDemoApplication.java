package com.onlinemall.demo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * mall-demo 微服务 Spring Boot 启动类，注册 Nacos 并加载本模块配置。
 * <p>所属模块：演示聚合：静态商城页、Feign 调用、搜索降级兜底。
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.onlinemall.demo")
@MapperScan("com.onlinemall.demo.mapper")
public class MallDemoApplication {

    /**
     * Spring Boot 应用启动入口。
     */
    public static void main(String[] args) {
        SpringApplication.run(MallDemoApplication.class, args);
    }
}
