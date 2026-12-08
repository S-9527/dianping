package com.hmdp.application.dto;

import lombok.Data;

/** 登录命令 */
@Data
public class LoginCommand {
    private String phone;
    private String code;
    private String password;
}
