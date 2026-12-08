package com.hmdp.adapter.outbound.cache;

import com.hmdp.core.port.SeckillStockPort;
import com.hmdp.core.seckill.SeckillCheckResult;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 【出站适配器】SeckillStockPort 的 Redis + Lua 实现。
 *
 * 这个类的存在，是六边形架构最直接的证明：
 * 核心的 SeckillService 里完全看不到 Redis 和 Lua，
 * 但它确实在用 Redis + Lua 做原子扣减。
 */
@Component
public class RedisSeckillStockAdapter implements SeckillStockPort {

    private static final String STOCK_KEY = "seckill:stock:";
    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;

    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("seckill.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
    }

    private final StringRedisTemplate redis;

    public RedisSeckillStockAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public SeckillCheckResult checkAndDeduct(Long voucherId, Long userId, Long orderId) {
        Long result = redis.execute(SECKILL_SCRIPT, Collections.emptyList(),
                voucherId.toString(), userId.toString(), String.valueOf(orderId));
        return SeckillCheckResult.fromCode(result == null ? -1 : result.intValue());
    }

    @Override
    public void preloadIfAbsent(Long voucherId, int stock) {
        redis.opsForValue().setIfAbsent(STOCK_KEY + voucherId, String.valueOf(stock));
    }
}
