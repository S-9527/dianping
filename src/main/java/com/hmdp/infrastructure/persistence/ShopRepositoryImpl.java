package com.hmdp.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmdp.domain.shop.Shop;
import com.hmdp.domain.shop.ShopRepository;
import com.hmdp.infrastructure.persistence.assembler.ShopAssembler;
import com.hmdp.infrastructure.persistence.mapper.ShopMapper;
import com.hmdp.infrastructure.persistence.po.ShopPO;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class ShopRepositoryImpl implements ShopRepository {

    private final ShopMapper shopMapper;
    private final ShopAssembler assembler;

    public ShopRepositoryImpl(ShopMapper shopMapper, ShopAssembler assembler) {
        this.shopMapper = shopMapper;
        this.assembler = assembler;
    }

    @Override
    public Optional<Shop> findById(Long id) {
        return Optional.ofNullable(assembler.toDomain(shopMapper.selectById(id)));
    }

    @Override
    public void save(Shop shop) {
        ShopPO po = assembler.toPO(shop);
        shopMapper.insert(po);
        shop.setId(po.getId());
    }

    @Override
    public void update(Shop shop) {
        shopMapper.updateById(assembler.toPO(shop));
    }

    @Override
    public List<Shop> findAll() {
        return shopMapper.selectList(null).stream()
                .map(assembler::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Shop> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        // 保持传入 id 的顺序：order by field(id, ...)
        String idStr = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        List<ShopPO> pos = shopMapper.selectList(
                new QueryWrapper<ShopPO>().in("id", ids).last("order by field(id," + idStr + ")"));
        return pos.stream().map(assembler::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Shop> findByTypeId(Long typeId, int page, int size) {
        Page<ShopPO> result = shopMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<ShopPO>().eq("type_id", typeId));
        return result.getRecords().stream().map(assembler::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Shop> findByNameLike(String name, int page, int size) {
        Page<ShopPO> result = shopMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<ShopPO>().like(name != null && !name.trim().isEmpty(), "name", name));
        return result.getRecords().stream().map(assembler::toDomain).collect(Collectors.toList());
    }
}
