package com.hmdp.core.port;

/** 【出站端口】密码哈希 */
public interface PasswordHasherPort {

    String encode(String rawPassword);

    boolean matches(String encodedPassword, String rawPassword);
}
