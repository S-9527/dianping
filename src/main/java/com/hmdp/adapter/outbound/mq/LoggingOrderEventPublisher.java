package com.hmdp.adapter.outbound.mq;

import com.hmdp.core.port.OrderEventPublisher;
import com.hmdp.core.seckill.VoucherOrder;

/**
 * 【出站适配器】OrderEventPublisher 的日志实现（不依赖 MQ）。
 *
 * 没有 @Component —— 不会自动生效。
 * 用途：本地调试或集成测试时，把它替换掉 RabbitMQ 实现，
 * 就能在没有 MQ 的环境下跑通"下单"全流程。
 */
public class LoggingOrderEventPublisher implements OrderEventPublisher {

    private VoucherOrder lastPublished;

    @Override
    public void publish(VoucherOrder order) {
        this.lastPublished = order;
        System.out.println("[OrderEvent] 已发布订单: id=" + order.getId()
                + ", userId=" + order.getUserId()
                + ", voucherId=" + order.getVoucherId());
    }

    public VoucherOrder getLastPublished() {
        return lastPublished;
    }
}
