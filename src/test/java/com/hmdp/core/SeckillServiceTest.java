package com.hmdp.core;

import com.hmdp.adapter.outbound.cache.InMemorySeckillStockAdapter;
import com.hmdp.adapter.outbound.mq.LoggingOrderEventPublisher;
import com.hmdp.core.port.ClockPort;
import com.hmdp.core.port.IdGeneratorPort;
import com.hmdp.core.seckill.SeckillService;
import com.hmdp.core.voucher.SeckillVoucher;
import com.hmdp.core.voucher.SeckillVoucherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 秒杀核心的纯单元测试。
 *
 * 【这个测试的意义】
 * 它没有 @SpringBootTest，没有 Redis，没有 MySQL，没有 RabbitMQ。
 * 只 new 了核心对象和几个内存桩，就能完整验证秒杀逻辑。
 *
 * 这之所以可能，正是因为核心只依赖端口（接口）而不依赖具体实现 ——
 * 这就是六边形架构最实际的收益。
 *
 * 在 package-by-feature 或 ddd-layered 分支里，
 * 同样的测试必须启动 Spring 容器并连接 Redis 才能跑。
 */
class SeckillServiceTest {

    private InMemorySeckillStockAdapter stockPort;
    private LoggingOrderEventPublisher eventPublisher;
    private StubVoucherRepository voucherRepository;
    private SeckillService seckillService;

    @BeforeEach
    void setUp() {
        stockPort = new InMemorySeckillStockAdapter();
        eventPublisher = new LoggingOrderEventPublisher();
        voucherRepository = new StubVoucherRepository();

        AtomicLong seq = new AtomicLong(1000);
        IdGeneratorPort idGen = keyPrefix -> seq.incrementAndGet();

        // 固定时间：2026-01-01 12:00
        LocalDateTime fixedNow = LocalDateTime.of(2026, 1, 1, 12, 0);
        ClockPort clock = () -> fixedNow;

        seckillService = new SeckillService(
                stockPort, eventPublisher, voucherRepository, idGen, clock);

        // 一张有 2 个库存、时间窗覆盖当前时间的券
        SeckillVoucher voucher = new SeckillVoucher();
        voucher.setVoucherId(1L);
        voucher.setStock(2);
        voucher.setBeginTime(fixedNow.minusHours(1));
        voucher.setEndTime(fixedNow.plusHours(1));
        voucherRepository.vouchers = Collections.singletonList(voucher);
        // 预热库存（等价于生产环境 SeckillService.preloadStock() 做的事）
        stockPort.preloadIfAbsent(1L, 2);
    }

    @Test
    @DisplayName("库存充足时秒杀成功，并发出订单事件")
    void seckill_success() {
        Long orderId = seckillService.seckill(1L, 100L);

        assertNotNull(orderId, "应返回订单号");
        assertEquals(1, stockPort.stockOf(1L), "库存应从 2 减到 1");
        assertNotNull(eventPublisher.getLastPublished(), "应发出订单事件");
        assertEquals(100L, eventPublisher.getLastPublished().getUserId());
        assertEquals(1L, eventPublisher.getLastPublished().getVoucherId());
    }

    @Test
    @DisplayName("库存耗尽后返回库存不足")
    void seckill_outOfStock() {
        seckillService.seckill(1L, 100L);   // 库存 2 -> 1
        seckillService.seckill(1L, 200L);   // 库存 1 -> 0

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> seckillService.seckill(1L, 300L));
        assertEquals("库存不足", ex.getMessage());
        assertEquals(0, stockPort.stockOf(1L));
    }

    @Test
    @DisplayName("同一用户不能重复下单")
    void seckill_duplicateOrder() {
        seckillService.seckill(1L, 100L);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> seckillService.seckill(1L, 100L));
        assertEquals("不能重复下单", ex.getMessage());
    }

    @Test
    @DisplayName("活动未开始时应拒绝")
    void seckill_notStarted() {
        SeckillVoucher future = new SeckillVoucher();
        future.setVoucherId(2L);
        future.setStock(10);
        future.setBeginTime(LocalDateTime.of(2027, 1, 1, 0, 0));
        voucherRepository.vouchers = Collections.singletonList(future);
        stockPort.preloadIfAbsent(2L, 10);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> seckillService.seckill(2L, 100L));
        assertEquals("秒杀不在活动时间窗内", ex.getMessage());
    }

    @Test
    @DisplayName("券不存在时应拒绝")
    void seckill_voucherNotFound() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> seckillService.seckill(999L, 100L));
        assertEquals("优惠券不存在", ex.getMessage());
    }

    /** 内存版仓储桩，不连数据库 */
    static class StubVoucherRepository implements SeckillVoucherRepository {
        List<SeckillVoucher> vouchers = Collections.emptyList();

        @Override
        public void save(SeckillVoucher seckillVoucher) {
        }

        @Override
        public Optional<SeckillVoucher> findById(Long voucherId) {
            return vouchers.stream()
                    .filter(v -> v.getVoucherId().equals(voucherId))
                    .findFirst();
        }

        @Override
        public List<SeckillVoucher> findAll() {
            return vouchers;
        }

        @Override
        public boolean decreaseStock(Long voucherId) {
            return true;
        }
    }
}
