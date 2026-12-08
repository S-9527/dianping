package com.hmdp.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hmdp.domain.follow.Follow;
import com.hmdp.domain.follow.FollowRepository;
import com.hmdp.infrastructure.persistence.assembler.FollowAssembler;
import com.hmdp.infrastructure.persistence.mapper.FollowMapper;
import com.hmdp.infrastructure.persistence.po.FollowPO;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class FollowRepositoryImpl implements FollowRepository {

    private final FollowMapper followMapper;
    private final FollowAssembler assembler;

    public FollowRepositoryImpl(FollowMapper followMapper, FollowAssembler assembler) {
        this.followMapper = followMapper;
        this.assembler = assembler;
    }

    @Override
    public void save(Follow follow) {
        followMapper.insert(assembler.toPO(follow));
    }

    @Override
    public void remove(Long userId, Long followUserId) {
        followMapper.delete(new QueryWrapper<FollowPO>()
                .eq("user_id", userId)
                .eq("follow_user_id", followUserId));
    }

    @Override
    public boolean exists(Long userId, Long followUserId) {
        return followMapper.selectCount(new QueryWrapper<FollowPO>()
                .eq("user_id", userId)
                .eq("follow_user_id", followUserId)) > 0;
    }

    @Override
    public List<Follow> findByFollowUserId(Long followUserId) {
        List<FollowPO> pos = followMapper.selectList(
                new QueryWrapper<FollowPO>().eq("follow_user_id", followUserId));
        return pos.stream().map(assembler::toDomain).collect(Collectors.toList());
    }
}
