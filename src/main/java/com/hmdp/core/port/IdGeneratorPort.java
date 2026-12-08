package com.hmdp.core.port;

/** 【出站端口】全局唯一 ID 生成 */
public interface IdGeneratorPort {

    Long nextId(String keyPrefix);
}
