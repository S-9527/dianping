package com.hmdp.interfaces.web;

import com.hmdp.application.shop.ShopAppService;
import com.hmdp.common.result.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/shop-type")
public class ShopTypeController {

    @Resource
    private ShopAppService shopAppService;

    @GetMapping("list")
    public Result queryTypeList() {
        return Result.ok(shopAppService.queryShopTypes());
    }
}
