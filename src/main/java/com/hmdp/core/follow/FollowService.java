package com.hmdp.core.follow;

import com.hmdp.core.port.FollowGraphPort;
import com.hmdp.core.user.User;
import com.hmdp.core.user.UserRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** 关注用例 */
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final FollowGraphPort followGraphPort;

    public FollowService(FollowRepository followRepository,
                         UserRepository userRepository,
                         FollowGraphPort followGraphPort) {
        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.followGraphPort = followGraphPort;
    }

    public void follow(Long userId, Long followUserId, boolean isFollow) {
        if (isFollow) {
            followRepository.save(Follow.of(userId, followUserId));
            followGraphPort.add(userId, followUserId);
        } else {
            followRepository.remove(userId, followUserId);
            followGraphPort.remove(userId, followUserId);
        }
    }

    public boolean isFollow(Long userId, Long followUserId) {
        return followRepository.exists(userId, followUserId);
    }

    public List<User> findCommonFollows(Long userId, Long otherUserId) {
        Set<Long> intersect = followGraphPort.intersect(userId, otherUserId);
        if (intersect == null || intersect.isEmpty()) {
            return Collections.emptyList();
        }
        return userRepository.findAllByIds(new ArrayList<>(intersect));
    }
}
