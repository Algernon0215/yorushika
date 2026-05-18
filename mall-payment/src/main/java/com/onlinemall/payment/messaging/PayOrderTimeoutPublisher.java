package com.onlinemall.payment.messaging;

import com.onlinemall.common.messaging.MallOrderMq;
import com.onlinemall.common.messaging.PayOrderTimeoutEvent;
import com.onlinemall.payment.config.MallPaymentClientProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ 消息发布者，向交换机投递事件。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PayOrderTimeoutPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final MallPaymentClientProperties paymentProperties;

    /**
     * 业务方法：schedule。
     */
    public void schedule(long orderId, long userId) {
        long ttlMs = paymentProperties.getOrderPendingTtlMs();
        if (ttlMs <= 0) {
            log.debug("skip PayOrderTimeoutEvent: orderPendingTtlMs<=0 orderId={}", orderId);
            return;
        }
        if (ttlMs < 1000L) {
            ttlMs = 1000L;
        }
        PayOrderTimeoutEvent payload = new PayOrderTimeoutEvent(orderId, userId);
        String exp = Long.toString(ttlMs);
        try {
            rabbitTemplate.convertAndSend(
                    MallOrderMq.PAY_ORDER_TIMEOUT_TTL_EXCHANGE,
                    MallOrderMq.PAY_ORDER_TIMEOUT_TTL_ROUTING,
                    payload,
                    msg -> {
                        msg.getMessageProperties().setExpiration(exp);
                        return msg;
                    });
            log.debug("scheduled PayOrderTimeoutEvent orderId={} userId={} ttlMs={}", orderId, userId, ttlMs);
        } catch (Exception e) {
            log.error("PayOrderTimeoutEvent publish failed orderId={} userId={}", orderId, userId, e);
        }
    }
}
