package com.hmdp.adapter.inbound.web.interceptor;

import com.hmdp.adapter.inbound.web.UserContext;
import com.hmdp.adapter.inbound.web.dto.CurrentUserHolder;
import com.hmdp.core.port.TokenStorePort;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/** 【入站适配器】从请求头取 token，还原当前用户，并续期 */
public class TokenRefreshInterceptor implements HandlerInterceptor {

    private final TokenStorePort tokenStore;

    public TokenRefreshInterceptor(TokenStorePort tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("authorization");
        if (token == null || token.trim().isEmpty()) {
            return true;
        }
        Map<Object, Object> attrs = tokenStore.findUserByToken(token);
        if (attrs == null || attrs.isEmpty()) {
            return true;
        }
        CurrentUserHolder user = new CurrentUserHolder();
        Object id = attrs.get("id");
        if (id != null) {
            user.setId(Long.valueOf(id.toString()));
        }
        user.setNickName(attrs.get("nickName") == null ? null : attrs.get("nickName").toString());
        user.setIcon(attrs.get("icon") == null ? null : attrs.get("icon").toString());
        UserContext.set(user);
        tokenStore.refreshToken(token, 1800);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
