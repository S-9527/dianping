package com.hmdp.adapter.outbound.persistence;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hmdp.adapter.outbound.persistence.mapper.ShopTypeMapper;
import com.hmdp.adapter.outbound.persistence.po.ShopTypePO;
import com.hmdp.core.shop.ShopType;
import com.hmdp.core.shop.ShopTypeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class ShopTypeRepositoryAdapter implements ShopTypeRepository {

    private final ShopTypeMapper shopTypeMapper;
    private final Assemblers assemblers;

    public ShopTypeRepositoryAdapter(ShopTypeMapper shopTypeMapper, Assemblers assemblers) {
        this.shopTypeMapper = shopTypeMapper;
        this.assemblers = assemblers;
    }

    @Override
    public List<ShopType> findAllOrderBySort() {
        return shopTypeMapper.selectList(new QueryWrapper<ShopTypePO>().orderByAsc("sort"))
                .stream().map(assemblers::toShopType).collect(Collectors.toList());
    }
}
