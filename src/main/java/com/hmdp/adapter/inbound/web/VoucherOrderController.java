package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.dto.ApiResult;
import com.hmdp.core.seckill.SeckillService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/voucher-order")
public class VoucherOrderController {

    private final SeckillService seckillService;

    public VoucherOrderController(SeckillService seckillService) {
        this.seckillService = seckillService;
    }

    @PostMapping("seckill/{id}")
    public ApiResult seckillVoucher(@PathVariable("id") Long voucherId) {
        return ApiResult.ok(seckillService.seckill(voucherId, UserContext.requireUserId()));
    }
}
