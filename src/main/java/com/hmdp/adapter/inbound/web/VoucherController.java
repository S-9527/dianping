package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.dto.ApiResult;
import com.hmdp.core.voucher.Voucher;
import com.hmdp.core.voucher.VoucherService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/voucher")
public class VoucherController {

    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @PostMapping
    public ApiResult addVoucher(@RequestBody Voucher voucher) {
        return ApiResult.ok(voucherService.create(voucher));
    }

    @PostMapping("seckill")
    public ApiResult addSeckillVoucher(@RequestBody Voucher voucher) {
        return ApiResult.ok(voucherService.createSeckillVoucher(voucher));
    }

    @GetMapping("/list/{shopId}")
    public ApiResult queryVoucherOfShop(@PathVariable("shopId") Long shopId) {
        return ApiResult.ok(voucherService.findByShopId(shopId));
    }
}
