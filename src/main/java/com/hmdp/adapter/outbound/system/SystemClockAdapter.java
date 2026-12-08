package com.hmdp.adapter.outbound.system;

import com.hmdp.core.port.ClockPort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** 【出站适配器】ClockPort 的系统时钟实现 */
@Component
public class SystemClockAdapter implements ClockPort {

    @Override
    public LocalDateTime now() {
        return LocalDateTime.now();
    }
}
