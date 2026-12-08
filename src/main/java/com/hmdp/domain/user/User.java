package com.hmdp.domain.user;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体。
 *
 * DDD 要点：这里没有任何框架注解（无 @TableName、无 @TableId）。
 * 领域模型只表达业务概念，持久化细节由 infrastructure 层的 UserPO + Assembler 负责。
 */
@Data
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String phone;
    private String password;
    private String nickName;
    private String icon = "";
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /**
     * 工厂方法：注册一个新用户。
     * 把"昵称如何生成"这个业务规则收进领域模型，而不是散落在 Service 里。
     */
    public static User register(String phone, String nickNamePrefix) {
        User user = new User();
        user.setPhone(phone);
        user.setNickName(nickNamePrefix + cn.hutool.core.util.RandomUtil.randomString(10));
        user.setIcon("");
        return user;
    }
}
