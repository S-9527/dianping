package com.hmdp.application.shop;

import com.hmdp.common.constant.RedisConstants;
import com.hmdp.common.constant.SystemConstants;
import com.hmdp.common.exception.BizException;
import com.hmdp.domain.shop.Shop;
import com.hmdp.domain.shop.ShopRepository;
import com.hmdp.domain.shop.ShopType;
import com.hmdp.domain.shop.ShopTypeRepository;
import com.hmdp.infrastructure.cache.CacheClient;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 商铺应用服务。
 *
 * 注意这里对 CacheClient 的依赖：它直接依赖了 infrastructure 的缓存组件。
 * 这在 DDD 里是有争议的——严格来说应该再抽一个 ShopCachePort。
 * 之所以没有，是因为"缓存"本身是横切技术关注点，
 * 把它抽象成端口往往得不偿失（对比：六边形分支里会展示严格版本）。
 */
@Service
public class ShopAppService {

    private final ShopRepository shopRepository;
    private final ShopTypeRepository shopTypeRepository;
    private final CacheClient cacheClient;
    private final StringRedisTemplate stringRedisTemplate;

    public ShopAppService(ShopRepository shopRepository,
                          ShopTypeRepository shopTypeRepository,
                          CacheClient cacheClient,
                          StringRedisTemplate stringRedisTemplate) {
        this.shopRepository = shopRepository;
        this.shopTypeRepository = shopTypeRepository;
        this.cacheClient = cacheClient;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public Shop findById(Long id) {
        Shop shop = cacheClient.queryWithLogicalExpire(
                RedisConstants.CACHE_SHOP_KEY, id, Shop.class,
                shopId -> shopRepository.findById(shopId).orElse(null),
                RedisConstants.CACHE_SHOP_TTL, TimeUnit.MINUTES);
        if (shop == null) {
            throw new BizException("店铺不存在！");
        }
        return shop;
    }

    public Long create(Shop shop) {
        shopRepository.save(shop);
        return shop.getId();
    }

    @Transactional
    public void update(Shop shop) {
        if (shop.getId() == null) {
            throw new BizException("店铺id不能为空");
        }
        shopRepository.update(shop);
        stringRedisTemplate.delete(RedisConstants.CACHE_SHOP_KEY + shop.getId());
    }

    /** 按类型分页；带坐标时走 Redis GEO */
    public List<Shop> findByType(Integer typeId, Integer current, Double x, Double y) {
        if (x == null || y == null) {
            return shopRepository.findByTypeId(typeId.longValue(), current, SystemConstants.DEFAULT_PAGE_SIZE);
        }
        int from = (current - 1) * SystemConstants.DEFAULT_PAGE_SIZE;
        int end = current * SystemConstants.DEFAULT_PAGE_SIZE;
        String key = RedisConstants.SHOP_GEO_KEY + typeId;
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = stringRedisTemplate.opsForGeo()
                .search(key, GeoReference.fromCoordinate(x, y), new Distance(5000),
                        RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs().includeDistance().limit(end));
        if (results == null) {
            return Collections.emptyList();
        }
        List<GeoResult<RedisGeoCommands.GeoLocation<String>>> list = results.getContent();
        if (list.size() <= from) {
            return Collections.emptyList();
        }
        List<Long> ids = new ArrayList<>(list.size());
        Map<String, Distance> distanceMap = new HashMap<>(list.size());
        list.stream().skip(from).forEach(result -> {
            String shopIdStr = result.getContent().getName();
            ids.add(Long.valueOf(shopIdStr));
            distanceMap.put(shopIdStr, result.getDistance());
        });
        List<Shop> shops = shopRepository.findByIds(ids);
        shops.forEach(shop -> shop.setDistance(distanceMap.get(shop.getId().toString()).getValue()));
        return shops;
    }

    public List<Shop> findByName(String name, Integer current) {
        return shopRepository.findByNameLike(name, current, SystemConstants.MAX_PAGE_SIZE);
    }

    public List<Shop> findAll() {
        return shopRepository.findAll();
    }

    public List<ShopType> queryShopTypes() {
        List<String> cached = stringRedisTemplate.opsForList()
                .range(RedisConstants.SHOP_TYPE_KEY, 0, -1);
        if (cached != null && !cached.isEmpty()) {
            return cached.stream()
                    .map(json -> cn.hutool.json.JSONUtil.toBean(json, ShopType.class))
                    .collect(Collectors.toList());
        }
        List<ShopType> types = shopTypeRepository.findAllOrderBySort();
        if (types == null || types.isEmpty()) {
            throw new BizException("没有分类数据");
        }
        types.forEach(type -> stringRedisTemplate.opsForList()
                .rightPush(RedisConstants.SHOP_TYPE_KEY, cn.hutool.json.JSONUtil.toJsonStr(type)));
        return types;
    }
}
