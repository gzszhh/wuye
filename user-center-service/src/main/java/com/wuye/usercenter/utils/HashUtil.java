package com.wuye.usercenter.utils;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class HashUtil {

    // 生成随机盐（每个用户单独存salt）
    public static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    // SHA256 加盐加密
    public static String sha256WithSalt(String password, String salt) throws Exception {
        // 1. 指定算法为 SHA-256
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        // 2. 密码 + 盐 拼接
        String content = password + salt;
        byte[] hashBytes = digest.digest(content.getBytes());
        // 3. 转16进制字符串存储
        return bytesToHex(hashBytes);
    }

    // 字节数组转16进制
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}