package com.hmdp.adapter.outbound.cache;

import com.hmdp.core.port.VerificationCodePort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/** 【出站适配器】VerificationCodePort 的 Redis 实现 */
@Component
public class RedisVerificationCodeAdapter implements VerificationCodePort {

    private static final String CODE_PREFIX = "login:code:";

    private final StringRedisTemplate redis;

    public RedisVerificationCodeAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void save(String phone, String code, long ttlSeconds) {
        redis.opsForValue().set(CODE_PREFIX + phone, code, ttlSeconds, TimeUnit.SECONDS);
    }

    @Override
    public String find(String phone) {
        return redis.opsForValue().get(CODE_PREFIX + phone);
    }
}
