package com.wuye.usercenter.utils;

import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;


/**
 * 微信小程序工具类：RestTemplate版（无HttpClient，避免版本冲突）
 * 核心：获取openid、小程序access_token
 */
@Component
public class WxUtils {

    // 从application.yml/application.properties读取小程序配置（推荐，避免硬编码）
    @Value("${wx.miniapp.appid}")
    private String WX_APPID; // 小程序AppID（微信公众平台获取）

    @Value("${wx.miniapp.secret}")
    private String WX_SECRET; // 小程序Secret（微信公众平台获取）

    // 微信小程序解析code获取openid的接口地址
    private static final String JS_CODE_2_SESSION = "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    @Resource
    private RestTemplate restTemplate; // 注入Spring自带的RestTemplate

    /**
     * 核心方法：通过微信登录code获取openid（唯一标识）
     * @param code 前端wx.login()获取的临时登录凭证
     * @return 微信用户openid
     * @throws RuntimeException 解析失败时抛出异常（如code无效、AppID错误）
     */
    public String getOpenidByCode(String code) {
        try {
            // 1. 拼接微信接口完整地址（替换AppID、Secret、code）
            String requestUrl = String.format(JS_CODE_2_SESSION, WX_APPID, WX_SECRET, code);

            // 2. 调用微信接口，获取返回结果（JSON字符串）
            String responseStr = restTemplate.getForObject(requestUrl, String.class);
            System.out.println("微信接口返回结果：" + responseStr); // 打印日志，方便排查

            // 3. 解析JSON字符串为JSONObject
            JSONObject resultObj = JSONObject.parseObject(responseStr);

            // 4. 检查微信接口是否返回错误（errcode不为0则为失败）
            if (resultObj.containsKey("errcode") && resultObj.getInteger("errcode") != 0) {
                String errMsg = resultObj.getString("errmsg");
                throw new RuntimeException("微信解析code失败：" + errMsg + "（errcode：" + resultObj.getInteger("errcode") + "）");
            }

            // 5. 解析成功，返回openid
            return resultObj.getString("openid");

        } catch (Exception e) {
            throw new RuntimeException("获取openid失败：" + e.getMessage(), e); // 抛出异常，带完整栈信息
        }
    }

    /**
     * 可选方法：获取小程序access_token（后续解析手机号、模板消息等会用到）
     * @return 小程序access_token
     */
    public String getWxAccessToken() {
        String tokenUrl = String.format("https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s", WX_APPID, WX_SECRET);
        String responseStr = restTemplate.getForObject(tokenUrl, String.class);
        JSONObject resultObj = JSONObject.parseObject(responseStr);
        if (resultObj.containsKey("errcode") && resultObj.getInteger("errcode") != 0) {
            throw new RuntimeException("获取access_token失败：" + resultObj.getString("errmsg"));
        }
        return resultObj.getString("access_token");
    }
}