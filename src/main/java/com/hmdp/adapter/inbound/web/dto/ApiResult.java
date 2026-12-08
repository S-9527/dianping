package com.hmdp.adapter.inbound.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** 入站适配器的响应封装（与核心无关，纯 web 契约） */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResult {
    private Boolean success;
    private String errorMsg;
    private Object data;
    private Long total;

    public static ApiResult ok() { return new ApiResult(true, null, null, null); }
    public static ApiResult ok(Object data) { return new ApiResult(true, null, data, null); }
    public static ApiResult fail(String msg) { return new ApiResult(false, msg, null, null); }
}
