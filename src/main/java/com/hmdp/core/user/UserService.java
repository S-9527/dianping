package com.hmdp.core.user;

import com.hmdp.core.port.CheckInPort;
import com.hmdp.core.port.TokenStorePort;
import com.hmdp.core.port.VerificationCodePort;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户用例（Use Case）—— 六边形核心。
 *
 * 注意这个类的依赖：全部是 com.hmdp.core.port.* 下的端口。
 * 它没有 StringRedisTemplate、没有 @Service、没有 @Resource。
 * 你可以直接 new UserService(ports...) 在纯 JUnit 里测它。
 */
public class UserService {

    /** 手机号正则（原 RegexPatterns 的业务规则，收进核心） */
    private static final String PHONE_REGEX =
            "^1([38][0-9]|4[579]|5[0-3,5-9]|6[6]|7[0135678]|9[89])\\d{8}$";

    private final UserRepository userRepository;
    private final UserInfoRepository userInfoRepository;
    private final TokenStorePort tokenStore;
    private final VerificationCodePort verificationCode;
    private final CheckInPort checkIn;
    private final com.hmdp.core.port.IdGeneratorPort idGenerator;

    public UserService(UserRepository userRepository,
                       UserInfoRepository userInfoRepository,
                       TokenStorePort tokenStore,
                       VerificationCodePort verificationCode,
                       CheckInPort checkIn,
                       com.hmdp.core.port.IdGeneratorPort idGenerator) {
        this.userRepository = userRepository;
        this.userInfoRepository = userInfoRepository;
        this.tokenStore = tokenStore;
        this.verificationCode = verificationCode;
        this.checkIn = checkIn;
        this.idGenerator = idGenerator;
    }

    public static boolean isPhoneInvalid(String phone) {
        return phone == null || phone.trim().isEmpty() || !phone.matches(PHONE_REGEX);
    }

    /** 发送验证码。code 的生成交给外围实现（可能接短信服务商） */
    public void sendCode(String phone, String code) {
        if (isPhoneInvalid(phone)) {
            throw new IllegalArgumentException("手机号格式错误");
        }
        verificationCode.save(phone, code, 120);
    }

    /**
     * 登录：校验验证码 → 查/建用户 → 生成 token。
     * 返回 token，由接口层交给前端。
     */
    public String login(String phone, String code) {
        if (isPhoneInvalid(phone)) {
            throw new IllegalArgumentException("手机号格式错误");
        }
        String cached = verificationCode.find(phone);
        if (cached == null || !cached.equals(code)) {
            throw new IllegalArgumentException("验证码不一致，请重新输入");
        }
        User user = userRepository.findByPhone(phone)
                .orElseGet(() -> {
                    User created = User.register(phone, "user_", randomSuffix());
                    userRepository.save(created);
                    return created;
                });
        String token = java.util.UUID.randomUUID().toString().replace("-", "");
        Map<String, String> attrs = new HashMap<>();
        attrs.put("id", String.valueOf(user.getId()));
        attrs.put("nickName", user.getNickName());
        attrs.put("icon", user.getIcon() == null ? "" : user.getIcon());
        tokenStore.saveToken(token, attrs, 1800);
        return token;
    }

    private String randomSuffix() {
        // 用 ID 生成器派生一个伪随机串，避免核心依赖 RandomUtil
        return Long.toString(idGenerator.nextId("nick"), 36);
    }

    public User findById(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }

    public UserInfo findUserInfo(Long userId) {
        return userInfoRepository.findByUserId(userId).orElse(null);
    }

    public void sign(Long userId, int dayOfMonth) {
        checkIn.markSigned(userId, dayOfMonth);
    }

    public int signCount(Long userId, int dayOfMonth) {
        return checkIn.countConsecutiveSigns(userId, dayOfMonth);
    }
}
