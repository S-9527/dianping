package com.hmdp;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.thread.ThreadUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmdp.application.dto.LoginCommand;
import com.hmdp.common.result.Result;
import com.hmdp.domain.user.User;
import com.hmdp.domain.user.UserRepository;
import lombok.SneakyThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

@SpringBootTest
@AutoConfigureMockMvc
class VoucherOrderControllerTest {

    @Resource
    private MockMvc mockMvc;

    @Resource
    private UserRepository userRepository;

    @Resource
    private ObjectMapper mapper;

    @Test
    @SneakyThrows
    @DisplayName("登录1000个用户，并输出到文件中")
    void login() {
        // 领域仓储没有"limit 1000"这种查询，这里用全量查询后截断代替
        List<String> phoneList = userRepository.findAll().stream()
                .map(User::getPhone)
                .limit(1000)
                .collect(Collectors.toList());

        ExecutorService executorService = ThreadUtil.newExecutor(phoneList.size());
        List<String> tokenList = new CopyOnWriteArrayList<>();
        CountDownLatch countDownLatch = new CountDownLatch(phoneList.size());
        phoneList.forEach(phone -> executorService.execute(() -> {
            try {
                String codeJson = mockMvc.perform(MockMvcRequestBuilders
                                .post("/user/code")
                                .queryParam("phone", phone))
                        .andExpect(MockMvcResultMatchers.status().isOk())
                        .andReturn().getResponse().getContentAsString();
                Result result = mapper.readerFor(Result.class).readValue(codeJson);
                Assert.isTrue(result.getSuccess(), String.format("获取“%s”手机号的验证码失败", phone));

                LoginCommand form = new LoginCommand();
                form.setPhone(phone);
                form.setCode("123456");
                String json = mapper.writeValueAsString(form);

                String tokenJson = mockMvc.perform(MockMvcRequestBuilders
                                .post("/user/login").content(json).contentType(MediaType.APPLICATION_JSON))
                        .andExpect(MockMvcResultMatchers.status().isOk())
                        .andReturn().getResponse().getContentAsString();
                result = mapper.readerFor(Result.class).readValue(tokenJson);
                Assert.isTrue(result.getSuccess(), String.format("获取“%s”手机号的token失败", phone));
                tokenList.add(result.getData().toString());
                countDownLatch.countDown();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }));
        countDownLatch.await();
        executorService.shutdown();
        Assert.isTrue(tokenList.size() == phoneList.size());
        System.out.println("登录成功数量: " + tokenList.size());
    }
}
