package com.hmdp.domain.shop;

import java.util.List;

public interface ShopTypeRepository {

    List<ShopType> findAllOrderBySort();
}
