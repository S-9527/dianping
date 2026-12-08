package com.hmdp.core.voucher;

import com.hmdp.core.port.SeckillStockPort;

import java.util.List;

/** 优惠券用例 */
public class VoucherService {

    private final VoucherRepository voucherRepository;
    private final SeckillVoucherRepository seckillVoucherRepository;
    private final SeckillStockPort seckillStockPort;

    public VoucherService(VoucherRepository voucherRepository,
                          SeckillVoucherRepository seckillVoucherRepository,
                          SeckillStockPort seckillStockPort) {
        this.voucherRepository = voucherRepository;
        this.seckillVoucherRepository = seckillVoucherRepository;
        this.seckillStockPort = seckillStockPort;
    }

    public Long create(Voucher voucher) {
        voucherRepository.save(voucher);
        return voucher.getId();
    }

    /** 创建秒杀券：写两张表 + 预热 Redis 库存 */
    public Long createSeckillVoucher(Voucher voucher) {
        voucherRepository.save(voucher);
        seckillVoucherRepository.save(SeckillVoucher.of(voucher));
        seckillStockPort.preloadIfAbsent(voucher.getId(), voucher.getStock());
        return voucher.getId();
    }

    public List<Voucher> findByShopId(Long shopId) {
        return voucherRepository.findByShopId(shopId);
    }
}
