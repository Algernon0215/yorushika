package com.onlinemall.address.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 密钥配置，须与 mall-auth 一致。
 * <p>所属模块：收货地址服务：用户地址 CRUD，供下单快照。
 */
@Data
@ConfigurationProperties(prefix = "mall.jwt")
public class MallAddressJwtProperties {

    private String secret = "change-me-please-use-at-least-32-characters-long";
}
