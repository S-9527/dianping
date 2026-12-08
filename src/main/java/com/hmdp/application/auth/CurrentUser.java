package com.hmdp.application.auth;

import com.hmdp.application.dto.UserView;

/**
 * 当前登录用户上下文（ThreadLocal）。
 * 由接口层的拦截器写入，应用层只读。
 */
public class CurrentUser {

    private static final ThreadLocal<UserView> HOLDER = new ThreadLocal<>();

    public static void set(UserView user) {
        HOLDER.set(user);
    }

    public static UserView get() {
        return HOLDER.get();
    }

    public static Long requireUserId() {
        UserView user = HOLDER.get();
        if (user == null) {
            throw new IllegalStateException("用户未登录");
        }
        return user.getId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
