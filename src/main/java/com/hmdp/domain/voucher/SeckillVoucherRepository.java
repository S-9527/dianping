package com.hmdp.domain.voucher;

import java.util.List;
import java.util.Optional;

public interface SeckillVoucherRepository {

    void save(SeckillVoucher seckillVoucher);

    Optional<SeckillVoucher> findById(Long voucherId);

    List<SeckillVoucher> findAll();

    /** 数据库层面扣减库存，stock > 0 才生效，返回是否成功 */
    boolean decreaseStock(Long voucherId);
}
