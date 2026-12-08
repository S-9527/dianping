package com.hmdp.core.port;

import com.hmdp.core.seckill.SeckillCheckResult;

/**
 * 【出站端口】核心需要"原子校验并扣减库存"的能力。
 *
 * 这是六边形架构的核心思想：
 *   核心只声明「我需要什么能力」，不关心「谁来实现、怎么实现」。
 *
 * 谁实现它？（见 adapter/outbound/）
 *   - RedisSeckillStockAdapter   → Redis + Lua（生产用）
 *   - InMemorySeckillStockAdapter → 纯内存（单测用，无需 Redis）
 *
 * 两个实现可以互换，核心代码完全不变 —— 这就是端口适配器的价值。
 */
public interface SeckillStockPort {

    SeckillCheckResult checkAndDeduct(Long voucherId, Long userId, Long orderId);

    void preloadIfAbsent(Long voucherId, int stock);
}
