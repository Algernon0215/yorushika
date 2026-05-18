package com.onlinemall.product.service;

import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.dto.MallProductItem;
import com.onlinemall.common.dto.StockDecreaseLine;
import com.onlinemall.common.dto.StockDecreaseRequest;
import com.onlinemall.common.exception.BusinessException;
import com.onlinemall.product.dto.HomePagePayload;
import com.onlinemall.product.dto.ProductUpsertRequest;
import com.onlinemall.product.entity.Product;
import com.onlinemall.product.mapper.HomeLayoutMapper;
import com.onlinemall.product.mapper.ProductInventoryMapper;
import com.onlinemall.product.mapper.ProductMapper;
import com.onlinemall.product.mapper.ProductProfileMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品与首页聚合、上下架、对内校验、支付后扣库存。
 * <p>所属模块：商品中心：商品/首页布局、库存、对内校验与扣库存接口。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductMapper productMapper;
    private final ProductInventoryMapper productInventoryMapper;
    private final ProductProfileMapper productProfileMapper;
    private final HomeLayoutMapper homeLayoutMapper;

    /** 首页：侧栏分类 + 轮播 + 促销位 + 上架商品（聚合，不经由 mall-demo 拼数据）。 */
    public HomePagePayload loadHomePage() {
        return new HomePagePayload(
                homeLayoutMapper.listCategories(),
                homeLayoutMapper.listBanners(),
                homeLayoutMapper.listPromos(),
                listOnShelf());
    }

    /**
     * 查询 OnShelf 列表。
     */
    public List<MallProductItem> listOnShelf() {
        return productMapper.selectOnShelf().stream().map(this::toItem).toList();
    }

    /** C 端详情：仅上架可见。 */
    public Optional<MallProductItem> findPublicById(long id) {
        Product p = productMapper.selectById(id);
        if (p == null || p.getStatus() == null || p.getStatus() != 1) {
            return Optional.empty();
        }
        return Optional.of(toItem(p));
    }

    /** 购物车校验：存在且上架返回 data；下架返回业务码，不存在返回 404。 */
    public R<MallProductItem> verifyForCart(long id) {
        Product p = productMapper.selectById(id);
        if (p == null) {
            return R.fail(ResultCode.NOT_FOUND);
        }
        if (p.getStatus() == null || p.getStatus() != 1) {
            return R.fail(ResultCode.PRODUCT_OFF_SHELF);
        }
        return R.ok(toItem(p));
    }

    /**
     * 查询 AllForAdmin 列表。
     */
    public List<MallProductItem> listAllForAdmin() {
        return productMapper.selectAllOrderByIdDesc().stream().map(this::toItem).toList();
    }

    @Transactional
    /**
     * 创建/新增 资源。
     */
    public long create(ProductUpsertRequest req) {
        Product p = toEntity(req);
        productMapper.insert(p);
        productProfileMapper.upsertProfile(p);
        int qty = req.getStock() != null ? req.getStock() : 0;
        productInventoryMapper.upsertAvailable(p.getId(), qty);
        return p.getId();
    }

    @Transactional
    /**
     * 更新 。
     */
    public boolean update(long id, ProductUpsertRequest req) {
        if (productMapper.selectById(id) == null) {
            return false;
        }
        Product p = toEntity(req);
        p.setId(id);
        boolean ok = productMapper.updateById(p) > 0;
        productProfileMapper.upsertProfile(p);
        int qty = req.getStock() != null ? req.getStock() : 0;
        productInventoryMapper.upsertAvailable(id, qty);
        return ok;
    }

    @Transactional
    /**
     * 删除 资源。
     */
    public boolean delete(long id) {
        return productMapper.deleteById(id) > 0;
    }

    /**
     * 支付成功后由 mall-payment 调用：按行扣减可售库存；任一行不足则整单回滚。
     * <p>在 Seata 全局事务（{@code mockPay}）内作为分支事务参与，失败时由 AT undo_log 回滚。
     */
    @Transactional(rollbackFor = Exception.class)
    /**
     * 支付成功后按订单行扣减可售库存（内部接口）。
     */
    public void decreaseStockForPaidOrder(StockDecreaseRequest request) {
        for (StockDecreaseLine line : request.lines()) {
            int n = productInventoryMapper.decreaseAvailable(line.productId(), line.quantity());
            if (n < 1) {
                throw new BusinessException(
                        ResultCode.STOCK_NOT_ENOUGH,
                        "库存不足或商品无库存记录，productId=" + line.productId());
            }
            if (n > 1) {
                log.warn(
                        "decreaseAvailable 影响行数为 {}（预期 1），productId={} qty={}，请检查 mall_product_inventory 是否重复 product_id",
                        n,
                        line.productId(),
                        line.quantity());
            }
        }
    }

    /**
     * 转换为 Item。
     */
    private MallProductItem toItem(Product p) {
        int st = p.getStock() == null ? 0 : p.getStock();
        String img = p.getCoverImage() != null ? p.getCoverImage().trim() : "";
        String cat = p.getCategoryPath() != null ? p.getCategoryPath().trim() : "";
        int sales = p.getSalesCount() != null ? p.getSalesCount() : 0;
        int rating = p.getRatingPercent() != null ? Math.min(100, Math.max(0, p.getRatingPercent())) : 99;
        boolean self = p.getSelfOperated() != null && p.getSelfOperated() == 1;
        boolean logistics = p.getLogisticsBadge() != null && p.getLogisticsBadge() == 1;
        String promo = p.getPromoLine() != null ? p.getPromoLine().trim() : "";
        String foot = p.getFooterPromo() != null ? p.getFooterPromo().trim() : "";
        return new MallProductItem(
                p.getId(),
                p.getName(),
                p.getPrice(),
                p.getTag(),
                p.getCoverClass(),
                st,
                img,
                cat,
                sales,
                rating,
                self,
                logistics,
                promo,
                foot);
    }

    /**
     * 转换为 Entity。
     */
    private Product toEntity(ProductUpsertRequest req) {
        Product p = new Product();
        p.setName(req.getName().trim());
        p.setPrice(req.getPrice());
        p.setTag(req.getTag().trim());
        p.setCategoryPath(trimOrEmpty(req.getCategoryPath()));
        p.setSalesCount(req.getSalesCount() != null ? req.getSalesCount() : 0);
        p.setRatingPercent(req.getRatingPercent() != null ? req.getRatingPercent() : 99);
        p.setSelfOperated(req.getSelfOperated() != null ? req.getSelfOperated() : 0);
        p.setLogisticsBadge(req.getLogisticsBadge() != null ? req.getLogisticsBadge() : 0);
        p.setPromoLine(trimOrEmpty(req.getPromoLine()));
        p.setFooterPromo(trimOrEmpty(req.getFooterPromo()));
        p.setCoverClass(req.getCoverClass().trim());
        p.setCoverImage(req.getCoverImage() != null ? req.getCoverImage().trim() : "");
        p.setStatus(req.getStatus());
        return p;
    }

    /**
     * 业务方法：trimOrEmpty。
     */
    private static String trimOrEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}
