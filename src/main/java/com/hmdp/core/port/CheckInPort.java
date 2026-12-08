package com.hmdp.core.port;

/**
 * 【出站端口】用户签到（按位存储）。
 */
public interface CheckInPort {

    void markSigned(Long userId, int dayOfMonth);

    int countConsecutiveSigns(Long userId, int dayOfMonth);
}
