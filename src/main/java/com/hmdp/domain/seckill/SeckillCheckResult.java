package com.hmdp.domain.seckill;

/**
 * 秒杀资格校验结果。
 *
 * 用枚举而不是魔法数字（0/1/2），让 Lua 脚本的返回值在 Java 侧有明确语义。
 */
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

    /** 把 Lua 脚本返回的数字翻译成枚举 */
    public static SeckillCheckResult fromCode(int code) {
        switch (code) {
            case 0:
                return SUCCESS;
            case 1:
                return OUT_OF_STOCK;
            case 2:
                return DUPLICATE_ORDER;
            default:
                return FAILED;
        }
    }
}
