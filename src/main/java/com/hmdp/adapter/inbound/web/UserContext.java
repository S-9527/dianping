package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.dto.CurrentUserHolder;

/**
 * 请求级用户上下文（ThreadLocal）。
 * 只存在于入站适配器内部，核心层通过方法参数接收 userId。
 */
public final class UserContext {

    private static final ThreadLocal<CurrentUserHolder> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(CurrentUserHolder user) {
        HOLDER.set(user);
    }

    public static CurrentUserHolder get() {
        return HOLDER.get();
    }

    /** 取当前用户 id；未登录抛异常（由全局异常处理转成 401 语义） */
    public static Long requireUserId() {
        CurrentUserHolder user = HOLDER.get();
        if (user == null) {
            throw new NotLoggedInException();
        }
        return user.getId();
    }

    public static Long currentUserIdOrNull() {
        CurrentUserHolder user = HOLDER.get();
        return user == null ? null : user.getId();
    }

    public static void clear() {
        HOLDER.remove();
    }

    /** 未登录标记异常 */
    public static class NotLoggedInException extends RuntimeException {
        public NotLoggedInException() {
            super("用户未登录");
        }
    }
}
