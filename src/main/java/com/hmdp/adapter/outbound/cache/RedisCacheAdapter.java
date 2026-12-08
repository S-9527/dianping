package com.hmdp.adapter.outbound.cache;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.hmdp.core.port.CachePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 【出站适配器】CachePort 的 Redis 实现。
 *
 * 这个类实现的是 com.hmdp.core.port.CachePort（核心定义的端口）。
 * 如果哪天要把 Redis 换成 Caffeine 或者别的缓存，只需新增一个实现类，
 * 核心代码一行都不用改。
 */
@Slf4j
@Component
public class RedisCacheAdapter implements CachePort {

    private static final ExecutorService REBUILD_POOL = Executors.newFixedThreadPool(10);
    private static final long NULL_TTL_MINUTES = 2L;
    private static final String LOCK_PREFIX = "lock:";

    private final StringRedisTemplate redis;

    public RedisCacheAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void set(String key, Object value, long time, TimeUnit unit) {
        redis.opsForValue().set(key, JSONUtil.toJsonStr(value), time, unit);
    }

    @Override
    public void setWithLogicalExpire(String key, Object value, long time, TimeUnit unit) {
        RedisDataHolder holder = new RedisDataHolder();
        holder.setData(value);
        holder.setExpireTime(LocalDateTime.now().plusSeconds(unit.toSeconds(time)));
        redis.opsForValue().set(key, JSONUtil.toJsonStr(holder));
    }

    @Override
    public <R, ID> R queryWithPassThrough(String keyPrefix, ID id, Class<R> type,
                                          Function<ID, R> dbFallback, long time, TimeUnit unit) {
        String key = keyPrefix + id;
        String json = redis.opsForValue().get(key);
        if (StrUtil.isNotBlank(json)) {
            return JSONUtil.toBean(json, type);
        }
        if (json != null) {
            return null;
        }
        R r = dbFallback.apply(id);
        if (r == null) {
            redis.opsForValue().set(key, "", NULL_TTL_MINUTES, TimeUnit.MINUTES);
            return null;
        }
        set(key, r, time, unit);
        return r;
    }

    @Override
    public <R, ID> R queryWithLogicalExpire(String keyPrefix, ID id, Class<R> type,
                                            Function<ID, R> dbFallback, long time, TimeUnit unit) {
        String key = keyPrefix + id;
        String json = redis.opsForValue().get(key);
        if (StrUtil.isBlank(json)) {
            return null;
        }
        RedisDataHolder holder = JSONUtil.toBean(json, RedisDataHolder.class);
        R r = JSONUtil.toBean((JSONObject) holder.getData(), type);
        if (holder.getExpireTime().isAfter(LocalDateTime.now())) {
            return r;
        }
        String lockKey = LOCK_PREFIX + key;
        if (tryLock(lockKey)) {
            REBUILD_POOL.submit(() -> {
                try {
                    setWithLogicalExpire(key, dbFallback.apply(id), time, unit);
                } catch (Exception e) {
                    log.error("缓存重建失败, key={}", key, e);
                } finally {
                    redis.delete(lockKey);
                }
            });
        }
        return r;
    }

    @Override
    public void delete(String key) {
        redis.delete(key);
    }

    private boolean tryLock(String key) {
        Boolean flag = redis.opsForValue().setIfAbsent(key, "1", 10, TimeUnit.SECONDS);
        return BooleanUtil.isTrue(flag);
    }

    /** 逻辑过期的内部包装，只属于适配器实现细节，核心看不到 */
    @lombok.Data
    public static class RedisDataHolder {
        private LocalDateTime expireTime;
        private Object data;
    }
}
