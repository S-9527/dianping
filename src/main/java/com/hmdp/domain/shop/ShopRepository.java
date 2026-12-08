package com.hmdp.domain.shop;

import java.util.List;
import java.util.Optional;

public interface ShopRepository {

    Optional<Shop> findById(Long id);

    void save(Shop shop);

    void update(Shop shop);

    List<Shop> findAll();

    List<Shop> findByIds(List<Long> ids);

    List<Shop> findByTypeId(Long typeId, int page, int size);

    List<Shop> findByNameLike(String name, int page, int size);
}
