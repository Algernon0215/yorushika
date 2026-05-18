package com.onlinemall.payment.messaging;

import com.onlinemall.common.messaging.MallOrderMq;
import com.onlinemall.common.messaging.PayOrderTimeoutEvent;
import com.onlinemall.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ 消息监听器，消费队列中的领域事件。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PayOrderTimeoutListener {

    private final PaymentService paymentService;

    @RabbitListener(queues = MallOrderMq.PAY_ORDER_TIMEOUT_EXPIRE_QUEUE)
    /**
     * 业务方法：onExpire。
     */
    public void onExpire(PayOrderTimeoutEvent event) {
        if (event == null) {
            return;
        }
        paymentService.expireOrderIfPending(event.orderId(), event.userId());
    }
}
