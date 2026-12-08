package com.hmdp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 六边形架构（端口-适配器）入口。
 *
 * <pre>
 *                        ┌──────────────────────┐
 *   入站适配器            │                      │   出站适配器
 *   (HTTP/MQ/定时)  ────> │      CORE 核心        │ ────> (MySQL/Redis/MQ/文件)
 *                        │  纯 POJO，零框架依赖   │
 *                        └──────────────────────┘
 *                              ▲          │
 *                              │ 端口接口   │
 *                              └──────────┘
 * </pre>
 *
 * 包结构：
 *   core/                 六边形中心：实体、聚合根、用例、端口接口（零框架注解）
 *   adapter/inbound/      入站适配器：HTTP Controller、MQ 消费者
 *   adapter/outbound/     出站适配器：MySQL、Redis、RabbitMQ、文件存储
 *   adapter/config/       装配：把核心 POJO 注册为 Spring Bean
 *
 * 验证核心纯净性：
 *   grep -rn "lombok\|springframework\|baomidou\|redis" src/main/java/com/hmdp/core/
 *   → 输出应当为空
 */
@EnableAspectJAutoProxy(exposeProxy = true)
@MapperScan("com.hmdp.adapter.outbound.persistence.mapper")
@EnableRabbit
@SpringBootApplication
public class HmDianPingApplication {

    public static void main(String[] args) {
        SpringApplication.run(HmDianPingApplication.class, args);
    }
}
