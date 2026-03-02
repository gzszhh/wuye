package com.wuye.user.utils;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTValidator;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import com.wuye.share.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;

import java.io.InputStream;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;


@Component
public class JwtUtil {
    // 1. 注入RSA密钥对（和网关用同一个JKS文件/配置）
    private final JWTSigner jwtSigner;

    // 2. 从配置读取JKS文件信息（和网关的application.yml配置一致）
    public JwtUtil(
            @Value("${wy.jwt.location}") String keyLocation,
            @Value("${wy.jwt.alias}") String alias,
            @Value("${wy.jwt.password}") String password) throws Exception {
        // 加载JKS文件，获取RSA密钥对（修复语法错误）
        KeyStore keyStore = KeyStore.getInstance("JKS"); // 去掉type:，直接传"JKS"
        try (InputStream is = ResourceUtils.getURL(keyLocation).openStream()) {
            keyStore.load(is, password.toCharArray());
        }
        // 完整获取密钥对
        PrivateKey privateKey = (PrivateKey) keyStore.getKey(alias, password.toCharArray());
        PublicKey publicKey = keyStore.getCertificate(alias).getPublicKey();
        KeyPair keyPair = new KeyPair(publicKey, privateKey);

        // 初始化RS256签名器（和网关一致）
        this.jwtSigner = JWTSignerUtil.createSigner("rs256", keyPair);
    }

    /**
     * 解析Token（和网关逻辑完全一致）
     */
    public Long parseToken(String token) {
        // 1. 校验token是否为空
        if (token == null) {
            throw new UnauthorizedException("未登录");
        }
        // 2. 校验并解析jwt
        JWT jwt;
        try {
            jwt = JWT.of(token).setSigner(jwtSigner);
        } catch (Exception e) {
            throw new UnauthorizedException("无效的token", e);
        }
        // 3. 校验jwt是否有效
        if (!jwt.verify()) {
            throw new UnauthorizedException("无效的token");
        }
        // 4. 校验是否过期
        try {
            JWTValidator.of(jwt).validateDate();
        } catch (ValidateException e) {
            throw new UnauthorizedException("token已经过期");
        }
        // 5. 解析用户ID（和网关一致，载荷字段是user）
        Object userPayload = jwt.getPayload("user");
        if (userPayload == null) {
            throw new UnauthorizedException("无效的token");
        }
        try {
            return Long.valueOf(userPayload.toString());
        } catch (RuntimeException e) {
            throw new UnauthorizedException("无效的token");
        }

    }
}