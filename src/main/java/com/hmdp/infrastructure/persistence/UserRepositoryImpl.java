package com.hmdp.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hmdp.domain.user.User;
import com.hmdp.domain.user.UserRepository;
import com.hmdp.infrastructure.persistence.assembler.UserAssembler;
import com.hmdp.infrastructure.persistence.mapper.UserMapper;
import com.hmdp.infrastructure.persistence.po.UserPO;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 用户仓储实现。
 *
 * 注意 package：这是 infrastructure 层，实现了 domain 层声明的 UserRepository 接口。
 * 依赖方向是 infrastructure -> domain，永远不会反过来。
 */
@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;
    private final UserAssembler assembler;

    public UserRepositoryImpl(UserMapper userMapper, UserAssembler assembler) {
        this.userMapper = userMapper;
        this.assembler = assembler;
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(assembler.toDomain(userMapper.selectById(id)));
    }

    @Override
    public Optional<User> findByPhone(String phone) {
        UserPO po = userMapper.selectOne(new QueryWrapper<UserPO>().eq("phone", phone));
        return Optional.ofNullable(assembler.toDomain(po));
    }

    @Override
    public void save(User user) {
        UserPO po = assembler.toPO(user);
        userMapper.insert(po);
        // 回填数据库生成的主键，保证领域对象与库内一致
        user.setId(po.getId());
    }

    @Override
    public void update(User user) {
        userMapper.updateById(assembler.toPO(user));
    }

    @Override
    public List<User> findAll() {
        return userMapper.selectList(null).stream()
                .map(assembler::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findAllByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        // 保持传入顺序：order by field(id, ...)
        String idStr = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        List<UserPO> pos = userMapper.selectList(
                new QueryWrapper<UserPO>().in("id", ids).last("order by field(id," + idStr + ")"));
        return pos.stream().map(assembler::toDomain).collect(Collectors.toList());
    }
}
