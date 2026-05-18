package com.onlinemall.product.dto;

import com.onlinemall.common.dto.MallProductItem;
import com.onlinemall.product.entity.HomeBanner;
import com.onlinemall.product.entity.HomeCategory;
import com.onlinemall.product.entity.HomePromo;
import java.util.List;

/** 首页聚合数据（分类 + 轮播 + 促销卡 + 上架商品）。 */
public record HomePagePayload(
        List<HomeCategory> categories,
        List<HomeBanner> banners,
        List<HomePromo> promos,
        List<MallProductItem> products) {}
