package com.hmdp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * DDD 分层架构入口。
 *
 * 分层与依赖方向（箭头指向被依赖方）：
 *
 *   interfaces  ──>  application  ──>  domain
 *                                          ^
 *                                          |
 *                                  infrastructure
 *
 * 关键点：domain 不依赖任何其它层；infrastructure 依赖 domain（实现其接口），
 * 而不是反过来。这就是"依赖倒置"——编译期箭头永远指向领域层。
 */
@EnableAspectJAutoProxy(exposeProxy = true)
@MapperScan("com.hmdp.infrastructure.persistence.mapper")
@EnableRabbit
@SpringBootApplication
public class HmDianPingApplication {

    public static void main(String[] args) {
        SpringApplication.run(HmDianPingApplication.class, args);
    }
}
