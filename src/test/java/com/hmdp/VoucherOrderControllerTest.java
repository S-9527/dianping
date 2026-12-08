package com.hmdp;

import com.hmdp.core.user.User;
import com.hmdp.core.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.stream.Collectors;

/** 集成测试：需要 MySQL / Redis 环境 */
@SpringBootTest
@AutoConfigureMockMvc
class VoucherOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("准备 1000 个用户的手机号，供压测使用")
    void prepareUsers() {
        List<String> phones = userRepository.findAll().stream()
                .map(User::getPhone)
                .limit(1000)
                .collect(Collectors.toList());
        System.out.println("可用于压测的手机号数量: " + phones.size());
    }
}
