package com.hmdp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@EnableAspectJAutoProxy(exposeProxy = true)
@MapperScan({
        "com.hmdp.user.mapper",
        "com.hmdp.shop.mapper",
        "com.hmdp.blog.mapper",
        "com.hmdp.follow.mapper",
        "com.hmdp.voucher.mapper",
        "com.hmdp.seckill.mapper"
})
@EnableRabbit
@SpringBootApplication
public class HmDianPingApplication {
    //
    public static void main(String[] args) {
        SpringApplication.run(HmDianPingApplication.class, args);
    }

}
