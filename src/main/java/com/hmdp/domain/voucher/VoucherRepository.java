package com.hmdp.domain.voucher;

import java.util.List;

public interface VoucherRepository {

    void save(Voucher voucher);

    List<Voucher> findByShopId(Long shopId);
}
