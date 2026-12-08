package com.hmdp.adapter.outbound.cache;

import com.hmdp.core.port.SeckillStockPort;
import com.hmdp.core.seckill.SeckillCheckResult;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 【出站适配器】SeckillStockPort 的内存实现。
 *
 * 这个类**不会**被 Spring 注册为 bean（没有 @Component），
 * 它存在的意义是：证明同一个端口可以有完全不同的实现，
 * 并且核心代码不用改一个字 —— 这正是单元测试需要的。
 *
 * 用法见 src/test/java/com/hmdp/core/SeckillServiceTest.java：
 *   SeckillService svc = new SeckillService(
 *       new InMemorySeckillStockAdapter(), ...);  // 不需要 Redis
 */
public class InMemorySeckillStockAdapter implements SeckillStockPort {

    private final Map<Long, Integer> stock = new ConcurrentHashMap<>();
    private final Map<Long, Set<Long>> buyers = new ConcurrentHashMap<>();

    @Override
    public synchronized SeckillCheckResult checkAndDeduct(Long voucherId, Long userId, Long orderId) {
        Integer left = stock.get(voucherId);
        if (left == null) {
            return SeckillCheckResult.FAILED;
        }
        if (left <= 0) {
            return SeckillCheckResult.OUT_OF_STOCK;
        }
        Set<Long> ordered = buyers.computeIfAbsent(voucherId, k -> ConcurrentHashMap.newKeySet());
        if (!ordered.add(userId)) {
            return SeckillCheckResult.DUPLICATE_ORDER;
        }
        stock.put(voucherId, left - 1);
        return SeckillCheckResult.SUCCESS;
    }

    @Override
    public void preloadIfAbsent(Long voucherId, int initialStock) {
        stock.putIfAbsent(voucherId, initialStock);
    }

    /**
     * 测试辅助：直接初始化库存。
     * 生产环境走 preloadIfAbsent()（由 SeckillService.preloadStock() 调用）。
     */
    public void initStock(Long voucherId, int initialStock) {
        stock.put(voucherId, initialStock);
    }

    public int stockOf(Long voucherId) {
        return stock.getOrDefault(voucherId, 0);
    }
}
