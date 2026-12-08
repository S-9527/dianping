package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.dto.ApiResult;
import com.hmdp.core.shop.Shop;
import com.hmdp.core.shop.ShopService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/shop")
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/{id}")
    public ApiResult queryShopById(@PathVariable("id") Long id) {
        return ApiResult.ok(shopService.findById(id));
    }

    @PostMapping
    public ApiResult saveShop(@RequestBody Shop shop) {
        return ApiResult.ok(shopService.create(shop));
    }

    @PutMapping
    public ApiResult updateShop(@RequestBody Shop shop) {
        shopService.update(shop);
        return ApiResult.ok();
    }

    @GetMapping("/of/type")
    public ApiResult queryShopByType(
            @RequestParam("typeId") Long typeId,
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam(value = "x", required = false) Double x,
            @RequestParam(value = "y", required = false) Double y) {
        return ApiResult.ok(shopService.findByType(typeId, current, x, y));
    }

    @GetMapping("/of/name")
    public ApiResult queryShopByName(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "current", defaultValue = "1") Integer current) {
        return ApiResult.ok(shopService.findByName(name, current));
    }
}
