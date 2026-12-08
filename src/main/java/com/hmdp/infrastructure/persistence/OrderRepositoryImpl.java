package com.hmdp.infrastructure.persistence;

import com.hmdp.domain.seckill.OrderRepository;
import com.hmdp.domain.seckill.VoucherOrder;
import com.hmdp.infrastructure.persistence.assembler.OrderAssembler;
import com.hmdp.infrastructure.persistence.mapper.VoucherOrderMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class OrderRepositoryImpl implements OrderRepository {

    private final VoucherOrderMapper voucherOrderMapper;
    private final OrderAssembler assembler;

    public OrderRepositoryImpl(VoucherOrderMapper voucherOrderMapper, OrderAssembler assembler) {
        this.voucherOrderMapper = voucherOrderMapper;
        this.assembler = assembler;
    }

    @Override
    public Optional<VoucherOrder> findById(Long id) {
        return Optional.ofNullable(assembler.toDomain(voucherOrderMapper.selectById(id)));
    }

    @Override
    public void save(VoucherOrder order) {
        voucherOrderMapper.insert(assembler.toPO(order));
    }
}
