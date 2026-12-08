package com.hmdp.application.user;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import com.hmdp.application.auth.CurrentUser;
import com.hmdp.application.dto.LoginCommand;
import com.hmdp.application.dto.UserView;
import com.hmdp.common.constant.RedisConstants;
import com.hmdp.common.constant.SystemConstants;
import com.hmdp.common.exception.BizException;
import com.hmdp.common.util.RegexUtils;
import com.hmdp.domain.user.User;
import com.hmdp.domain.user.UserInfo;
import com.hmdp.domain.user.UserInfoRepository;
import com.hmdp.domain.user.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 用户应用服务。
 *
 * 应用层的职责：编排用例（use case）——校验入参、加载聚合、调用领域行为、持久化、返回视图。
 * 它不写业务规则（规则在 domain），也不碰 SQL（在 infrastructure）。
 */
@Slf4j
@Service
public class UserAppService {

    private final UserRepository userRepository;
    private final UserInfoRepository userInfoRepository;
    private final StringRedisTemplate stringRedisTemplate;

    public UserAppService(UserRepository userRepository,
                          UserInfoRepository userInfoRepository,
                          StringRedisTemplate stringRedisTemplate) {
        this.userRepository = userRepository;
        this.userInfoRepository = userInfoRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /** 发送验证码 */
    public void sendCode(String phone) {
        if (RegexUtils.isPhoneInvalid(phone)) {
            throw new BizException("手机号格式错误");
        }
        String code = RandomUtil.randomNumbers(6);
        stringRedisTemplate.opsForValue()
                .set(RedisConstants.LOGIN_CODE_KEY + phone, code, 2, TimeUnit.MINUTES);
        log.info("短信验证码发送成功：{}", code);
    }

    /** 登录，返回 token */
    public String login(LoginCommand command) {
        String phone = command.getPhone();
        String code = command.getCode();
        if (RegexUtils.isPhoneInvalid(phone)) {
            throw new BizException("手机号格式错误");
        }
        String cacheCode = stringRedisTemplate.opsForValue().get(RedisConstants.LOGIN_CODE_KEY + phone);
        if (cacheCode == null || !cacheCode.equals(code)) {
            throw new BizException("验证码不一致，请重新输入");
        }
        User user = userRepository.findByPhone(phone)
                .orElseGet(() -> {
                    User created = User.register(phone, SystemConstants.USER_NICK_NAME_PREFIX);
                    userRepository.save(created);
                    return created;
                });
        return createToken(user);
    }

    /** 生成登录 token 并写入 Redis */
    private String createToken(User user) {
        String token = UUID.randomUUID().toString(true);
        UserView view = toView(user);
        Map<String, Object> map = BeanUtil.beanToMap(view, new HashMap<>(),
                CopyOptions.create().setIgnoreNullValue(true)
                        .setFieldValueEditor((fieldName, fieldValue) -> String.valueOf(fieldValue)));
        String tokenKey = RedisConstants.LOGIN_USER_KEY + token;
        stringRedisTemplate.opsForHash().putAll(tokenKey, map);
        stringRedisTemplate.expire(tokenKey, 30, TimeUnit.MINUTES);
        return token;
    }

    public UserView findById(Long userId) {
        return userRepository.findById(userId).map(this::toView).orElse(null);
    }

    public UserInfo findUserInfo(Long userId) {
        return userInfoRepository.findByUserId(userId).orElse(null);
    }

    /** 签到 */
    public void sign() {
        Long userId = CurrentUser.requireUserId();
        LocalDateTime now = LocalDateTime.now();
        String key = RedisConstants.USER_SIGN_KEY + userId
                + now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        stringRedisTemplate.opsForValue().setBit(key, now.getDayOfMonth() - 1, true);
    }

    /** 统计本月连续签到天数 */
    public int signCount() {
        Long userId = CurrentUser.requireUserId();
        LocalDateTime now = LocalDateTime.now();
        String key = RedisConstants.USER_SIGN_KEY + userId
                + now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        int dayOfMonth = now.getDayOfMonth();
        List<Long> result = stringRedisTemplate.opsForValue()
                .bitField(key, BitFieldSubCommands.create()
                        .get(BitFieldSubCommands.BitFieldType.unsigned(dayOfMonth))
                        .valueAt(0));
        if (result == null || result.isEmpty()) {
            return 0;
        }
        Long num = result.get(0);
        if (num == null || num == 0) {
            return 0;
        }
        int count = 0;
        while ((num & 1) != 0) {
            count++;
            num >>>= 1;
        }
        return count;
    }

    public UserView toView(User user) {
        UserView view = new UserView();
        BeanUtil.copyProperties(user, view);
        return view;
    }
}
