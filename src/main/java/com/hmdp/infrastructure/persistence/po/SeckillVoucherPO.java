package com.hmdp.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * tb_seckill_voucher 表的持久化对象（PO）。
 *
 * DDD 要点：PO 是"数据库长什么样"，领域对象是"业务长什么样"。
 * 两者分开，才能让领域模型不受表结构变更影响（反之亦然）。
 */
@Data
@TableName("tb_seckill_voucher")
public class SeckillVoucherPO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "voucher_id", type = IdType.INPUT)
    private Long voucherId;
    private Integer stock;
    private LocalDateTime createTime;
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
    private LocalDateTime updateTime;
}
