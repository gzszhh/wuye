package com.wuye.user.utils;


import org.springframework.security.crypto.password.PasswordEncoder;

public class MD5PasswordEncoder implements PasswordEncoder {
    @Override
    public String encode(CharSequence rawPassword) {
        // 调用你的Md5Util生成密文
        return Md5Util.getMD5String(rawPassword.toString());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        // 调用你的Md5Util验证密码（等价于手动验证逻辑）
        return Md5Util.checkPassword(rawPassword.toString(), encodedPassword);
    }
}
