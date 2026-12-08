package com.hmdp.adapter.outbound.system;

import cn.hutool.core.util.RandomUtil;
import com.hmdp.core.port.PasswordHasherPort;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/** 【出站适配器】PasswordHasherPort 的 MD5 + 盐实现 */
@Component
public class Md5PasswordHasherAdapter implements PasswordHasherPort {

    @Override
    public String encode(String rawPassword) {
        String salt = RandomUtil.randomString(20);
        return salt + "@" + DigestUtils.md5DigestAsHex(
                (rawPassword + salt).getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public boolean matches(String encodedPassword, String rawPassword) {
        if (encodedPassword == null || rawPassword == null) {
            return false;
        }
        if (!encodedPassword.contains("@")) {
            throw new IllegalArgumentException("密码格式不正确！");
        }
        String salt = encodedPassword.split("@")[0];
        return encodedPassword.equals(
                salt + "@" + DigestUtils.md5DigestAsHex(
                        (rawPassword + salt).getBytes(StandardCharsets.UTF_8)));
    }
}
