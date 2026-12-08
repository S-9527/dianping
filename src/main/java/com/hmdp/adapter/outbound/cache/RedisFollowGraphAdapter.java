package com.hmdp.adapter.outbound.cache;

import com.hmdp.core.port.FollowGraphPort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/** 【出站适配器】FollowGraphPort 的 Redis Set 实现 */
@Component
public class RedisFollowGraphAdapter implements FollowGraphPort {

    private static final String FOLLOW_PREFIX = "follows:";

    private final StringRedisTemplate redis;

    public RedisFollowGraphAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void add(Long userId, Long followUserId) {
        redis.opsForSet().add(FOLLOW_PREFIX + userId, followUserId.toString());
    }

    @Override
    public void remove(Long userId, Long followUserId) {
        redis.opsForSet().remove(FOLLOW_PREFIX + userId, followUserId.toString());
    }

    @Override
    public Set<Long> intersect(Long userId, Long otherUserId) {
        Set<String> result = redis.opsForSet()
                .intersect(FOLLOW_PREFIX + userId, FOLLOW_PREFIX + otherUserId);
        if (result == null || result.isEmpty()) {
            return new HashSet<>();
        }
        Set<Long> ids = new HashSet<>(result.size());
        for (String s : result) {
            ids.add(Long.valueOf(s));
        }
        return ids;
    }
}
