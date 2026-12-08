package com.hmdp.voucher.api.service;

import com.hmdp.common.result.Result;
import com.hmdp.voucher.api.entity.Voucher;
import com.baomidou.mybatisplus.extension.service.IService;


public interface IVoucherService extends IService<Voucher> {

    Result queryVoucherOfShop(Long shopId);

    void addSeckillVoucher(Voucher voucher);
}
