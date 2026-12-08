package com.hmdp.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * tb_blog 表的持久化对象（PO）。
 *
 * DDD 要点：PO 是"数据库长什么样"，领域对象是"业务长什么样"。
 * 两者分开，才能让领域模型不受表结构变更影响（反之亦然）。
 */
@Data
@TableName("tb_blog")
public class BlogPO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long shopId;
    private Long userId;
    private String title;
    private String images;
    private String content;
    private Integer liked;
    private Integer comments;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
