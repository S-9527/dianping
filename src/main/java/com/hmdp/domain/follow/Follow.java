package com.hmdp.domain.follow;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class Follow implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private Long followUserId;
    private LocalDateTime createTime;

    public static Follow of(Long userId, Long followUserId) {
        Follow follow = new Follow();
        follow.setUserId(userId);
        follow.setFollowUserId(followUserId);
        return follow;
    }
}
