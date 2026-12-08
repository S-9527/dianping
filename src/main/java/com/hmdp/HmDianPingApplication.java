package com.hmdp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@EnableAspectJAutoProxy(exposeProxy = true)
@MapperScan({
        "com.hmdp.user.internal.mapper",
        "com.hmdp.shop.internal.mapper",
        "com.hmdp.blog.internal.mapper",
        "com.hmdp.follow.internal.mapper",
        "com.hmdp.voucher.internal.mapper",
        "com.hmdp.seckill.internal.mapper"
})
@EnableRabbit
@SpringBootApplication
public class HmDianPingApplication {
    //
    public static void main(String[] args) {
        SpringApplication.run(HmDianPingApplication.class, args);
    }

}
