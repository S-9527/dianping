package com.hmdp.infrastructure.persistence.assembler;

import com.hmdp.domain.user.User;
import com.hmdp.domain.user.UserInfo;
import com.hmdp.infrastructure.persistence.po.UserInfoPO;
import com.hmdp.infrastructure.persistence.po.UserPO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * 装配器：负责 PO 与领域对象之间的转换。
 *
 * DDD 要点：这是"防腐层"的一部分。领域对象不认识 PO，
 * 转换逻辑集中在这里，改表结构时只需要改这一个类。
 */
@Component
public class UserAssembler {

    public User toDomain(UserPO po) {
        if (po == null) {
            return null;
        }
        User user = new User();
        BeanUtils.copyProperties(po, user);
        return user;
    }

    public UserPO toPO(User user) {
        if (user == null) {
            return null;
        }
        UserPO po = new UserPO();
        BeanUtils.copyProperties(user, po);
        return po;
    }

    public UserInfo toDomain(UserInfoPO po) {
        if (po == null) {
            return null;
        }
        UserInfo info = new UserInfo();
        BeanUtils.copyProperties(po, info);
        return info;
    }

    public UserInfoPO toPO(UserInfo info) {
        if (info == null) {
            return null;
        }
        UserInfoPO po = new UserInfoPO();
        BeanUtils.copyProperties(info, po);
        return po;
    }
}
