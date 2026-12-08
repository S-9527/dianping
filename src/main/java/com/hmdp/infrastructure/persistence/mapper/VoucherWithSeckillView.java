package com.hmdp.infrastructure.persistence.mapper;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 优惠券 + 秒杀库存的联表查询视图。
 * 只用于承载 SQL 结果，不是领域对象。
 */
@Data
public class VoucherWithSeckillView {
    private Long id;
    private Long shopId;
    private String title;
    private String subTitle;
    private String rules;
    private Long payValue;
    private Long actualValue;
    private Integer type;
    private Integer stock;
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
}
