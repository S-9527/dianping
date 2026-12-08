package com.hmdp.domain.voucher;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 优惠券聚合根。
 */
@Data
public class Voucher implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long shopId;
    private String title;
    private String subTitle;
    private String rules;
    private Long payValue;
    private Long actualValue;
    private Integer type;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 秒杀信息，来自 tb_seckill_voucher 的联表查询结果 */
    private Integer stock;
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
}
