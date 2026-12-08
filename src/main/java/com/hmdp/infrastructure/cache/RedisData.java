package com.hmdp.infrastructure.cache;

import lombok.Data;

import java.time.LocalDateTime;

/** 逻辑过期包装：数据 + 逻辑过期时间 */
@Data
public class RedisData {
    private LocalDateTime expireTime;
    private Object data;
}
