package com.hmdp.application.voucher;

import com.hmdp.domain.voucher.SeckillVoucher;
import com.hmdp.domain.voucher.SeckillVoucherRepository;
import com.hmdp.domain.voucher.Voucher;
import com.hmdp.domain.voucher.VoucherRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import com.hmdp.common.constant.RedisConstants;

@Service
public class VoucherAppService {

    private final VoucherRepository voucherRepository;
    private final SeckillVoucherRepository seckillVoucherRepository;
    private final StringRedisTemplate stringRedisTemplate;

    public VoucherAppService(VoucherRepository voucherRepository,
                             SeckillVoucherRepository seckillVoucherRepository,
                             StringRedisTemplate stringRedisTemplate) {
        this.voucherRepository = voucherRepository;
        this.seckillVoucherRepository = seckillVoucherRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public Long create(Voucher voucher) {
        voucherRepository.save(voucher);
        return voucher.getId();
    }

    /**
     * 创建秒杀券：同时写 tb_voucher 和 tb_seckill_voucher，并预热 Redis 库存。
     * 两个表的一致性由同一个事务保证。
     */
    @Transactional
    public Long createSeckillVoucher(Voucher voucher) {
        voucherRepository.save(voucher);
        SeckillVoucher seckillVoucher = SeckillVoucher.of(voucher);
        seckillVoucherRepository.save(seckillVoucher);
        stringRedisTemplate.opsForValue()
                .set(RedisConstants.SECKILL_STOCK_KEY + voucher.getId(), voucher.getStock().toString());
        return voucher.getId();
    }

    public List<Voucher> findByShopId(Long shopId) {
        return voucherRepository.findByShopId(shopId);
    }
}
