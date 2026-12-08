package com.hmdp.adapter.outbound.persistence;

import com.hmdp.adapter.outbound.persistence.mapper.UserInfoMapper;
import com.hmdp.core.user.UserInfo;
import com.hmdp.core.user.UserInfoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserInfoRepositoryAdapter implements UserInfoRepository {

    private final UserInfoMapper userInfoMapper;
    private final Assemblers assemblers;

    public UserInfoRepositoryAdapter(UserInfoMapper userInfoMapper, Assemblers assemblers) {
        this.userInfoMapper = userInfoMapper;
        this.assemblers = assemblers;
    }

    @Override
    public Optional<UserInfo> findByUserId(Long userId) {
        return Optional.ofNullable(assemblers.toUserInfo(userInfoMapper.selectById(userId)));
    }

    @Override
    public void save(UserInfo userInfo) {
        userInfoMapper.insert(assemblers.toPO(userInfo));
    }
}
