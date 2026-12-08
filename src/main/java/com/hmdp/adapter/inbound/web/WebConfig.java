package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.interceptor.LoginRequiredInterceptor;
import com.hmdp.adapter.inbound.web.interceptor.TokenRefreshInterceptor;
import com.hmdp.core.port.TokenStorePort;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final TokenStorePort tokenStore;

    public WebConfig(TokenStorePort tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginRequiredInterceptor())
                .excludePathPatterns(
                        "/user/login",
                        "/upload/**",
                        "/voucher/**",
                        "/user/code",
                        "/shop/**",
                        "/shop-type/**",
                        "/blog/hot"
                ).order(1);
        registry.addInterceptor(new TokenRefreshInterceptor(tokenStore))
                .addPathPatterns("/**").order(0);
    }
}
