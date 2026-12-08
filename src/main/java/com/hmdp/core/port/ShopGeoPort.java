package com.hmdp.core.port;

import java.util.List;

/**
 * 【出站端口】按坐标查询附近商铺。
 */
public interface ShopGeoPort {

    /** 返回 shopId 与距离（米），按距离升序 */
    List<NearbyShop> searchNearby(Long typeId, double x, double y, double radiusMeters, int limit);

    class NearbyShop {
        private final Long shopId;
        private final double distance;

        public NearbyShop(Long shopId, double distance) {
            this.shopId = shopId;
            this.distance = distance;
        }

        public Long getShopId() { return shopId; }
        public double getDistance() { return distance; }
    }
}
