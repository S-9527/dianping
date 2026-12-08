package com.hmdp.infrastructure.cache;

import com.hmdp.common.constant.RedisConstants;
import com.hmdp.domain.seckill.SeckillCheckResult;
import com.hmdp.domain.seckill.SeckillStockPort;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 秒杀库存端口（SeckillStockPort）的 Redis 适配器。
 *
 * 这是 DDD 依赖倒置最直观的例子：
 * 领域层只声明了 SeckillStockPort 接口，完全不知道 Redis 的存在；
 * 这里用 Redis + Lua 实现它，领域层一行代码都不用改。
 */
@Component
public class RedisSeckillStockAdapter implements SeckillStockPort {

    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;

    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("seckill.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
    }

    private final StringRedisTemplate stringRedisTemplate;

    public RedisSeckillStockAdapter(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public SeckillCheckResult checkAndDeduct(Long voucherId, Long userId, Long orderId) {
        Long result = stringRedisTemplate.execute(
                SECKILL_SCRIPT,
                Collections.emptyList(),
                voucherId.toString(), userId.toString(), String.valueOf(orderId)
        );
        int code = result == null ? -1 : result.intValue();
        return SeckillCheckResult.fromCode(code);
    }

    @Override
    public void preloadIfAbsent(Long voucherId, int stock) {
        stringRedisTemplate.opsForValue()
                .setIfAbsent(RedisConstants.SECKILL_STOCK_KEY + voucherId, String.valueOf(stock));
    }
}
