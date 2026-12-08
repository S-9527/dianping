package com.hmdp.domain.seckill;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 秒杀订单 —— 本项目的核心聚合根。
 *
 * DDD 要点：聚合根不是贫血的 getter/setter 容器，它要守住自己的不变式（invariant）。
 * 下面每个公开方法都对应一个业务动作，且都保证"对象在任何时刻都处于合法状态"。
 */
@Data
public class VoucherOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单状态：未支付 */
    public static final int STATUS_UNPAID = 1;
    /** 订单状态：已支付 */
    public static final int STATUS_PAID = 2;
    /** 订单状态：已核销 */
    public static final int STATUS_USED = 3;
    /** 订单状态：已取消 */
    public static final int STATUS_CANCELLED = 4;
    /** 订单状态：退款中 */
    public static final int STATUS_REFUNDING = 5;
    /** 订单状态：已退款 */
    public static final int STATUS_REFUNDED = 6;

    private Long id;
    private Long userId;
    private Long voucherId;
    private Integer payType;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime payTime;
    private LocalDateTime useTime;
    private LocalDateTime refundTime;
    private LocalDateTime updateTime;

    /**
     * 工厂方法：创建一个待支付订单。
     *
     * 不变式在这里一次性保证：订单号、用户、券三者都不能为空，
     * 且新订单必然是"未支付"状态。调用方不可能造出一个残缺的订单。
     */
    public static VoucherOrder create(Long orderId, Long userId, Long voucherId) {
        if (orderId == null) {
            throw new IllegalArgumentException("订单号不能为空");
        }
        if (userId == null) {
            throw new IllegalArgumentException("下单用户不能为空");
        }
        if (voucherId == null) {
            throw new IllegalArgumentException("优惠券不能为空");
        }
        VoucherOrder order = new VoucherOrder();
        order.setId(orderId);
        order.setUserId(userId);
        order.setVoucherId(voucherId);
        order.setStatus(STATUS_UNPAID);
        order.setCreateTime(LocalDateTime.now());
        return order;
    }

    /**
     * 领域行为：支付。
     * 状态机约束收在聚合内部 —— 已支付的订单不能被再次支付，
     * 这种规则如果写在 Service 里，迟早会有人漏判。
     */
    public void pay(Integer payType) {
        if (status == null || status != STATUS_UNPAID) {
            throw new IllegalStateException("只有未支付的订单才能支付，当前状态: " + status);
        }
        if (payType == null) {
            throw new IllegalArgumentException("支付方式不能为空");
        }
        this.payType = payType;
        this.status = STATUS_PAID;
        this.payTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    /** 领域行为：核销 */
    public void use() {
        if (status == null || status != STATUS_PAID) {
            throw new IllegalStateException("只有已支付的订单才能核销，当前状态: " + status);
        }
        this.status = STATUS_USED;
        this.useTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    /** 领域行为：取消 */
    public void cancel() {
        if (status != null && status == STATUS_USED) {
            throw new IllegalStateException("已核销的订单不能取消");
        }
        this.status = STATUS_CANCELLED;
        this.updateTime = LocalDateTime.now();
    }

    public boolean isUnpaid() {
        return status != null && status == STATUS_UNPAID;
    }
}
