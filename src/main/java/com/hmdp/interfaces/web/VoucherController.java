package com.hmdp.interfaces.web;

import com.hmdp.application.voucher.VoucherAppService;
import com.hmdp.common.result.Result;
import com.hmdp.domain.voucher.Voucher;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/voucher")
public class VoucherController {

    @Resource
    private VoucherAppService voucherAppService;

    @PostMapping
    public Result addVoucher(@RequestBody Voucher voucher) {
        return Result.ok(voucherAppService.create(voucher));
    }

    @PostMapping("seckill")
    public Result addSeckillVoucher(@RequestBody Voucher voucher) {
        return Result.ok(voucherAppService.createSeckillVoucher(voucher));
    }

    @GetMapping("/list/{shopId}")
    public Result queryVoucherOfShop(@PathVariable("shopId") Long shopId) {
        return Result.ok(voucherAppService.findByShopId(shopId));
    }
}
