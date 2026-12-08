package com.hmdp.common.exception;

/**
 * 业务异常。应用层用它表达"业务规则不满足"，由接口层统一翻译成 Result.fail。
 */
public class BizException extends RuntimeException {
    public BizException(String message) {
        super(message);
    }
}
