package com.hmdp;

import com.hmdp.core.port.CachePort;
import com.hmdp.core.port.IdGeneratorPort;
import com.hmdp.core.shop.Shop;
import com.hmdp.core.shop.ShopRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** 集成测试：需要 MySQL / Redis 环境 */
@SpringBootTest
class HmDianPingApplicationTests {

    @Resource
    private ShopRepository shopRepository;

    @Resource
    private IdGeneratorPort idGeneratorPort;

    @Resource
    private CachePort cachePort;

    @Test
    void testIdWorker() {
        for (int i = 0; i < 10; i++) {
            System.out.println("id = " + idGeneratorPort.nextId("order"));
        }
    }

    @Test
    void testCacheAllShops() {
        List<Shop> shops = shopRepository.findAll();
        for (Shop shop : shops) {
            cachePort.setWithLogicalExpire("cache:shop:" + shop.getId(), shop, 30, TimeUnit.MINUTES);
        }
        System.out.println("已缓存 " + shops.size() + " 个店铺");
    }
}
