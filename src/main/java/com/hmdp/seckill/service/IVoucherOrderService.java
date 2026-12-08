package com.hmdp.seckill.service;

import com.hmdp.common.result.Result;
import com.hmdp.seckill.entity.VoucherOrder;
import com.baomidou.mybatisplus.extension.service.IService;


public interface IVoucherOrderService extends IService<VoucherOrder> {

    Result seckillVoucher(Long voucherId);
}
