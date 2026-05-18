package com.onlinemall.common.messaging;

import java.io.Serializable;

/**
 * 支付单创建成功后的领域事件载荷（JSON 经 RabbitMQ 传递）。
 *
 * <p>金额使用字符串避免各服务 Jackson 版本差异带来的反序列化问题。
 */
public record OrderCreatedEvent(long userId, long orderId, String outTradeNo, String amount, String currency)
        implements Serializable {}
