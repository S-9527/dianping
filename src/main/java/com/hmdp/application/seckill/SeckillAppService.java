package com.hmdp.application.seckill;

import com.hmdp.application.auth.CurrentUser;
import com.hmdp.common.exception.BizException;
import com.hmdp.domain.seckill.OrderEventPublisher;
import com.hmdp.domain.seckill.SeckillCheckResult;
import com.hmdp.domain.seckill.SeckillStockPort;
import com.hmdp.domain.seckill.VoucherOrder;
import com.hmdp.domain.voucher.SeckillVoucher;
import com.hmdp.domain.voucher.SeckillVoucherRepository;
import com.hmdp.infrastructure.cache.RedisIdWorker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 秒杀应用服务 —— 同步校验 + 异步落库的核心编排。
 *
 * 应用层只做三件事：
 *   1. 业务前置校验（时间窗）
 *   2. 调用领域端口做资格校验（SeckillStockPort）
 *   3. 构造聚合根并发布领域事件（OrderEventPublisher）
 *
 * 它完全不知道 Redis 和 RabbitMQ 的存在 —— 这就是依赖倒置的收益。
 */
@Slf4j
@Service
public class SeckillAppService {

    private final SeckillStockPort seckillStockPort;
    private final OrderEventPublisher orderEventPublisher;
    private final SeckillVoucherRepository seckillVoucherRepository;
    private final RedisIdWorker redisIdWorker;

    public SeckillAppService(SeckillStockPort seckillStockPort,
                             OrderEventPublisher orderEventPublisher,
                             SeckillVoucherRepository seckillVoucherRepository,
                             RedisIdWorker redisIdWorker) {
        this.seckillStockPort = seckillStockPort;
        this.orderEventPublisher = orderEventPublisher;
        this.seckillVoucherRepository = seckillVoucherRepository;
        this.redisIdWorker = redisIdWorker;
    }

    /**
     * 启动时预热秒杀库存。
     * 仅当 key 不存在时写入，避免覆盖已扣减的实时库存。
     */
    @PostConstruct
    public void preloadStock() {
        List<SeckillVoucher> vouchers = seckillVoucherRepository.findAll();
        if (vouchers == null || vouchers.isEmpty()) {
            log.info("秒杀库存预热完成，数据库中没有秒杀券");
            return;
        }
        vouchers.forEach(sv -> seckillStockPort.preloadIfAbsent(sv.getVoucherId(), sv.getStock()));
        log.info("秒杀库存预热完成，共 {} 个", vouchers.size());
    }

    /** 秒杀下单，返回订单号 */
    public Long seckill(Long voucherId) {
        checkTimeWindow(voucherId);
        Long userId = CurrentUser.requireUserId();
        Long orderId = redisIdWorker.nextId("order");

        SeckillCheckResult result = seckillStockPort.checkAndDeduct(voucherId, userId, orderId);
        if (!result.isSuccess()) {
            throw new BizException(result.getMessage());
        }

        // 构造聚合根：不变式由 VoucherOrder.create 保证
        VoucherOrder order = VoucherOrder.create(orderId, userId, voucherId);
        try {
            orderEventPublisher.publish(order);
        } catch (Exception e) {
            log.error("发布订单事件失败, orderId={}", orderId, e);
            throw new BizException("下单失败，请稍后重试");
        }
        return orderId;
    }

    private void checkTimeWindow(Long voucherId) {
        SeckillVoucher voucher = seckillVoucherRepository.findById(voucherId)
                .orElseThrow(() -> new BizException("优惠券不存在"));
        LocalDateTime now = LocalDateTime.now();
        if (voucher.getBeginTime() != null && now.isBefore(voucher.getBeginTime())) {
            throw new BizException("秒杀尚未开始");
        }
        if (voucher.getEndTime() != null && now.isAfter(voucher.getEndTime())) {
            throw new BizException("秒杀已结束");
        }
    }
}
