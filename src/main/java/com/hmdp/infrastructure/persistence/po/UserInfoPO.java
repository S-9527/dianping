package com.hmdp.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * tb_user_info 表的持久化对象（PO）。
 *
 * DDD 要点：PO 是"数据库长什么样"，领域对象是"业务长什么样"。
 * 两者分开，才能让领域模型不受表结构变更影响（反之亦然）。
 */
@Data
@TableName("tb_user_info")
public class UserInfoPO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;
    private String city;
    private String introduce;
    private Integer fans;
    private Integer followee;
    private Boolean gender;
    private java.time.LocalDate birthday;
    private Integer credits;
    private Boolean level;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
