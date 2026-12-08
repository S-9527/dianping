package com.hmdp.adapter.outbound.cache;

import com.hmdp.core.port.CheckInPort;
import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** 【出站适配器】CheckInPort 的 Redis BitMap 实现 */
@Component
public class RedisCheckInAdapter implements CheckInPort {

    private static final String SIGN_PREFIX = "sign:";

    private final StringRedisTemplate redis;

    public RedisCheckInAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    private String key(Long userId) {
        return SIGN_PREFIX + userId + LocalDateTime.now().format(DateTimeFormatter.ofPattern(":yyyyMM"));
    }

    @Override
    public void markSigned(Long userId, int dayOfMonth) {
        redis.opsForValue().setBit(key(userId), dayOfMonth - 1, true);
    }

    @Override
    public int countConsecutiveSigns(Long userId, int dayOfMonth) {
        List<Long> result = redis.opsForValue().bitField(key(userId),
                BitFieldSubCommands.create()
                        .get(BitFieldSubCommands.BitFieldType.unsigned(dayOfMonth))
                        .valueAt(0));
        if (result == null || result.isEmpty() || result.get(0) == null) {
            return 0;
        }
        long num = result.get(0);
        if (num == 0) {
            return 0;
        }
        int count = 0;
        while ((num & 1) != 0) {
            count++;
            num >>>= 1;
        }
        return count;
    }
}
