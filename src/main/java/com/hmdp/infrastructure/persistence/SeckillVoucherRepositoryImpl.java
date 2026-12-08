package com.hmdp.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hmdp.domain.voucher.SeckillVoucher;
import com.hmdp.domain.voucher.SeckillVoucherRepository;
import com.hmdp.infrastructure.persistence.assembler.VoucherAssembler;
import com.hmdp.infrastructure.persistence.mapper.SeckillVoucherMapper;
import com.hmdp.infrastructure.persistence.po.SeckillVoucherPO;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class SeckillVoucherRepositoryImpl implements SeckillVoucherRepository {

    private final SeckillVoucherMapper seckillVoucherMapper;
    private final VoucherAssembler assembler;

    public SeckillVoucherRepositoryImpl(SeckillVoucherMapper seckillVoucherMapper, VoucherAssembler assembler) {
        this.seckillVoucherMapper = seckillVoucherMapper;
        this.assembler = assembler;
    }

    @Override
    public void save(SeckillVoucher seckillVoucher) {
        seckillVoucherMapper.insert(assembler.toPO(seckillVoucher));
    }

    @Override
    public Optional<SeckillVoucher> findById(Long voucherId) {
        return Optional.ofNullable(assembler.toDomain(seckillVoucherMapper.selectById(voucherId)));
    }

    @Override
    public List<SeckillVoucher> findAll() {
        return seckillVoucherMapper.selectList(null).stream()
                .map(assembler::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean decreaseStock(Long voucherId) {
        return seckillVoucherMapper.update(null,
                new UpdateWrapper<SeckillVoucherPO>()
                        .setSql("stock = stock - 1")
                        .eq("voucher_id", voucherId)
                        .gt("stock", 0)) > 0;
    }
}
