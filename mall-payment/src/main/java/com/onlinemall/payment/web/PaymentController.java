package com.onlinemall.payment.web;

import com.onlinemall.common.api.R;
import com.onlinemall.payment.config.PaymentAuthInterceptor;
import com.onlinemall.payment.dto.PaymentOrderPageView;
import com.onlinemall.payment.dto.PaymentOrderView;
import com.onlinemall.payment.service.PaymentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 假支付 API：创建支付单依赖 mall-cart 购物车；确认支付写库并清空购物车。
 * <p>须经网关携带 JWT；mall-payment 与 mall-cart 各自校验同一密钥签发的 Bearer。
 */
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /** 查询当前用户全部支付单（不分页）。 */
    @GetMapping("/orders")
    public R<List<PaymentOrderView>> listMyOrders(
            @RequestAttribute(PaymentAuthInterceptor.LOGIN_USER_ID) Long userId) {
        return R.ok(paymentService.listMyOrders(userId));
    }

    /**
     * 分页查询当前用户支付单（订单中心）；支持状态、关键词（订单号/商户单号）、近 N 月时间范围。
     * <p>路径不可为 {@code /orders/{id}} 子串形式，避免与按 id 查询冲突。
     */
    @GetMapping("/orders/page")
    public R<PaymentOrderPageView> listMyOrdersPage(
            @RequestAttribute(PaymentAuthInterceptor.LOGIN_USER_ID) Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer months) {
        return R.ok(paymentService.listMyOrdersPage(userId, page, size, status, q, months));
    }

    /**
     * HTTP POST 接口：RequestHeader。
     */
    @PostMapping("/orders")
    public R<PaymentOrderView> createOrder(
            @RequestAttribute(PaymentAuthInterceptor.LOGIN_USER_ID) Long userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return R.ok(paymentService.createFromCart(userId, authorization));
    }

    @PostMapping("/orders/{id}/mock-pay")
    public R<PaymentOrderView> mockPay(
            @RequestAttribute(PaymentAuthInterceptor.LOGIN_USER_ID) Long userId,
            @PathVariable("id") long id,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return R.ok(paymentService.mockPay(userId, id, authorization));
    }

    /**
     * HTTP GET 接口：PathVariable。
     */
    @GetMapping("/orders/{id}")
    public R<PaymentOrderView> getOrder(
            @RequestAttribute(PaymentAuthInterceptor.LOGIN_USER_ID) Long userId,
            @PathVariable("id") long id) {
        return R.ok(paymentService.getOrder(userId, id));
    }

    /**
     * HTTP DELETE 接口：PathVariable。
     */
    @DeleteMapping("/orders/{id}")
    public R<Void> deleteOrder(
            @RequestAttribute(PaymentAuthInterceptor.LOGIN_USER_ID) Long userId,
            @PathVariable("id") long id) {
        paymentService.deleteMyOrder(userId, id);
        return R.ok();
    }
}
