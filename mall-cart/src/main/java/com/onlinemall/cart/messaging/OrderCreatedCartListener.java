package com.onlinemall.cart.messaging;

import com.onlinemall.cart.service.CartService;
import com.onlinemall.common.messaging.MallOrderMq;
import com.onlinemall.common.messaging.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 消费订单已创建事件后清空对应用户购物车。
 * <p>所属模块：购物车服务：登录用户购物车 CRUD，Redis 存储。
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreatedCartListener {

    private final CartService cartService;

    @RabbitListener(queues = MallOrderMq.CART_ORDER_CREATED_QUEUE)
    /**
     * 业务方法：onOrderCreated。
     */
    public void onOrderCreated(OrderCreatedEvent event) {
        if (event == null) {
            return;
        }
        cartService.clear(event.userId());
        log.info("cart cleared after order created userId={} orderId={}", event.userId(), event.orderId());
    }
}
