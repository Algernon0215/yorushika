package com.onlinemall.payment.messaging;

import com.onlinemall.common.messaging.MallOrderMq;
import com.onlinemall.common.messaging.OrderCreatedEvent;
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
public class OrderCreatedEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 业务方法：publish。
     */
    public void publish(OrderCreatedEvent event) {
        rabbitTemplate.convertAndSend(MallOrderMq.ORDER_TOPIC_EXCHANGE, MallOrderMq.ORDER_CREATED_ROUTING_KEY, event);
        log.debug("published OrderCreatedEvent orderId={} userId={}", event.orderId(), event.userId());
    }
}
