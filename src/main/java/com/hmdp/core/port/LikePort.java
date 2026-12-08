package com.hmdp.core.port;

import java.util.List;

/**
 * 【出站端口】点赞关系存储（ZSet，按时间排序）。
 */
public interface LikePort {

    boolean isLiked(String key, Long userId);

    void like(String key, Long userId);

    void unlike(String key, Long userId);

    List<Long> topLikedUserIds(String key, int topN);
}
