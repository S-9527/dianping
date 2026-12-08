package com.hmdp.domain.seckill;

import java.util.Optional;

public interface OrderRepository {

    Optional<VoucherOrder> findById(Long id);

    void save(VoucherOrder order);
}
