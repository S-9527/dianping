package com.hmdp.application.follow;

import cn.hutool.core.bean.BeanUtil;
import com.hmdp.application.auth.CurrentUser;
import com.hmdp.application.dto.UserView;
import com.hmdp.common.constant.RedisConstants;
import com.hmdp.domain.follow.Follow;
import com.hmdp.domain.follow.FollowRepository;
import com.hmdp.domain.user.User;
import com.hmdp.domain.user.UserRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FollowAppService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final StringRedisTemplate stringRedisTemplate;

    public FollowAppService(FollowRepository followRepository,
                            UserRepository userRepository,
                            StringRedisTemplate stringRedisTemplate) {
        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void follow(Long followUserId, Boolean isFollow) {
        Long userId = CurrentUser.requireUserId();
        String key = RedisConstants.FOLLOW_KEY + userId;
        if (Boolean.TRUE.equals(isFollow)) {
            followRepository.save(Follow.of(userId, followUserId));
            stringRedisTemplate.opsForSet().add(key, followUserId.toString());
        } else {
            followRepository.remove(userId, followUserId);
            stringRedisTemplate.opsForSet().remove(key, followUserId.toString());
        }
    }

    public boolean isFollow(Long followUserId) {
        Long userId = CurrentUser.requireUserId();
        return followRepository.exists(userId, followUserId);
    }

    /** 共同关注（Redis Set 求交集） */
    public List<UserView> findCommonFollows(Long otherUserId) {
        Long userId = CurrentUser.requireUserId();
        String key = RedisConstants.FOLLOW_KEY + userId;
        String otherKey = RedisConstants.FOLLOW_KEY + otherUserId;
        Set<String> intersect = stringRedisTemplate.opsForSet().intersect(key, otherKey);
        if (intersect == null || intersect.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> ids = intersect.stream().map(Long::valueOf).collect(Collectors.toList());
        return userRepository.findAllByIds(ids).stream()
                .map(this::toView)
                .collect(Collectors.toList());
    }

    private UserView toView(User user) {
        UserView view = new UserView();
        BeanUtil.copyProperties(user, view);
        return view;
    }
}
