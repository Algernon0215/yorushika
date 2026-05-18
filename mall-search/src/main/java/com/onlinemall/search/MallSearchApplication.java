package com.onlinemall.search;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * mall-search 微服务 Spring Boot 启动类，注册 Nacos 并加载本模块配置。
 * <p>所属模块：搜索服务：Elasticsearch 商品检索与联想、全量重建索引。
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.onlinemall.search.client")
@ConfigurationPropertiesScan("com.onlinemall.search.config")
public class MallSearchApplication {

    /**
     * Spring Boot 应用启动入口。
     */
    public static void main(String[] args) {
        SpringApplication.run(MallSearchApplication.class, args);
    }
}
