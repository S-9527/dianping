package com.hmdp.core.shop;

import java.util.List;

public interface ShopTypeRepository {

    List<ShopType> findAllOrderBySort();
}
