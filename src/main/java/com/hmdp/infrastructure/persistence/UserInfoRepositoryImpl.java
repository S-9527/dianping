package com.hmdp.infrastructure.persistence;

import com.hmdp.domain.user.UserInfo;
import com.hmdp.domain.user.UserInfoRepository;
import com.hmdp.infrastructure.persistence.assembler.UserAssembler;
import com.hmdp.infrastructure.persistence.mapper.UserInfoMapper;
import com.hmdp.infrastructure.persistence.po.UserInfoPO;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserInfoRepositoryImpl implements UserInfoRepository {

    private final UserInfoMapper userInfoMapper;
    private final UserAssembler assembler;

    public UserInfoRepositoryImpl(UserInfoMapper userInfoMapper, UserAssembler assembler) {
        this.userInfoMapper = userInfoMapper;
        this.assembler = assembler;
    }

    @Override
    public Optional<UserInfo> findByUserId(Long userId) {
        return Optional.ofNullable(assembler.toDomain(userInfoMapper.selectById(userId)));
    }

    @Override
    public void save(UserInfo userInfo) {
        userInfoMapper.insert(assembler.toPO(userInfo));
    }
}
