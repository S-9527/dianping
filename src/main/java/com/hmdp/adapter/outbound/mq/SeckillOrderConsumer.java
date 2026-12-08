package com.hmdp.adapter.outbound.mq;

import com.hmdp.core.seckill.OrderRepository;
import com.hmdp.core.seckill.VoucherOrder;
import com.hmdp.core.voucher.SeckillVoucherRepository;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.io.IOException;

/**
 * 【入站适配器】消息队列消费者。
 *
 * 注意它在 adapter 层：消费 MQ 消息、做幂等、落库、扣库存，
 * 这些都是"外部系统驱动核心"的入站场景。
 */
@Component
@Slf4j
public class SeckillOrderConsumer {

    private final TransactionTemplate transactionTemplate;
    private final OrderRepository orderRepository;
    private final SeckillVoucherRepository seckillVoucherRepository;

    @Resource
    private MessageConverter messageConverter;

    public SeckillOrderConsumer(PlatformTransactionManager txManager,
                                OrderRepository orderRepository,
                                SeckillVoucherRepository seckillVoucherRepository) {
        this.transactionTemplate = new TransactionTemplate(txManager);
        this.orderRepository = orderRepository;
        this.seckillVoucherRepository = seckillVoucherRepository;
    }

    @RabbitListener(queues = QueueConfig.QUEUE_A)
    public void onMessage(Message message, Channel channel) {
        handle(message, channel);
    }

    @RabbitListener(queues = QueueConfig.DEAD_LETTER_QUEUE_D)
    public void onDeadLetter(Message message, Channel channel) {
        handle(message, channel);
    }

    private void handle(Message message, Channel channel) {
        long tag = message.getMessageProperties().getDeliveryTag();
        try {
            VoucherOrder order = (VoucherOrder) messageConverter.fromMessage(message);
            Boolean duplicated = transactionTemplate.execute(status -> {
                if (orderRepository.findById(order.getId()).isPresent()) {
                    return true;
                }
                orderRepository.save(order);
                if (!seckillVoucherRepository.decreaseStock(order.getVoucherId())) {
                    log.warn("库存扣减失败, voucherId={}", order.getVoucherId());
                }
                return false;
            });
            if (Boolean.TRUE.equals(duplicated)) {
                log.info("订单已存在，跳过, orderId={}", order.getId());
            }
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("消费异常，丢弃消息, tag={}", tag, e);
            try {
                channel.basicNack(tag, false, false);
            } catch (IOException ioEx) {
                log.error("basicNack 失败, tag={}", tag, ioEx);
            }
        }
    }
}
