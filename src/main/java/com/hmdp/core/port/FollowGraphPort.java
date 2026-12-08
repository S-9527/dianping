package com.hmdp.core.port;

import java.util.Set;

/**
 * 【出站端口】关注关系图（Redis Set，用于快速求共同关注）。
 */
public interface FollowGraphPort {

    void add(Long userId, Long followUserId);

    void remove(Long userId, Long followUserId);

    Set<Long> intersect(Long userId, Long otherUserId);
}
