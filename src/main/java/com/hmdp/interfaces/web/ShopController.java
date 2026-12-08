package com.hmdp.interfaces.web;

import com.hmdp.application.shop.ShopAppService;
import com.hmdp.common.result.Result;
import com.hmdp.domain.shop.Shop;
import com.hmdp.domain.shop.ShopType;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/shop")
public class ShopController {

    @Resource
    private ShopAppService shopAppService;

    @GetMapping("/{id}")
    public Result queryShopById(@PathVariable("id") Long id) {
        return Result.ok(shopAppService.findById(id));
    }

    @PostMapping
    public Result saveShop(@RequestBody Shop shop) {
        return Result.ok(shopAppService.create(shop));
    }

    @PutMapping
    public Result updateShop(@RequestBody Shop shop) {
        shopAppService.update(shop);
        return Result.ok();
    }

    @GetMapping("/of/type")
    public Result queryShopByType(
            @RequestParam("typeId") Integer typeId,
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam(value = "x", required = false) Double x,
            @RequestParam(value = "y", required = false) Double y) {
        return Result.ok(shopAppService.findByType(typeId, current, x, y));
    }

    @GetMapping("/of/name")
    public Result queryShopByName(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "current", defaultValue = "1") Integer current) {
        return Result.ok(shopAppService.findByName(name, current));
    }
}
