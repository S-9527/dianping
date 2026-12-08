package com.hmdp.core.voucher;

import java.time.LocalDateTime;

public class SeckillVoucher {

    private Long voucherId;
    private Integer stock;
    private LocalDateTime createTime;
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
    private LocalDateTime updateTime;

    public static SeckillVoucher of(Voucher voucher) {
        SeckillVoucher sv = new SeckillVoucher();
        sv.voucherId = voucher.getId();
        sv.stock = voucher.getStock();
        sv.beginTime = voucher.getBeginTime();
        sv.endTime = voucher.getEndTime();
        return sv;
    }

    /** 判断当前是否在秒杀时间窗内 */
    public boolean isOpenAt(LocalDateTime now) {
        if (beginTime != null && now.isBefore(beginTime)) {
            return false;
        }
        return endTime == null || !now.isAfter(endTime);
    }

    public Long getVoucherId() { return voucherId; }
    public void setVoucherId(Long voucherId) { this.voucherId = voucherId; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getBeginTime() { return beginTime; }
    public void setBeginTime(LocalDateTime beginTime) { this.beginTime = beginTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
