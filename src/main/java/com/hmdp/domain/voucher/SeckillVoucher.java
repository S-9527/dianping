package com.hmdp.domain.voucher;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 秒杀券库存。
 *
 * 注意：虽然名字带"秒杀"，但它的生命周期由"创建优惠券"这一动作决定
 * （VoucherAppService 创建秒杀券时同时写入这张表），
 * 因此归属 voucher 领域，而不是 seckill 领域。
 */
@Data
public class SeckillVoucher implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long voucherId;
    private Integer stock;
    private LocalDateTime createTime;
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
    private LocalDateTime updateTime;

    public static SeckillVoucher of(Voucher voucher) {
        SeckillVoucher sv = new SeckillVoucher();
        sv.setVoucherId(voucher.getId());
        sv.setStock(voucher.getStock());
        sv.setBeginTime(voucher.getBeginTime());
        sv.setEndTime(voucher.getEndTime());
        return sv;
    }
}
