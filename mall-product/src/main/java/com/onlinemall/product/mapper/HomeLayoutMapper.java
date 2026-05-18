package com.onlinemall.product.mapper;

import com.onlinemall.product.entity.HomeBanner;
import com.onlinemall.product.entity.HomeCategory;
import com.onlinemall.product.entity.HomePromo;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 首页分类/轮播/促销位查询。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Mapper
public interface HomeLayoutMapper {

    @Select(
            "SELECT id, label, icon_class, sort_order FROM mall_home_category "
                    + "WHERE status = 1 ORDER BY sort_order, id")
    /**
     * 查询 Categories 列表。
     */
    List<HomeCategory> listCategories();

    /**
     * 查询 Banners 列表。
     */
    @Select(
            "SELECT id, headline, subline, badge, bg_class, sort_order FROM mall_home_banner "
                    + "WHERE status = 1 ORDER BY sort_order, id")
    List<HomeBanner> listBanners();

    /**
     * 查询 Promos 列表。
     */
    @Select(
            "SELECT id, title, description_line, image_url, sort_order FROM mall_home_promo "
                    + "WHERE status = 1 ORDER BY sort_order, id")
    List<HomePromo> listPromos();
}
