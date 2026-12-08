package com.hmdp.infrastructure.mq;

import com.hmdp.domain.seckill.OrderEventPublisher;
import com.hmdp.domain.seckill.VoucherOrder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * 订单事件发布端口（OrderEventPublisher）的 RabbitMQ 适配器。
 *
 * 换成 Kafka 只需再写一个实现类，领域层与应用层无需改动。
 */
@Component
public class RabbitOrderEventPublisher implements OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public RabbitOrderEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publish(VoucherOrder order) {
        rabbitTemplate.convertAndSend(QueueConfig.X_EXCHANGE, QueueConfig.QUEUE_A_BINDING_KEY, order);
    }
}
