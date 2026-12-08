package com.hmdp.core.port;

import java.time.LocalDateTime;

/**
 * 【出站端口】时间源。
 *
 * 为什么要抽象时间？因为"秒杀是否在时间窗内"这类规则，
 * 如果直接调 LocalDateTime.now()，单元测试就没法模拟"活动已结束"。
 * 抽成端口后，测试里可以注入固定时间。
 */
public interface ClockPort {

    LocalDateTime now();
}
