package com.onlinemall.product;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * mall-product 微服务 Spring Boot 启动类，注册 Nacos 并加载本模块配置。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@SpringBootApplication
@EnableDiscoveryClient
@ConfigurationPropertiesScan("com.onlinemall.product.config")
@MapperScan("com.onlinemall.product.mapper")
public class MallProductApplication {

    /**
     * Spring Boot 应用启动入口。
     */
    public static void main(String[] args) {
        SpringApplication.run(MallProductApplication.class, args);
    }
}
