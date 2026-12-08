package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.dto.ApiResult;
import com.hmdp.adapter.inbound.web.dto.LoginRequest;
import com.hmdp.core.user.User;
import com.hmdp.core.user.UserInfo;
import com.hmdp.core.user.UserService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 【入站适配器】HTTP → 核心用例。
 *
 * 这个类只做三件事：
 *   1. 从 HTTP 请求取参数
 *   2. 调用核心的 UserService
 *   3. 把结果包装成 ApiResult
 *
 * 它不写业务规则，也不碰 Redis/DB。
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/code")
    public ApiResult sendCode(@RequestParam("phone") String phone) {
        // 验证码生成属于外围能力，这里用简单随机数演示
        String code = String.format("%06d", (int) (Math.random() * 1000000));
        userService.sendCode(phone, code);
        return ApiResult.ok();
    }

    @PostMapping("/login")
    public ApiResult login(@RequestBody LoginRequest request) {
        return ApiResult.ok(userService.login(request.getPhone(), request.getCode()));
    }

    @PostMapping("/logout")
    public ApiResult logout() {
        UserContext.clear();
        return ApiResult.ok();
    }

    @GetMapping("/me")
    public ApiResult me() {
        return ApiResult.ok(UserContext.get());
    }

    @GetMapping("/info/{id}")
    public ApiResult info(@PathVariable("id") Long userId) {
        UserInfo info = userService.findUserInfo(userId);
        if (info == null) {
            return ApiResult.ok();
        }
        info.setCreateTime(null);
        info.setUpdateTime(null);
        return ApiResult.ok(info);
    }

    @GetMapping("/{id}")
    public ApiResult queryUserById(@PathVariable("id") Long userId) {
        User user = userService.findById(userId);
        if (user == null) {
            return ApiResult.ok();
        }
        return ApiResult.ok(new UserView(user));
    }

    @PostMapping("/sign")
    public ApiResult sign() {
        userService.sign(UserContext.requireUserId(), LocalDateTime.now().getDayOfMonth());
        return ApiResult.ok();
    }

    @GetMapping("/sign/count")
    public ApiResult signCount() {
        return ApiResult.ok(userService.signCount(
                UserContext.requireUserId(), LocalDateTime.now().getDayOfMonth()));
    }

    /** 对外视图：隐藏 password 等敏感字段 */
    public static class UserView {
        private final Long id;
        private final String nickName;
        private final String icon;

        public UserView(User user) {
            this.id = user.getId();
            this.nickName = user.getNickName();
            this.icon = user.getIcon();
        }

        public Long getId() { return id; }
        public String getNickName() { return nickName; }
        public String getIcon() { return icon; }
    }
}
