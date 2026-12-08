package com.hmdp.domain.seckill;

/**
 * 秒杀库存端口（Port）。
 *
 * DDD / 六边形要点：领域层只声明"我需要一个能校验并扣减库存的东西"，
 * 至于它是 Redis、还是内存、还是别的什么，领域层完全不关心。
 * 实现放在 infrastructure/cache 下，由 Spring 注入。
 */
public interface SeckillStockPort {

    /**
     * 原子校验并扣减库存。
     *
     * @return 校验结果
     */
    SeckillCheckResult checkAndDeduct(Long voucherId, Long userId, Long orderId);

    /** 预热库存，仅当 key 不存在时写入 */
    void preloadIfAbsent(Long voucherId, int stock);
}
