package com.hmdp.adapter.outbound.mq;

import com.hmdp.core.port.OrderEventPublisher;
import com.hmdp.core.seckill.VoucherOrder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * 【出站适配器】OrderEventPublisher 的 RabbitMQ 实现。
 *
 * 想换成 Kafka？写一个 KafkaOrderEventPublisher implements OrderEventPublisher，
 * 然后把这个类的 @Component 去掉即可 —— 核心和接口层零改动。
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
