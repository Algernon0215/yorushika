package com.onlinemall.payment.config;

import com.onlinemall.common.messaging.MallOrderMq;
import java.util.HashMap;
import java.util.Map;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring 配置类：注册 Bean、拦截器、资源映射等。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@Configuration
public class MallPaymentRabbitConfig {

    @Bean
    /**
     * 业务方法：rabbitJsonMessageConverter。
     */
    public MessageConverter rabbitJsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTrustedPackages("com.onlinemall.common.messaging");
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

    /**
     * 待支付超时：消息进入 TTL 缓冲队列并设置 per-message expiration，到期后转入死信交换机，由
     * {@link MallOrderMq#PAY_ORDER_TIMEOUT_EXPIRE_QUEUE} 消费关单。
     */
    @Bean
    /**
     * 业务方法：payOrderTimeoutTopology。
     */
    public Declarables payOrderTimeoutTopology() {
        DirectExchange dlx = new DirectExchange(MallOrderMq.PAY_ORDER_TIMEOUT_DLX_EXCHANGE, true, false);
        Queue expireQ = new Queue(MallOrderMq.PAY_ORDER_TIMEOUT_EXPIRE_QUEUE, true);
        Map<String, Object> ttlArgs = new HashMap<>(2);
        ttlArgs.put("x-dead-letter-exchange", MallOrderMq.PAY_ORDER_TIMEOUT_DLX_EXCHANGE);
        ttlArgs.put("x-dead-letter-routing-key", MallOrderMq.PAY_ORDER_TIMEOUT_EXPIRE_ROUTING);
        Queue ttlQ = new Queue(MallOrderMq.PAY_ORDER_TIMEOUT_TTL_QUEUE, true, false, false, ttlArgs);
        DirectExchange ttlEx = new DirectExchange(MallOrderMq.PAY_ORDER_TIMEOUT_TTL_EXCHANGE, true, false);
        return new Declarables(
                dlx,
                expireQ,
                ttlQ,
                ttlEx,
                BindingBuilder.bind(expireQ).to(dlx).with(MallOrderMq.PAY_ORDER_TIMEOUT_EXPIRE_ROUTING),
                BindingBuilder.bind(ttlQ).to(ttlEx).with(MallOrderMq.PAY_ORDER_TIMEOUT_TTL_ROUTING));
    }

    /** 声明交换机与两个队列绑定，保证先起支付服务时拓扑已就绪。 */
    @Bean
    /**
     * 业务方法：mallOrderTopology。
     */
    public Declarables mallOrderTopology() {
        TopicExchange exchange = new TopicExchange(MallOrderMq.ORDER_TOPIC_EXCHANGE, true, false);
        Queue cartQueue = new Queue(MallOrderMq.CART_ORDER_CREATED_QUEUE, true);
        Queue notifyQueue = new Queue(MallOrderMq.PAYMENT_ORDER_NOTIFY_QUEUE, true);
        return new Declarables(
                exchange,
                cartQueue,
                notifyQueue,
                BindingBuilder.bind(cartQueue).to(exchange).with(MallOrderMq.ORDER_CREATED_ROUTING_KEY),
                BindingBuilder.bind(notifyQueue).to(exchange).with(MallOrderMq.ORDER_CREATED_ROUTING_KEY));
    }
}
