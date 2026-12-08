package com.hmdp.adapter.outbound.persistence;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hmdp.adapter.outbound.persistence.mapper.UserMapper;
import com.hmdp.adapter.outbound.persistence.po.UserPO;
import com.hmdp.core.user.User;
import com.hmdp.core.user.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** 出站适配器：实现 core 的 UserRepository 端口，数据来自 MySQL */
@Repository
public class UserRepositoryAdapter implements UserRepository {

    private final UserMapper userMapper;
    private final Assemblers assemblers;

    public UserRepositoryAdapter(UserMapper userMapper, Assemblers assemblers) {
        this.userMapper = userMapper;
        this.assemblers = assemblers;
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(assemblers.toUser(userMapper.selectById(id)));
    }

    @Override
    public Optional<User> findByPhone(String phone) {
        return Optional.ofNullable(assemblers.toUser(
                userMapper.selectOne(new QueryWrapper<UserPO>().eq("phone", phone))));
    }

    @Override
    public List<User> findAllByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        String idStr = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        return userMapper.selectList(new QueryWrapper<UserPO>()
                        .in("id", ids).last("order by field(id," + idStr + ")"))
                .stream().map(assemblers::toUser).collect(Collectors.toList());
    }

    @Override
    public List<User> findAll() {
        return userMapper.selectList(null).stream()
                .map(assemblers::toUser).collect(Collectors.toList());
    }

    @Override
    public void save(User user) {
        UserPO po = assemblers.toPO(user);
        userMapper.insert(po);
        user.setId(po.getId());
    }

    @Override
    public void update(User user) {
        userMapper.updateById(assemblers.toPO(user));
    }
}
