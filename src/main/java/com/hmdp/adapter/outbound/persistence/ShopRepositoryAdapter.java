package com.hmdp.adapter.outbound.persistence;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmdp.adapter.outbound.persistence.mapper.ShopMapper;
import com.hmdp.adapter.outbound.persistence.po.ShopPO;
import com.hmdp.core.shop.Shop;
import com.hmdp.core.shop.ShopRepository;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class ShopRepositoryAdapter implements ShopRepository {

    private final ShopMapper shopMapper;
    private final Assemblers assemblers;

    public ShopRepositoryAdapter(ShopMapper shopMapper, Assemblers assemblers) {
        this.shopMapper = shopMapper;
        this.assemblers = assemblers;
    }

    @Override
    public Optional<Shop> findById(Long id) {
        return Optional.ofNullable(assemblers.toShop(shopMapper.selectById(id)));
    }

    @Override
    public List<Shop> findAll() {
        return shopMapper.selectList(null).stream()
                .map(assemblers::toShop).collect(Collectors.toList());
    }

    @Override
    public List<Shop> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        String idStr = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        return shopMapper.selectList(new QueryWrapper<ShopPO>()
                        .in("id", ids).last("order by field(id," + idStr + ")"))
                .stream().map(assemblers::toShop).collect(Collectors.toList());
    }

    @Override
    public List<Shop> findByTypeId(Long typeId, int page, int size) {
        Page<ShopPO> result = shopMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<ShopPO>().eq("type_id", typeId));
        return result.getRecords().stream().map(assemblers::toShop).collect(Collectors.toList());
    }

    @Override
    public List<Shop> findByNameLike(String name, int page, int size) {
        Page<ShopPO> result = shopMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<ShopPO>().like(name != null && !name.trim().isEmpty(), "name", name));
        return result.getRecords().stream().map(assemblers::toShop).collect(Collectors.toList());
    }

    @Override
    public void save(Shop shop) {
        ShopPO po = assemblers.toPO(shop);
        shopMapper.insert(po);
        shop.setId(po.getId());
    }

    @Override
    public void update(Shop shop) {
        shopMapper.updateById(assemblers.toPO(shop));
    }
}
