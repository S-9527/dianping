package com.hmdp.core.seckill;

import java.time.LocalDateTime;

/**
 * 秒杀订单聚合根 —— 六边形核心中最有价值的一个类。
 *
 * 它没有任何框架依赖，所以：
 *   1. 可以脱离 Spring 直接 new 出来单测
 *   2. 状态机规则无法被绕过
 *   3. 换掉整个技术栈，这个类一行都不用改
 */
public class VoucherOrder {

    public static final int STATUS_UNPAID = 1;
    public static final int STATUS_PAID = 2;
    public static final int STATUS_USED = 3;
    public static final int STATUS_CANCELLED = 4;

    private Long id;
    private Long userId;
    private Long voucherId;
    private Integer payType;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime payTime;
    private LocalDateTime useTime;
    private LocalDateTime updateTime;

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
        order.id = orderId;
        order.userId = userId;
        order.voucherId = voucherId;
        order.status = STATUS_UNPAID;
        order.createTime = LocalDateTime.now();
        return order;
    }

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

    public void use() {
        if (status == null || status != STATUS_PAID) {
            throw new IllegalStateException("只有已支付的订单才能核销，当前状态: " + status);
        }
        this.status = STATUS_USED;
        this.useTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    public void cancel() {
        if (status != null && status == STATUS_USED) {
            throw new IllegalStateException("已核销的订单不能取消");
        }
        this.status = STATUS_CANCELLED;
        this.updateTime = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getVoucherId() { return voucherId; }
    public void setVoucherId(Long voucherId) { this.voucherId = voucherId; }
    public Integer getPayType() { return payType; }
    public void setPayType(Integer payType) { this.payType = payType; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getPayTime() { return payTime; }
    public void setPayTime(LocalDateTime payTime) { this.payTime = payTime; }
    public LocalDateTime getUseTime() { return useTime; }
    public void setUseTime(LocalDateTime useTime) { this.useTime = useTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
