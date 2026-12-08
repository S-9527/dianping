package com.hmdp.adapter.outbound.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hmdp.adapter.outbound.persistence.po.VoucherPO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VoucherMapper extends BaseMapper<VoucherPO> {

    List<VoucherWithSeckillView> queryVoucherOfShop(@Param("shopId") Long shopId);

    @lombok.Data
    class VoucherWithSeckillView {
        private Long id;
        private Long shopId;
        private String title;
        private String subTitle;
        private String rules;
        private Long payValue;
        private Long actualValue;
        private Integer type;
        private Integer stock;
        private LocalDateTime beginTime;
        private LocalDateTime endTime;
    }
}
