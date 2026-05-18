package com.onlinemall.product.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 绑定 application.yml 中的配置项（@ConfigurationProperties）。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Data
@ConfigurationProperties(prefix = "mall.product")
public class MallProductAdminProperties {

    /** 管理端写操作请求头 X-Product-Admin 须与此一致 */
    private String adminSecret = "";

    /** 与 mall-payment 的 mall.payment.product-internal-secret 一致；用于内部扣库存接口请求头 X-Mall-Product-Internal */
    private String internalInventorySecret = "";
}
