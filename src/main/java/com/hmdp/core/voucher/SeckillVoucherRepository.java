package com.hmdp.core.voucher;

import java.util.List;
import java.util.Optional;

public interface SeckillVoucherRepository {

    void save(SeckillVoucher seckillVoucher);

    Optional<SeckillVoucher> findById(Long voucherId);

    List<SeckillVoucher> findAll();

    boolean decreaseStock(Long voucherId);
}
