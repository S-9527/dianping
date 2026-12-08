package com.hmdp.adapter.outbound.cache;

import com.hmdp.core.port.LikePort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** 【出站适配器】LikePort 的 Redis ZSet 实现（score = 点赞时间戳） */
@Component
public class RedisLikeAdapter implements LikePort {

    private final StringRedisTemplate redis;

    public RedisLikeAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public boolean isLiked(String key, Long userId) {
        return redis.opsForZSet().score(key, userId.toString()) != null;
    }

    @Override
    public void like(String key, Long userId) {
        redis.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
    }

    @Override
    public void unlike(String key, Long userId) {
        redis.opsForZSet().remove(key, userId.toString());
    }

    @Override
    public List<Long> topLikedUserIds(String key, int topN) {
        Set<String> top = redis.opsForZSet().range(key, 0, topN - 1);
        if (top == null || top.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> ids = new ArrayList<>(top.size());
        for (String s : top) {
            ids.add(Long.valueOf(s));
        }
        return ids;
    }
}
