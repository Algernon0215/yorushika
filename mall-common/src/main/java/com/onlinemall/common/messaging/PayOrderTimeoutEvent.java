package com.onlinemall.common.messaging;

import java.io.Serializable;

/**
 * 待支付单超时关单：经 TTL 延迟队列到期后进入死信队列，由 mall-payment 消费并置状态为 EXPIRED。
 */
public record PayOrderTimeoutEvent(long orderId, long userId) implements Serializable {}
