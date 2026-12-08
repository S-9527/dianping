package com.hmdp.interfaces.interceptor;

import com.hmdp.application.auth.CurrentUser;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 登录校验：上下文中没有用户则返回 401 */
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (CurrentUser.get() == null) {
            response.setStatus(401);
            return false;
        }
        return true;
    }
}
