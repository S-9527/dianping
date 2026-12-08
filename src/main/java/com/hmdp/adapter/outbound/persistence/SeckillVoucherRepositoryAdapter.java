package com.hmdp.adapter.outbound.persistence;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hmdp.adapter.outbound.persistence.mapper.SeckillVoucherMapper;
import com.hmdp.adapter.outbound.persistence.po.SeckillVoucherPO;
import com.hmdp.core.voucher.SeckillVoucher;
import com.hmdp.core.voucher.SeckillVoucherRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class SeckillVoucherRepositoryAdapter implements SeckillVoucherRepository {

    private final SeckillVoucherMapper mapper;
    private final Assemblers assemblers;

    public SeckillVoucherRepositoryAdapter(SeckillVoucherMapper mapper, Assemblers assemblers) {
        this.mapper = mapper;
        this.assemblers = assemblers;
    }

    @Override
    public void save(SeckillVoucher seckillVoucher) {
        mapper.insert(assemblers.toPO(seckillVoucher));
    }

    @Override
    public Optional<SeckillVoucher> findById(Long voucherId) {
        return Optional.ofNullable(assemblers.toSeckillVoucher(mapper.selectById(voucherId)));
    }

    @Override
    public List<SeckillVoucher> findAll() {
        return mapper.selectList(null).stream()
                .map(assemblers::toSeckillVoucher).collect(Collectors.toList());
    }

    @Override
    public boolean decreaseStock(Long voucherId) {
        return mapper.update(null, new UpdateWrapper<SeckillVoucherPO>()
                .setSql("stock = stock - 1").eq("voucher_id", voucherId).gt("stock", 0)) > 0;
    }
}
