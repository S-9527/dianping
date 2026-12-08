package com.hmdp.adapter.outbound.cache;

import com.hmdp.core.port.FeedPort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** 【出站适配器】FeedPort 的 Redis ZSet 实现（score = 发布时间戳） */
@Component
public class RedisFeedAdapter implements FeedPort {

    private static final String FEED_PREFIX = "feed:";

    private final StringRedisTemplate redis;

    public RedisFeedAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void push(Long userId, Long blogId, long timestamp) {
        redis.opsForZSet().add(FEED_PREFIX + userId, blogId.toString(), timestamp);
    }

    @Override
    public FeedPage reverseRangeByScore(Long userId, long max, int offset, int count) {
        Set<ZSetOperations.TypedTuple<String>> tuples = redis.opsForZSet()
                .reverseRangeByScoreWithScores(FEED_PREFIX + userId, 0, max, offset, count);
        if (tuples == null || tuples.isEmpty()) {
            return new FeedPage(new ArrayList<>(), 0, 0);
        }
        List<Long> ids = new ArrayList<>(tuples.size());
        long minTime = 0;
        int os = 1;
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            ids.add(Long.valueOf(tuple.getValue()));
            long time = tuple.getScore().longValue();
            if (time == minTime) {
                os++;
            } else {
                minTime = time;
                os = 1;
            }
        }
        return new FeedPage(ids, minTime, os);
    }
}
