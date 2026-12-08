package com.hmdp.adapter.inbound.web.dto;

import lombok.Data;

/** 当前登录用户（web 层上下文） */
@Data
public class CurrentUserHolder {
    private Long id;
    private String nickName;
    private String icon;
}
