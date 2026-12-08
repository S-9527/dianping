package com.hmdp.domain.blog;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 探店笔记聚合根。
 */
@Data
public class Blog implements Serializable {

    private static final long serialVersionUID = 1L;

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

    /** 以下三个是查询时装配的展示字段，不属于聚合自身状态 */
    private String icon;
    private String name;
    private Boolean isLike;

    /**
     * 领域行为：发布笔记时确定归属用户。
     * 让"谁发的"成为聚合内部的一致性约束，而不是靠调用方记得 setUserId。
     */
    public static Blog publish(Long userId, String title, String images, String content) {
        Blog blog = new Blog();
        blog.setUserId(userId);
        blog.setTitle(title);
        blog.setImages(images);
        blog.setContent(content);
        blog.setLiked(0);
        blog.setComments(0);
        return blog;
    }
}
