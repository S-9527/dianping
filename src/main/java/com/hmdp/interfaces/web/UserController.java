package com.hmdp.interfaces.web;

import com.hmdp.application.auth.CurrentUser;
import com.hmdp.application.dto.LoginCommand;
import com.hmdp.application.dto.UserView;
import com.hmdp.application.user.UserAppService;
import com.hmdp.common.result.Result;
import com.hmdp.domain.user.UserInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

/**
 * 接口层（interfaces / adapter 层）。
 *
 * 它的唯一职责：HTTP 协议转换 —— 收请求、调应用服务、包 Result。
 * 业务规则一行都不写在这里。
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserAppService userAppService;

    @PostMapping("/code")
    public Result sendCode(@RequestParam("phone") String phone, HttpSession session) {
        userAppService.sendCode(phone);
        return Result.ok();
    }

    @PostMapping("/login")
    public Result login(@RequestBody LoginCommand command, HttpSession session) {
        return Result.ok(userAppService.login(command));
    }

    @PostMapping("/logout")
    public Result logout() {
        CurrentUser.clear();
        return Result.ok();
    }

    @GetMapping("/me")
    public Result me() {
        return Result.ok(CurrentUser.get());
    }

    @GetMapping("/info/{id}")
    public Result info(@PathVariable("id") Long userId) {
        UserInfo info = userAppService.findUserInfo(userId);
        if (info == null) {
            return Result.ok();
        }
        info.setCreateTime(null);
        info.setUpdateTime(null);
        return Result.ok(info);
    }

    @GetMapping("/{id}")
    public Result queryUserById(@PathVariable("id") Long userId) {
        return Result.ok(userAppService.findById(userId));
    }

    @PostMapping("/sign")
    public Result sign() {
        userAppService.sign();
        return Result.ok();
    }

    @GetMapping("/sign/count")
    public Result signCount() {
        return Result.ok(userAppService.signCount());
    }
}
