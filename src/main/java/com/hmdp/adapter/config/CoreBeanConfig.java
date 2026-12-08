package com.hmdp.adapter.config;

import com.hmdp.core.blog.BlogRepository;
import com.hmdp.core.blog.BlogService;
import com.hmdp.core.follow.FollowRepository;
import com.hmdp.core.follow.FollowService;
import com.hmdp.core.port.*;
import com.hmdp.core.seckill.OrderRepository;
import com.hmdp.core.seckill.SeckillService;
import com.hmdp.core.shop.ShopRepository;
import com.hmdp.core.shop.ShopService;
import com.hmdp.core.shop.ShopTypeRepository;
import com.hmdp.core.user.UserInfoRepository;
import com.hmdp.core.user.UserRepository;
import com.hmdp.core.user.UserService;
import com.hmdp.core.voucher.SeckillVoucherRepository;
import com.hmdp.core.voucher.VoucherRepository;
import com.hmdp.core.voucher.VoucherService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

/**
 * 把「核心」装配进 Spring 容器。
 *
 * 为什么需要这个类？
 * 因为 com.hmdp.core.* 下的类**没有** @Service / @Component 注解 ——
 * 那是刻意为之：核心不应该知道 Spring 的存在。
 *
 * 于是由这个 adapter 层的配置类负责「把核心对象 new 出来，交给 Spring 管理」。
 * 这就是六边形架构里「装配」这一步的显式化：
 *
 *     core（纯 POJO） + adapter/config（装配） + adapter/inbound|outbound（实现）
 *
 * 好处：如果哪天不用 Spring 了，只删掉 adapter 层，核心照样能跑。
 */
@Configuration
public class CoreBeanConfig {

    // ==================== 核心用例 ====================

    @Bean
    public UserService userService(UserRepository userRepository,
                                   UserInfoRepository userInfoRepository,
                                   TokenStorePort tokenStore,
                                   VerificationCodePort verificationCode,
                                   CheckInPort checkIn,
                                   IdGeneratorPort idGenerator) {
        return new UserService(userRepository, userInfoRepository,
                tokenStore, verificationCode, checkIn, idGenerator);
    }

    @Bean
    public ShopService shopService(ShopRepository shopRepository,
                                   ShopTypeRepository shopTypeRepository,
                                   CachePort cachePort,
                                   ShopGeoPort shopGeoPort) {
        return new ShopService(shopRepository, shopTypeRepository, cachePort, shopGeoPort);
    }

    @Bean
    public BlogService blogService(BlogRepository blogRepository,
                                   UserRepository userRepository,
                                   FollowRepository followRepository,
                                   LikePort likePort,
                                   FeedPort feedPort) {
        return new BlogService(blogRepository, userRepository, followRepository, likePort, feedPort);
    }

    @Bean
    public FollowService followService(FollowRepository followRepository,
                                       UserRepository userRepository,
                                       FollowGraphPort followGraphPort) {
        return new FollowService(followRepository, userRepository, followGraphPort);
    }

    @Bean
    public VoucherService voucherService(VoucherRepository voucherRepository,
                                         SeckillVoucherRepository seckillVoucherRepository,
                                         SeckillStockPort seckillStockPort) {
        return new VoucherService(voucherRepository, seckillVoucherRepository, seckillStockPort);
    }

    @Bean
    public SeckillService seckillService(SeckillStockPort seckillStockPort,
                                         OrderEventPublisher orderEventPublisher,
                                         SeckillVoucherRepository seckillVoucherRepository,
                                         IdGeneratorPort idGenerator,
                                         ClockPort clockPort) {
        return new SeckillService(seckillStockPort, orderEventPublisher,
                seckillVoucherRepository, idGenerator, clockPort);
    }

    // ==================== 启动钩子 ====================

    /**
     * 核心不依赖 @PostConstruct（那是 Spring 注解），
     * 所以"启动时预热库存"这件事由 adapter 层在应用就绪后触发。
     */
    @Bean
    public SeckillStockPreloader seckillStockPreloader(SeckillService seckillService) {
        return new SeckillStockPreloader(seckillService);
    }

    public static class SeckillStockPreloader {
        private final SeckillService seckillService;

        public SeckillStockPreloader(SeckillService seckillService) {
            this.seckillService = seckillService;
        }

        @EventListener(ApplicationReadyEvent.class)
        public void preload() {
            try {
                seckillService.preloadStock();
            } catch (Exception e) {
                // 预热失败不应阻止应用启动
                System.err.println("[SeckillStockPreloader] 库存预热失败: " + e.getMessage());
            }
        }
    }
}
