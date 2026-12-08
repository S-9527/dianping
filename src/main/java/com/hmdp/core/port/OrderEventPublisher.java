package com.hmdp.core.port;

import com.hmdp.core.seckill.VoucherOrder;

/**
 * 【出站端口】核心需要"把订单发出去"的能力。
 *
 * 实现：
 *   - RabbitOrderEventPublisher → RabbitMQ（生产用）
 *   - LoggingOrderEventPublisher → 只打日志（本地调试/单测）
 */
public interface OrderEventPublisher {

    void publish(VoucherOrder order);
}
