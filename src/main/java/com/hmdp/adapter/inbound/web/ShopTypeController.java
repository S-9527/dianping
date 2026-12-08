package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.dto.ApiResult;
import com.hmdp.core.shop.ShopService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/shop-type")
public class ShopTypeController {

    private final ShopService shopService;

    public ShopTypeController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("list")
    public ApiResult queryTypeList() {
        return ApiResult.ok(shopService.queryShopTypes());
    }
}
