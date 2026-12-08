package com.hmdp;

import com.hmdp.core.port.CachePort;
import com.hmdp.core.shop.Shop;
import com.hmdp.core.shop.ShopRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.TimeUnit;

/** 集成测试：需要 MySQL / Redis 环境 */
@SpringBootTest
public class ShopCacheTest {

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private CachePort cachePort;

    @Test
    public void testCacheAllShops() {
        List<Shop> shops = shopRepository.findAll();
        for (Shop shop : shops) {
            cachePort.setWithLogicalExpire("cache:shop:" + shop.getId(), shop, 30, TimeUnit.MINUTES);
        }
        System.out.println("All shop information has been cached to Redis.");
    }
}
