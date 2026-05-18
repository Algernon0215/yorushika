package com.onlinemall.cart.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinemall.cart.client.MallProductClient;
import com.onlinemall.cart.dto.CartAddRequest;
import com.onlinemall.cart.dto.CartItem;
import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.dto.MallProductItem;
import com.onlinemall.common.exception.BusinessException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 购物车领域服务：按用户维度将购物车 JSON 存于 Redis，TTL 7 天；商品信息以 mall-product 为准。
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private static final String KEY_PREFIX = "mall:cart:";
    private static final Duration TTL = Duration.ofDays(7);

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final MallProductClient mallProductClient;

    /**
     * 获取 Cart 配置或属性。
     */
    public List<CartItem> getCart(Long userId) {
        return readList(userId);
    }

    /**
     * 创建/新增 Item。
     */
    public List<CartItem> addItem(Long userId, CartAddRequest request) {
        MallProductItem product = resolveProduct(request.getProductId());
        List<CartItem> items = new ArrayList<>(readList(userId));
        boolean merged = false;
        for (int i = 0; i < items.size(); i++) {
            CartItem it = items.get(i);
            if (it.productId() == product.id()) {
                int newQty = it.quantity() + request.getQuantity();
                if (product.stock() >= 0 && newQty > product.stock()) {
                    throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
                }
                items.set(
                        i,
                        new CartItem(
                                it.productId(),
                                it.productName(),
                                it.unitPrice(),
                                newQty));
                merged = true;
                break;
            }
        }
        if (!merged) {
            if (product.stock() >= 0 && request.getQuantity() > product.stock()) {
                throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
            }
            items.add(
                    new CartItem(
                            product.id(),
                            product.name(),
                            product.price(),
                            request.getQuantity()));
        }
        writeList(userId, items);
        return items;
    }

    /**
     * 业务方法：resolveProduct。
     */
    private MallProductItem resolveProduct(long productId) {
        try {
            R<MallProductItem> r = mallProductClient.verifyForCart(productId);
            if (r.getCode() == ResultCode.PRODUCT_OFF_SHELF.getCode()) {
                throw new BusinessException(ResultCode.PRODUCT_OFF_SHELF);
            }
            if (r.getData() != null && r.getCode() == ResultCode.SUCCESS.getCode()) {
                return r.getData();
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception ignored) {
            // fall through
        }
        throw new BusinessException(ResultCode.NOT_FOUND);
    }

    /**
     * 删除 Item。
     */
    public List<CartItem> removeItem(Long userId, long productId) {
        List<CartItem> items = new ArrayList<>(readList(userId));
        Iterator<CartItem> it = items.iterator();
        while (it.hasNext()) {
            if (it.next().productId() == productId) {
                it.remove();
                break;
            }
        }
        writeList(userId, items);
        return items;
    }

    /**
     * 业务方法：clear。
     */
    public void clear(Long userId) {
        stringRedisTemplate.delete(key(userId));
    }

    /**
     * 业务方法：key。
     */
    private String key(Long userId) {
        return KEY_PREFIX + userId;
    }

    /**
     * 业务方法：readList。
     */
    private List<CartItem> readList(Long userId) {
        String json = stringRedisTemplate.opsForValue().get(key(userId));
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<CartItem>>() {});
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * 业务方法：writeList。
     */
    private void writeList(Long userId, List<CartItem> items) {
        try {
            String json = objectMapper.writeValueAsString(items);
            stringRedisTemplate.opsForValue().set(key(userId), json, TTL);
        } catch (Exception e) {
            throw new IllegalStateException("购物车写入 Redis 失败", e);
        }
    }
}
