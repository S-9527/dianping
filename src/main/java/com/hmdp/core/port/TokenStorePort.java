package com.hmdp.core.port;

import java.util.Map;

/**
 * 【出站端口】登录令牌的存储。
 *
 * 原来业务代码直接依赖 StringRedisTemplate，
 * 现在核心只说"帮我存/取 token"，至于是 Redis、还是 JWT 无状态、还是别的，核心不关心。
 */
public interface TokenStorePort {

    void saveToken(String token, Map<String, String> userAttributes, long ttlSeconds);

    Map<Object, Object> findUserByToken(String token);

    void refreshToken(String token, long ttlSeconds);
}
