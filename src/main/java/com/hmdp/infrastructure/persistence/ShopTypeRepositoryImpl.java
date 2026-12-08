package com.hmdp.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hmdp.domain.shop.ShopType;
import com.hmdp.domain.shop.ShopTypeRepository;
import com.hmdp.infrastructure.persistence.assembler.ShopAssembler;
import com.hmdp.infrastructure.persistence.mapper.ShopTypeMapper;
import com.hmdp.infrastructure.persistence.po.ShopTypePO;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class ShopTypeRepositoryImpl implements ShopTypeRepository {

    private final ShopTypeMapper shopTypeMapper;
    private final ShopAssembler assembler;

    public ShopTypeRepositoryImpl(ShopTypeMapper shopTypeMapper, ShopAssembler assembler) {
        this.shopTypeMapper = shopTypeMapper;
        this.assembler = assembler;
    }

    @Override
    public List<ShopType> findAllOrderBySort() {
        List<ShopTypePO> pos = shopTypeMapper.selectList(new QueryWrapper<ShopTypePO>().orderByAsc("sort"));
        return pos.stream().map(assembler::toDomain).collect(Collectors.toList());
    }
}
