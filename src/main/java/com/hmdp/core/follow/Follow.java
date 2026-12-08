package com.hmdp.core.follow;

import java.time.LocalDateTime;

public class Follow {

    private Long id;
    private Long userId;
    private Long followUserId;
    private LocalDateTime createTime;

    public static Follow of(Long userId, Long followUserId) {
        if (userId == null || followUserId == null) {
            throw new IllegalArgumentException("关注关系双方不能为空");
        }
        if (userId.equals(followUserId)) {
            throw new IllegalArgumentException("不能关注自己");
        }
        Follow follow = new Follow();
        follow.userId = userId;
        follow.followUserId = followUserId;
        return follow;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getFollowUserId() { return followUserId; }
    public void setFollowUserId(Long followUserId) { this.followUserId = followUserId; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
