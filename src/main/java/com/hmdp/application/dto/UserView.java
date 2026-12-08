package com.hmdp.application.dto;

import lombok.Data;

/** 用户对外视图对象（接口层返回给前端），与领域对象解耦 */
@Data
public class UserView {
    private Long id;
    private String nickName;
    private String icon;
}
