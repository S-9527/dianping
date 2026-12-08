package com.hmdp.adapter.outbound.cache;

import com.hmdp.core.port.TokenStorePort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** 【出站适配器】TokenStorePort 的 Redis Hash 实现 */
@Component
public class RedisTokenStoreAdapter implements TokenStorePort {

    private static final String TOKEN_PREFIX = "login:token:";

    private final StringRedisTemplate redis;

    public RedisTokenStoreAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void saveToken(String token, Map<String, String> userAttributes, long ttlSeconds) {
        String key = TOKEN_PREFIX + token;
        redis.opsForHash().putAll(key, new HashMap<>(userAttributes));
        redis.expire(key, ttlSeconds, TimeUnit.SECONDS);
    }

    @Override
    public Map<Object, Object> findUserByToken(String token) {
        return redis.opsForHash().entries(TOKEN_PREFIX + token);
    }

    @Override
    public void refreshToken(String token, long ttlSeconds) {
        redis.expire(TOKEN_PREFIX + token, ttlSeconds, TimeUnit.SECONDS);
    }
}
