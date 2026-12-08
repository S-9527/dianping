package com.hmdp.core.port;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 【出站端口】通用缓存能力。
 *
 * 六边形架构里，缓存也是"外围"能力，核心通过端口使用它。
 * 这样单元测试时可以塞一个内存实现，完全不需要 Redis。
 */
public interface CachePort {

    void set(String key, Object value, long time, TimeUnit unit);

    void setWithLogicalExpire(String key, Object value, long time, TimeUnit unit);

    /** 缓存穿透：空值也缓存 */
    <R, ID> R queryWithPassThrough(String keyPrefix, ID id, Class<R> type,
                                   Function<ID, R> dbFallback, long time, TimeUnit unit);

    /** 缓存击穿：逻辑过期 + 互斥锁重建 */
    <R, ID> R queryWithLogicalExpire(String keyPrefix, ID id, Class<R> type,
                                     Function<ID, R> dbFallback, long time, TimeUnit unit);

    void delete(String key);
}
