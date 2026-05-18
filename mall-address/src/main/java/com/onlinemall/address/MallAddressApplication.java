package com.onlinemall.address;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * mall-address 微服务 Spring Boot 启动类，注册 Nacos 并加载本模块配置。
 * <p>所属模块：收货地址服务：用户地址 CRUD，供下单快照。
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.onlinemall.address.mapper")
@ConfigurationPropertiesScan("com.onlinemall.address.config")
public class MallAddressApplication {

    /**
     * Spring Boot 应用启动入口。
     */
    public static void main(String[] args) {
        SpringApplication.run(MallAddressApplication.class, args);
    }
}
