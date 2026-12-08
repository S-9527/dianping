package com.hmdp.domain.follow;

import java.util.List;

public interface FollowRepository {

    void save(Follow follow);

    void remove(Long userId, Long followUserId);

    boolean exists(Long userId, Long followUserId);

    List<Follow> findByFollowUserId(Long followUserId);
}
