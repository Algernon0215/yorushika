package com.onlinemall.common.messaging;

public final class MallOrderMq {

    /** Topic 交换机：路由键 {@link #ORDER_CREATED_ROUTING_KEY}。 */
    public static final String ORDER_TOPIC_EXCHANGE = "mall.order.topic";

    /** 支付单（待支付）已落库。 */
    public static final String ORDER_CREATED_ROUTING_KEY = "order.created";

    /** 购物车服务：清空对应用户 Redis 购物车。 */
    public static final String CART_ORDER_CREATED_QUEUE = "mall.cart.order-created";

    /** 支付服务：站内「待支付」通知等（可与真实支付渠道对接）。 */
    public static final String PAYMENT_ORDER_NOTIFY_QUEUE = "mall.payment.order-notify";

    // -------------------------------------------------------------------------
    // 待支付超时（RabbitMQ：消息 TTL + 死信交换机，时长见 mall.payment.order-pending-ttl-ms）
    // -------------------------------------------------------------------------

    /** 缓冲交换机：消息带 per-message TTL 进入延迟队列，到期后转入 {@link #PAY_ORDER_TIMEOUT_DLX_EXCHANGE}。 */
    public static final String PAY_ORDER_TIMEOUT_TTL_EXCHANGE = "mall.payment.pay-order-timeout.ttl";

    public static final String PAY_ORDER_TIMEOUT_TTL_ROUTING = "pay-order.timeout.ttl";

    /** 延迟队列（仅缓冲，无消费者）；声明 x-dead-letter-*，消息过期后投递到死信交换机。 */
    public static final String PAY_ORDER_TIMEOUT_TTL_QUEUE = "mall.payment.pay-order-timeout.ttl";

    /** 死信交换机：将到期消息路由到 {@link #PAY_ORDER_TIMEOUT_EXPIRE_QUEUE}。 */
    public static final String PAY_ORDER_TIMEOUT_DLX_EXCHANGE = "mall.payment.pay-order-timeout.dlx";

    public static final String PAY_ORDER_TIMEOUT_EXPIRE_ROUTING = "pay-order.timeout.expire";

    /** 关单消费队列：mall-payment 监听并将仍为 PENDING 的订单置为 EXPIRED。 */
    public static final String PAY_ORDER_TIMEOUT_EXPIRE_QUEUE = "mall.payment.pay-order-timeout.expire";

    /**
     * 业务方法：MallOrderMq。
     */
    private MallOrderMq() {}
}
