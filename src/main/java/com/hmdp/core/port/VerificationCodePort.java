package com.hmdp.core.port;

/**
 * 【出站端口】验证码的生成与校验存储。
 */
public interface VerificationCodePort {

    void save(String phone, String code, long ttlSeconds);

    String find(String phone);
}
