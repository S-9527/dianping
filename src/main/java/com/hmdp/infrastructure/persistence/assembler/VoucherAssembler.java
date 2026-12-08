package com.hmdp.infrastructure.persistence.assembler;

import com.hmdp.domain.voucher.SeckillVoucher;
import com.hmdp.domain.voucher.Voucher;
import com.hmdp.infrastructure.persistence.mapper.VoucherWithSeckillView;
import com.hmdp.infrastructure.persistence.po.SeckillVoucherPO;
import com.hmdp.infrastructure.persistence.po.VoucherPO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class VoucherAssembler {

    public Voucher toDomain(VoucherPO po) {
        if (po == null) {
            return null;
        }
        Voucher voucher = new Voucher();
        BeanUtils.copyProperties(po, voucher);
        return voucher;
    }

    public VoucherPO toPO(Voucher voucher) {
        if (voucher == null) {
            return null;
        }
        VoucherPO po = new VoucherPO();
        BeanUtils.copyProperties(voucher, po);
        return po;
    }

    /** 联表视图 -> 领域对象（带上秒杀字段） */
    public Voucher toDomain(VoucherWithSeckillView view) {
        if (view == null) {
            return null;
        }
        Voucher voucher = new Voucher();
        BeanUtils.copyProperties(view, voucher);
        return voucher;
    }

    public SeckillVoucherPO toPO(SeckillVoucher seckillVoucher) {
        if (seckillVoucher == null) {
            return null;
        }
        SeckillVoucherPO po = new SeckillVoucherPO();
        BeanUtils.copyProperties(seckillVoucher, po);
        return po;
    }

    public SeckillVoucher toDomain(SeckillVoucherPO po) {
        if (po == null) {
            return null;
        }
        SeckillVoucher sv = new SeckillVoucher();
        BeanUtils.copyProperties(po, sv);
        return sv;
    }
}
