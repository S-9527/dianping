package com.hmdp.domain.seckill;

/**
 * 订单事件发布端口（Port）。
 *
 * 领域层只负责说"这个订单产生了，发出去"，不关心是 RabbitMQ、Kafka 还是别的。
 * 这样换消息中间件时，领域层和业务逻辑一行都不用改 —— 这就是端口适配器的价值。
 */
public interface OrderEventPublisher {

    void publish(VoucherOrder order);
}
