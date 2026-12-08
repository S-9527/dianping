package com.hmdp.infrastructure.persistence.assembler;

import com.hmdp.domain.shop.Shop;
import com.hmdp.domain.shop.ShopType;
import com.hmdp.infrastructure.persistence.po.ShopPO;
import com.hmdp.infrastructure.persistence.po.ShopTypePO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class ShopAssembler {

    public Shop toDomain(ShopPO po) {
        if (po == null) {
            return null;
        }
        Shop shop = new Shop();
        BeanUtils.copyProperties(po, shop);
        return shop;
    }

    public ShopPO toPO(Shop shop) {
        if (shop == null) {
            return null;
        }
        ShopPO po = new ShopPO();
        BeanUtils.copyProperties(shop, po);
        return po;
    }

    public ShopType toDomain(ShopTypePO po) {
        if (po == null) {
            return null;
        }
        ShopType type = new ShopType();
        BeanUtils.copyProperties(po, type);
        return type;
    }
}
