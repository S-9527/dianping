package com.hmdp.infrastructure.persistence;

import com.hmdp.domain.voucher.Voucher;
import com.hmdp.domain.voucher.VoucherRepository;
import com.hmdp.infrastructure.persistence.assembler.VoucherAssembler;
import com.hmdp.infrastructure.persistence.mapper.VoucherMapper;
import com.hmdp.infrastructure.persistence.po.VoucherPO;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class VoucherRepositoryImpl implements VoucherRepository {

    private final VoucherMapper voucherMapper;
    private final VoucherAssembler assembler;

    public VoucherRepositoryImpl(VoucherMapper voucherMapper, VoucherAssembler assembler) {
        this.voucherMapper = voucherMapper;
        this.assembler = assembler;
    }

    @Override
    public void save(Voucher voucher) {
        VoucherPO po = assembler.toPO(voucher);
        voucherMapper.insert(po);
        voucher.setId(po.getId());
    }

    @Override
    public List<Voucher> findByShopId(Long shopId) {
        return voucherMapper.queryVoucherOfShop(shopId).stream()
                .map(assembler::toDomain)
                .collect(Collectors.toList());
    }
}
