package com.hmdp.infrastructure.persistence.assembler;

import com.hmdp.domain.seckill.VoucherOrder;
import com.hmdp.infrastructure.persistence.po.VoucherOrderPO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class OrderAssembler {

    public VoucherOrder toDomain(VoucherOrderPO po) {
        if (po == null) {
            return null;
        }
        VoucherOrder order = new VoucherOrder();
        BeanUtils.copyProperties(po, order);
        return order;
    }

    public VoucherOrderPO toPO(VoucherOrder order) {
        if (order == null) {
            return null;
        }
        VoucherOrderPO po = new VoucherOrderPO();
        BeanUtils.copyProperties(order, po);
        return po;
    }
}
