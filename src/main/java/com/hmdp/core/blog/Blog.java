package com.hmdp.core.blog;

import java.time.LocalDateTime;

public class Blog {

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
    private String icon;
    private String name;
    private Boolean isLike;

    /** 发布笔记：归属用户与初始计数是业务约束，由实体保证 */
    public static Blog publish(Long userId, String title, String images, String content) {
        if (userId == null) {
            throw new IllegalArgumentException("发布者不能为空");
        }
        Blog blog = new Blog();
        blog.userId = userId;
        blog.title = title;
        blog.images = images;
        blog.content = content;
        blog.liked = 0;
        blog.comments = 0;
        return blog;
    }

    public void markAuthor(String nickName, String icon) {
        this.name = nickName;
        this.icon = icon;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getShopId() { return shopId; }
    public void setShopId(Long shopId) { this.shopId = shopId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getLiked() { return liked; }
    public void setLiked(Integer liked) { this.liked = liked; }
    public Integer getComments() { return comments; }
    public void setComments(Integer comments) { this.comments = comments; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Boolean getIsLike() { return isLike; }
    public void setIsLike(Boolean isLike) { this.isLike = isLike; }
}
