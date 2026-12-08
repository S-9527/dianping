package com.hmdp.user.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hmdp.user.api.dto.LoginFormDTO;
import com.hmdp.common.result.Result;
import com.hmdp.user.api.entity.User;

import javax.servlet.http.HttpSession;

public interface IUserService extends IService<User> {

    Result sendCode(String phone, HttpSession session);

    Result login(LoginFormDTO loginForm, HttpSession session);

    Result sign();

    Result signCount();
}
