package com.onlinemall.cart.web;

import com.onlinemall.cart.config.CartAuthInterceptor;
import com.onlinemall.cart.dto.CartAddRequest;
import com.onlinemall.cart.dto.CartItem;
import com.onlinemall.cart.service.CartService;
import com.onlinemall.common.api.R;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST 控制器，对外暴露 mall-cart 相关 HTTP API（经网关路由）。
 * <p>所属模块：购物车服务：登录用户购物车 CRUD，Redis 存储。
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    /**
     * 查询  列表。
     */
    public R<List<CartItem>> list(@RequestAttribute(CartAuthInterceptor.LOGIN_USER_ID) Long userId) {
        return R.ok(cartService.getCart(userId));
    }

    /**
     * HTTP POST 接口：RequestAttribute。
     */
    @PostMapping("/items")
    public R<List<CartItem>> addItem(
            @RequestAttribute(CartAuthInterceptor.LOGIN_USER_ID) Long userId,
            @Valid @RequestBody CartAddRequest request) {
        return R.ok(cartService.addItem(userId, request));
    }

    /**
     * HTTP DELETE 接口：RequestAttribute。
     */
    @DeleteMapping("/items/{productId}")
    public R<List<CartItem>> removeItem(
            @RequestAttribute(CartAuthInterceptor.LOGIN_USER_ID) Long userId,
            @PathVariable long productId) {
        return R.ok(cartService.removeItem(userId, productId));
    }

    @DeleteMapping
    /**
     * 业务方法：clear。
     */
    public R<Void> clear(@RequestAttribute(CartAuthInterceptor.LOGIN_USER_ID) Long userId) {
        cartService.clear(userId);
        return R.ok();
    }
}
