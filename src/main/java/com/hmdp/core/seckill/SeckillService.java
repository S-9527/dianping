package com.hmdp.core.seckill;

import com.hmdp.core.port.ClockPort;
import com.hmdp.core.port.IdGeneratorPort;
import com.hmdp.core.port.OrderEventPublisher;
import com.hmdp.core.port.SeckillStockPort;
import com.hmdp.core.voucher.SeckillVoucher;
import com.hmdp.core.voucher.SeckillVoucherRepository;

import java.util.List;

/**
 * 秒杀用例 —— 六边形架构的最佳展示点。
 *
 * 这个类里没有一行 Redis、没有一行 RabbitMQ、没有一行 Spring：
 *   - 库存校验 → SeckillStockPort（可换 Redis / 内存）
 *   - 事件发布 → OrderEventPublisher（可换 RabbitMQ / 日志）
 *   - 时间判断 → ClockPort（测试可注入固定时间）
 *   - ID 生成  → IdGeneratorPort（可换 Redis / UUID）
 *
 * 因此它可以被完整单元测试，不需要任何外部依赖。
 */
public class SeckillService {

    private final SeckillStockPort seckillStockPort;
    private final OrderEventPublisher orderEventPublisher;
    private final SeckillVoucherRepository seckillVoucherRepository;
    private final IdGeneratorPort idGenerator;
    private final ClockPort clock;

    public SeckillService(SeckillStockPort seckillStockPort,
                          OrderEventPublisher orderEventPublisher,
                          SeckillVoucherRepository seckillVoucherRepository,
                          IdGeneratorPort idGenerator,
                          ClockPort clock) {
        this.seckillStockPort = seckillStockPort;
        this.orderEventPublisher = orderEventPublisher;
        this.seckillVoucherRepository = seckillVoucherRepository;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    /** 启动时预热库存（由外围的启动钩子调用，核心不依赖 @PostConstruct） */
    public void preloadStock() {
        List<SeckillVoucher> vouchers = seckillVoucherRepository.findAll();
        if (vouchers == null) {
            return;
        }
        for (SeckillVoucher sv : vouchers) {
            seckillStockPort.preloadIfAbsent(sv.getVoucherId(), sv.getStock());
        }
    }

    public Long seckill(Long voucherId, Long userId) {
        checkTimeWindow(voucherId);
        Long orderId = idGenerator.nextId("order");

        SeckillCheckResult result = seckillStockPort.checkAndDeduct(voucherId, userId, orderId);
        if (!result.isSuccess()) {
            throw new IllegalStateException(result.getMessage());
        }

        VoucherOrder order = VoucherOrder.create(orderId, userId, voucherId);
        orderEventPublisher.publish(order);
        return orderId;
    }

    private void checkTimeWindow(Long voucherId) {
        SeckillVoucher voucher = seckillVoucherRepository.findById(voucherId)
                .orElseThrow(() -> new IllegalArgumentException("优惠券不存在"));
        if (!voucher.isOpenAt(clock.now())) {
            throw new IllegalStateException("秒杀不在活动时间窗内");
        }
    }
}
