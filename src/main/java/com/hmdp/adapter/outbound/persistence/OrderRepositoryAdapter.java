package com.hmdp.adapter.outbound.persistence;

import com.hmdp.adapter.outbound.persistence.mapper.VoucherOrderMapper;
import com.hmdp.core.seckill.OrderRepository;
import com.hmdp.core.seckill.VoucherOrder;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class OrderRepositoryAdapter implements OrderRepository {

    private final VoucherOrderMapper mapper;
    private final Assemblers assemblers;

    public OrderRepositoryAdapter(VoucherOrderMapper mapper, Assemblers assemblers) {
        this.mapper = mapper;
        this.assemblers = assemblers;
    }

    @Override
    public Optional<VoucherOrder> findById(Long id) {
        return Optional.ofNullable(assemblers.toOrder(mapper.selectById(id)));
    }

    @Override
    public void save(VoucherOrder order) {
        mapper.insert(assemblers.toPO(order));
    }
}
