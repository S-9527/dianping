package com.hmdp.core.user;

import java.util.List;
import java.util.Optional;

/**
 * 用户仓储 —— 这是六边形的「出站端口（outbound port）」。
 *
 * 定义在核心，实现在外围（adapter）。
 * 核心不知道数据存在 MySQL 还是内存里。
 */
public interface UserRepository {

    Optional<User> findById(Long id);

    Optional<User> findByPhone(String phone);

    List<User> findAllByIds(List<Long> ids);

    List<User> findAll();

    void save(User user);

    void update(User user);
}
