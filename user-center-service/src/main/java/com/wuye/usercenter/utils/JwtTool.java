package com.wuye.usercenter.utils;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTValidator;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import com.wuye.share.exception.UnauthorizedException;
import org.springframework.stereotype.Component;

import java.security.KeyPair;
import java.time.Duration;
import java.util.Date;

@Component
public class JwtTool {
    private final JWTSigner jwtSigner;

    // 通过构造函数注入密钥对，初始化JWT签名器
    public JwtTool(KeyPair keyPair) {
        this.jwtSigner = JWTSignerUtil.createSigner("rs256", keyPair);
    }

    /**
     * 生成JWT Token
     * @param userId 用户ID
     * @param ttl Token有效期（Duration类型）
     * @return 生成的JWT Token字符串
     */
    public String createToken(Long userId, Duration ttl) {
        try {
            // 创建JWT对象并设置负载、过期时间和签名器
            return JWT.create()
                    .setPayload("user", userId)  // 设置用户ID到负载
                    .setExpiresAt(new Date(System.currentTimeMillis() + ttl.toMillis()))  // 设置过期时间
                    .setSigner(jwtSigner)  // 设置签名器
                    .sign();  // 生成签名
        } catch (Exception e) {
            throw new RuntimeException("生成Token失败", e);
        }
    }

    /**
     * 解析并验证JWT Token
     * @param token 待解析的Token字符串
     * @return 解析出的用户ID
     * @throws UnauthorizedException 如果Token无效、过期或格式错误
     */
    public Long parseToken(String token) {
        // 1. 校验Token是否为空
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("未登录或Token为空");
        }

        JWT jwt;
        try {
            // 2. 解析JWT字符串
            jwt = JWT.of(token).setSigner(jwtSigner);
        } catch (Exception e) {
            throw new UnauthorizedException("无效的Token格式", e);
        }

        // 3. 验证签名
        if (!jwt.verify()) {
            throw new UnauthorizedException("无效的Token签名");
        }

        // 4. 验证过期时间
        try {
            JWTValidator.of(jwt).validateDate();
        } catch (ValidateException e) {
            throw new UnauthorizedException("Token已过期", e);
        }

        // 5. 获取并验证负载数据
        Object userPayload = jwt.getPayload("user");
        if (!(userPayload instanceof Number)) {  // 更严格的类型检查
            throw new UnauthorizedException("Token负载数据格式错误");
        }

        // 6. 返回用户ID
        return ((Number) userPayload).longValue();
    }
}