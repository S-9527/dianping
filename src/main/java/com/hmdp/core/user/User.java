package com.hmdp.core.user;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 用户实体 —— 六边形的核心。
 *
 * 【本类的重要约束】
 * 这个包（com.hmdp.core.*）下不允许出现任何框架注解：
 * 没有 @Data、没有 @TableName、没有 @Component。
 * 连 Lombok 都不用 —— 因为 Lombok 也是编译期代码生成，
 * 会让"核心能否脱离框架编译"这个验证变得不纯粹。
 *
 * 你可以用下面的命令验证这一点：
 *   grep -rn "lombok\|springframework\|baomidou" src/main/java/com/hmdp/core/
 * 输出应当为空。
 */
public class User {

    private Long id;
    private String phone;
    private String password;
    private String nickName;
    private String icon;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 注册新用户：昵称规则属于业务规则，收在实体内部 */
    public static User register(String phone, String nickNamePrefix, String randomSuffix) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("手机号不能为空");
        }
        User user = new User();
        user.phone = phone;
        user.nickName = nickNamePrefix + randomSuffix;
        user.icon = "";
        return user;
    }

    public boolean samePhone(String otherPhone) {
        return Objects.equals(this.phone, otherPhone);
    }

    // ---- 手写 getter/setter（不用 Lombok，保持核心零依赖） ----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNickName() { return nickName; }
    public void setNickName(String nickName) { this.nickName = nickName; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
