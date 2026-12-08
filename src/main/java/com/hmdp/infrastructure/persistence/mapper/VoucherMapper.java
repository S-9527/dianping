package com.hmdp.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hmdp.infrastructure.persistence.po.VoucherPO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface VoucherMapper extends BaseMapper<VoucherPO> {

    /**
     * 联表查询店铺的优惠券（含秒杀库存）。
     * 返回 VoucherPO 的扩展视图，由 Assembler 装配成领域对象。
     */
    List<VoucherWithSeckillView> queryVoucherOfShop(@Param("shopId") Long shopId);
}
