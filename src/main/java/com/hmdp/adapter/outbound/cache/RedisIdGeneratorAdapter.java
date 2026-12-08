package com.hmdp.adapter.outbound.cache;

import com.hmdp.core.port.IdGeneratorPort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/** 【出站适配器】IdGeneratorPort 的 Redis 自增实现 */
@Component
public class RedisIdGeneratorAdapter implements IdGeneratorPort {

    private static final long BEGIN_TIMESTAMP = 1640995200L;
    private static final int COUNT_BITS = 32;

    private final StringRedisTemplate redis;

    public RedisIdGeneratorAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public Long nextId(String keyPrefix) {
        LocalDateTime now = LocalDateTime.now();
        long timestamp = now.toEpochSecond(ZoneOffset.UTC) - BEGIN_TIMESTAMP;
        String date = now.format(DateTimeFormatter.ofPattern("yyyy:MM:dd"));
        Long count = redis.opsForValue().increment("icr:" + keyPrefix + ":" + date);
        return timestamp << COUNT_BITS | count;
    }
}
