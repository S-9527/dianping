package com.hmdp.adapter.outbound.cache;

import com.hmdp.core.port.ShopGeoPort;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Metrics;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 【出站适配器】ShopGeoPort 的 Redis GEO 实现 */
@Component
public class RedisShopGeoAdapter implements ShopGeoPort {

    private static final String GEO_PREFIX = "shop:geo:";

    private final StringRedisTemplate redis;

    public RedisShopGeoAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public List<NearbyShop> searchNearby(Long typeId, double x, double y,
                                          double radiusMeters, int limit) {
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = redis.opsForGeo().search(
                GEO_PREFIX + typeId,
                GeoReference.fromCoordinate(x, y),
                new Distance(radiusMeters / 1000.0, Metrics.KILOMETERS),
                RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs()
                        .includeDistance().limit(limit));
        if (results == null) {
            return Collections.emptyList();
        }
        List<NearbyShop> nearby = new ArrayList<>();
        for (GeoResult<RedisGeoCommands.GeoLocation<String>> r : results.getContent()) {
            nearby.add(new NearbyShop(Long.valueOf(r.getContent().getName()),
                    r.getDistance().getValue() * 1000));
        }
        return nearby;
    }
}
