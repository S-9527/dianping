package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.dto.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 【入站适配器】把核心抛出的异常翻译成 HTTP 契约。
 *
 * 核心层用 IllegalArgumentException / IllegalStateException 表达业务失败，
 * 不需要知道 "Result" 这个类长什么样。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserContext.NotLoggedInException.class)
    public ApiResult handleNotLoggedIn(UserContext.NotLoggedInException e) {
        return ApiResult.fail("用户未登录");
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ApiResult handleBusiness(RuntimeException e) {
        log.warn("业务校验失败: {}", e.getMessage());
        return ApiResult.fail(e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ApiResult handleOther(RuntimeException e) {
        log.error("服务器异常", e);
        return ApiResult.fail("服务器异常");
    }
}
