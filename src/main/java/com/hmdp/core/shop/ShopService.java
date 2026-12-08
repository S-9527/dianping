package com.hmdp.core.shop;

import com.hmdp.core.port.CachePort;
import com.hmdp.core.port.ShopGeoPort;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 商铺用例。
 *
 * 依赖 CachePort 和 ShopGeoPort 两个端口 —— 核心不知道 Redis 存在。
 * 对比 DDD 分支：那里直接依赖了 CacheClient（infrastructure 的具体类），
 * 这里是更严格的六边形做法。
 */
public class ShopService {

    public static final int DEFAULT_PAGE_SIZE = 5;
    public static final int MAX_PAGE_SIZE = 10;
    private static final String CACHE_SHOP_KEY = "cache:shop:";
    private static final long CACHE_SHOP_TTL = 30L;

    private final ShopRepository shopRepository;
    private final ShopTypeRepository shopTypeRepository;
    private final CachePort cachePort;
    private final ShopGeoPort shopGeoPort;

    public ShopService(ShopRepository shopRepository,
                       ShopTypeRepository shopTypeRepository,
                       CachePort cachePort,
                       ShopGeoPort shopGeoPort) {
        this.shopRepository = shopRepository;
        this.shopTypeRepository = shopTypeRepository;
        this.cachePort = cachePort;
        this.shopGeoPort = shopGeoPort;
    }

    public Shop findById(Long id) {
        Shop shop = cachePort.queryWithLogicalExpire(
                CACHE_SHOP_KEY, id, Shop.class,
                shopId -> shopRepository.findById(shopId).orElse(null),
                CACHE_SHOP_TTL, TimeUnit.MINUTES);
        if (shop == null) {
            throw new IllegalArgumentException("店铺不存在！");
        }
        return shop;
    }

    public Long create(Shop shop) {
        shopRepository.save(shop);
        return shop.getId();
    }

    public void update(Shop shop) {
        if (shop.getId() == null) {
            throw new IllegalArgumentException("店铺id不能为空");
        }
        shopRepository.update(shop);
        cachePort.delete(CACHE_SHOP_KEY + shop.getId());
    }

    /** 按类型分页；带坐标时走 GEO 端口 */
    public List<Shop> findByType(Long typeId, int current, Double x, Double y) {
        if (x == null || y == null) {
            return shopRepository.findByTypeId(typeId, current, DEFAULT_PAGE_SIZE);
        }
        int from = (current - 1) * DEFAULT_PAGE_SIZE;
        int limit = current * DEFAULT_PAGE_SIZE;
        List<ShopGeoPort.NearbyShop> nearby =
                shopGeoPort.searchNearby(typeId, x, y, 5000, limit);
        if (nearby.size() <= from) {
            return Collections.emptyList();
        }
        List<Long> ids = new ArrayList<>();
        List<Double> distances = new ArrayList<>();
        for (int i = from; i < nearby.size(); i++) {
            ids.add(nearby.get(i).getShopId());
            distances.add(nearby.get(i).getDistance());
        }
        List<Shop> shops = shopRepository.findByIds(ids);
        for (int i = 0; i < shops.size(); i++) {
            for (int j = 0; j < ids.size(); j++) {
                if (ids.get(j).equals(shops.get(i).getId())) {
                    shops.get(i).setDistance(distances.get(j));
                    break;
                }
            }
        }
        return shops;
    }

    public List<Shop> findByName(String name, int current) {
        return shopRepository.findByNameLike(name, current, MAX_PAGE_SIZE);
    }

    public List<Shop> findAll() {
        return shopRepository.findAll();
    }

    public List<ShopType> queryShopTypes() {
        List<ShopType> types = shopTypeRepository.findAllOrderBySort();
        if (types == null || types.isEmpty()) {
            throw new IllegalStateException("没有分类数据");
        }
        return types;
    }
}
