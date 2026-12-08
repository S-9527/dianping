package com.hmdp.adapter.inbound.web.dto;

import lombok.Data;

/** 登录请求体 */
@Data
public class LoginRequest {
    private String phone;
    private String code;
    private String password;
}
