package com.hmdp.core.shop;

import java.util.List;
import java.util.Optional;

public interface ShopRepository {

    Optional<Shop> findById(Long id);

    List<Shop> findAll();

    List<Shop> findByIds(List<Long> ids);

    List<Shop> findByTypeId(Long typeId, int page, int size);

    List<Shop> findByNameLike(String name, int page, int size);

    void save(Shop shop);

    void update(Shop shop);
}
