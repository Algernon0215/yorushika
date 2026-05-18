package com.onlinemall.payment;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * mall-payment 微服务 Spring Boot 启动类，注册 Nacos 并加载本模块配置。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@SpringBootApplication
@EnableRabbit
@EnableDiscoveryClient
@MapperScan("com.onlinemall.payment.mapper")
@ConfigurationPropertiesScan("com.onlinemall.payment.config")
@EnableFeignClients(basePackages = "com.onlinemall.payment.client")
public class MallPaymentApplication {

    /**
     * Spring Boot 应用启动入口。
     */
    public static void main(String[] args) {
        SpringApplication.run(MallPaymentApplication.class, args);
    }
}
