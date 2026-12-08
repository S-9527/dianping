package com.hmdp.adapter.inbound.web.interceptor;

import com.hmdp.adapter.inbound.web.UserContext;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 【入站适配器】登录校验拦截器 */
public class LoginRequiredInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (UserContext.get() == null) {
            response.setStatus(401);
            return false;
        }
        return true;
    }
}
