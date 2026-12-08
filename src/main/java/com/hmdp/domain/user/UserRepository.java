package com.hmdp.domain.user;

import java.util.List;
import java.util.Optional;

/**
 * 仓储接口（Repository）。
 *
 * DDD 要点：接口定义在领域层，实现放在 infrastructure 层。
 * 这就是"依赖倒置"——领域层不知道 MySQL 的存在，却能被 MySQL 实现。
 */
public interface UserRepository {

    Optional<User> findById(Long id);

    Optional<User> findByPhone(String phone);

    void save(User user);

    void update(User user);

    /** 批量按 ID 查询，保持传入顺序 */
    List<User> findAllByIds(List<Long> ids);

    /** 查询全部用户（演示/测试用） */
    List<User> findAll();
}
