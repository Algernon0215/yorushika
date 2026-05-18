package com.onlinemall.payment.messaging;

import com.onlinemall.common.messaging.MallOrderMq;
import com.onlinemall.common.messaging.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ 消息监听器，消费队列中的领域事件。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@Component
@Slf4j
public class PaymentOrderNotifyListener {

    @RabbitListener(queues = MallOrderMq.PAYMENT_ORDER_NOTIFY_QUEUE)
    /**
     * 业务方法：onOrderCreated。
     */
    public void onOrderCreated(OrderCreatedEvent event) {
        if (event == null) {
            return;
        }
        log.info(
                "PAYMENT_NOTIFY 待支付订单 userId={} orderId={} outTradeNo={} amount={} {} — 可对接收银台/短信/推送",
                event.userId(),
                event.orderId(),
                event.outTradeNo(),
                event.amount(),
                event.currency());
    }
}
