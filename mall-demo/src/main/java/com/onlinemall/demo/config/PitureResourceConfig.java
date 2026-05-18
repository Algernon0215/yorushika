package com.onlinemall.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 商品图目录 {@code F:/java/online-mall/piture}（与库中 {@code /piture/1.jpg} 等对应）。
 */
@Configuration
public class PitureResourceConfig implements WebMvcConfigurer {

    @Value("${mall.demo.piture-images-location:file:F:/java/online-mall/piture/}")
    private String pitureImagesLocation;

    @Override
    /**
     * 注册静态资源或文件目录映射。
     */
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String loc =
                pitureImagesLocation.endsWith("/") ? pitureImagesLocation : pitureImagesLocation + "/";
        registry.addResourceHandler("/piture/**").addResourceLocations(loc);
    }
}
