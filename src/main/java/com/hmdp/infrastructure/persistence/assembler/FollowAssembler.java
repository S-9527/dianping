package com.hmdp.infrastructure.persistence.assembler;

import com.hmdp.domain.follow.Follow;
import com.hmdp.infrastructure.persistence.po.FollowPO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class FollowAssembler {

    public Follow toDomain(FollowPO po) {
        if (po == null) {
            return null;
        }
        Follow follow = new Follow();
        BeanUtils.copyProperties(po, follow);
        return follow;
    }

    public FollowPO toPO(Follow follow) {
        if (follow == null) {
            return null;
        }
        FollowPO po = new FollowPO();
        BeanUtils.copyProperties(follow, po);
        return po;
    }
}
