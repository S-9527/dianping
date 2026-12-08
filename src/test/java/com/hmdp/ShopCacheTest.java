package com.hmdp;

import com.hmdp.common.constant.RedisConstants;
import com.hmdp.domain.shop.Shop;
import com.hmdp.domain.shop.ShopRepository;
import com.hmdp.infrastructure.cache.CacheClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.TimeUnit;

@SpringBootTest
public class ShopCacheTest {

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private CacheClient cacheClient;

    @Test
    public void testCacheAllShops() {
        List<Shop> shops = shopRepository.findAll();
        for (Shop shop : shops) {
            String key = RedisConstants.CACHE_SHOP_KEY + shop.getId();
            cacheClient.setWithLogicalExpire(key, shop, RedisConstants.CACHE_SHOP_TTL, TimeUnit.HOURS);
        }
        System.out.println("All shop information has been cached to Redis.");
    }
}
