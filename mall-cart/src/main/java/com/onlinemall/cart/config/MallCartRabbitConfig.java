package com.onlinemall.cart.config;

import com.onlinemall.common.messaging.MallOrderMq;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 购物车模块 RabbitMQ 队列/绑定声明。
 * <p>所属模块：购物车服务：登录用户购物车 CRUD，Redis 存储。
 */
@Configuration
public class MallCartRabbitConfig {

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
     * 声明 Spring Bean：mallOrderTopology。
     */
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
