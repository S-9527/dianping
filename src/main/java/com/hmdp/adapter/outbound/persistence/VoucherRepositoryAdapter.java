package com.hmdp.adapter.outbound.persistence;

import com.hmdp.adapter.outbound.persistence.mapper.VoucherMapper;
import com.hmdp.core.voucher.Voucher;
import com.hmdp.core.voucher.VoucherRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class VoucherRepositoryAdapter implements VoucherRepository {

    private final VoucherMapper voucherMapper;
    private final Assemblers assemblers;

    public VoucherRepositoryAdapter(VoucherMapper voucherMapper, Assemblers assemblers) {
        this.voucherMapper = voucherMapper;
        this.assemblers = assemblers;
    }

    @Override
    public void save(Voucher voucher) {
        com.hmdp.adapter.outbound.persistence.po.VoucherPO po = assemblers.toPO(voucher);
        voucherMapper.insert(po);
        voucher.setId(po.getId());
    }

    @Override
    public List<Voucher> findByShopId(Long shopId) {
        return voucherMapper.queryVoucherOfShop(shopId).stream()
                .map(assemblers::toVoucher).collect(Collectors.toList());
    }
}
