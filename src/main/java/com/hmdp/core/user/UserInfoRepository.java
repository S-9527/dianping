package com.hmdp.core.user;

import java.util.Optional;

public interface UserInfoRepository {

    Optional<UserInfo> findByUserId(Long userId);

    void save(UserInfo userInfo);
}
