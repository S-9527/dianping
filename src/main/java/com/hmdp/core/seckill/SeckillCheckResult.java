package com.hmdp.core.seckill;

/** 秒杀资格校验结果 */
public enum SeckillCheckResult {

    SUCCESS("秒杀成功"),
    OUT_OF_STOCK("库存不足"),
    DUPLICATE_ORDER("不能重复下单"),
    FAILED("秒杀失败");

    private final String message;

    SeckillCheckResult(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return this == SUCCESS;
    }

    public static SeckillCheckResult fromCode(int code) {
        switch (code) {
            case 0: return SUCCESS;
            case 1: return OUT_OF_STOCK;
            case 2: return DUPLICATE_ORDER;
            default: return FAILED;
        }
    }
}
