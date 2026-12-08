package com.hmdp.infrastructure.mq;

import com.hmdp.domain.seckill.OrderRepository;
import com.hmdp.domain.seckill.VoucherOrder;
import com.hmdp.domain.voucher.SeckillVoucherRepository;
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
 * 秒杀订单消费者（infrastructure 层）。
 *
 * 手动 ACK：成功 basicAck，异常 basicNack(requeue=false) 丢弃毒消息。
 * 幂等：按订单 ID 去重，落库与扣库存同一事务。
 */
@Component
@Slf4j
public class SeckillVoucherListener {

    private final TransactionTemplate transactionTemplate;
    private final OrderRepository orderRepository;
    private final SeckillVoucherRepository seckillVoucherRepository;

    @Resource
    private MessageConverter messageConverter;

    public SeckillVoucherListener(PlatformTransactionManager transactionManager,
                                  OrderRepository orderRepository,
                                  SeckillVoucherRepository seckillVoucherRepository) {
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.orderRepository = orderRepository;
        this.seckillVoucherRepository = seckillVoucherRepository;
    }

    @RabbitListener(queues = QueueConfig.QUEUE_A)
    public void receivedA(Message message, Channel channel) {
        handleOrder(message, channel);
    }

    @RabbitListener(queues = QueueConfig.DEAD_LETTER_QUEUE_D)
    public void receivedD(Message message, Channel channel) {
        handleOrder(message, channel);
    }

    private void handleOrder(Message message, Channel channel) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            VoucherOrder order = (VoucherOrder) messageConverter.fromMessage(message);
            Boolean duplicated = transactionTemplate.execute(status -> {
                if (orderRepository.findById(order.getId()).isPresent()) {
                    return true;
                }
                orderRepository.save(order);
                boolean ok = seckillVoucherRepository.decreaseStock(order.getVoucherId());
                if (!ok) {
                    log.warn("库存扣减失败，voucherId: {}", order.getVoucherId());
                }
                return false;
            });
            if (Boolean.TRUE.equals(duplicated)) {
                log.info("订单已存在，跳过重复处理, orderId={}", order.getId());
            }
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("消费异常，拒绝并丢弃消息, deliveryTag={}", deliveryTag, e);
            try {
                channel.basicNack(deliveryTag, false, false);
            } catch (IOException ioEx) {
                log.error("basicNack 失败, deliveryTag={}", deliveryTag, ioEx);
            }
        }
    }
}
