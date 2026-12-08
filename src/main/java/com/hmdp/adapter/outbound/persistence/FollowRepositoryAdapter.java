package com.hmdp.adapter.outbound.persistence;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hmdp.adapter.outbound.persistence.mapper.FollowMapper;
import com.hmdp.adapter.outbound.persistence.po.FollowPO;
import com.hmdp.core.follow.Follow;
import com.hmdp.core.follow.FollowRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class FollowRepositoryAdapter implements FollowRepository {

    private final FollowMapper followMapper;
    private final Assemblers assemblers;

    public FollowRepositoryAdapter(FollowMapper followMapper, Assemblers assemblers) {
        this.followMapper = followMapper;
        this.assemblers = assemblers;
    }

    @Override
    public void save(Follow follow) {
        followMapper.insert(assemblers.toPO(follow));
    }

    @Override
    public void remove(Long userId, Long followUserId) {
        followMapper.delete(new QueryWrapper<FollowPO>()
                .eq("user_id", userId).eq("follow_user_id", followUserId));
    }

    @Override
    public boolean exists(Long userId, Long followUserId) {
        return followMapper.selectCount(new QueryWrapper<FollowPO>()
                .eq("user_id", userId).eq("follow_user_id", followUserId)) > 0;
    }

    @Override
    public List<Follow> findByFollowUserId(Long followUserId) {
        return followMapper.selectList(new QueryWrapper<FollowPO>()
                        .eq("follow_user_id", followUserId))
                .stream().map(assemblers::toFollow).collect(Collectors.toList());
    }
}
