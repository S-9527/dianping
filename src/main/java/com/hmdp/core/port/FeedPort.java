package com.hmdp.core.port;

import java.util.List;

/**
 * 【出站端口】关注流收件箱（ZSet）。
 */
public interface FeedPort {

    void push(Long userId, Long blogId, long timestamp);

    /** 滚动分页取数据，返回 blogId 列表（按时间倒序） */
    FeedPage reverseRangeByScore(Long userId, long max, int offset, int count);

    /** 分页结果：博客 id + 最小时间戳 + 时间戳相同项数量 */
    class FeedPage {
        private final List<Long> ids;
        private final long minTime;
        private final int offset;

        public FeedPage(List<Long> ids, long minTime, int offset) {
            this.ids = ids;
            this.minTime = minTime;
            this.offset = offset;
        }

        public List<Long> getIds() { return ids; }
        public long getMinTime() { return minTime; }
        public int getOffset() { return offset; }
    }
}
