package com.wuye.usercenter.controller;


import com.wuye.api.dto.Result;


import com.wuye.usercenter.domain.UserXcx;
import com.wuye.usercenter.service.UserXcxService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/userxcx")
public class UserXcxController {


    @Resource
    private UserXcxService userxcxService;

    /**
     * 微信小程序登录接口
     * 前端请求路径：/user/wxxcx/paging
     * 前端传参：{"code": "微信code"}
     */
    @PostMapping("/info")
    public Result<UserXcx> wxLogin(@RequestBody Map<String, String> param) {
        System.out.println("这个"+param);
        String code = param.get("code");
        System.out.println("这个2"+code);
        // 1. 参数校验
        if (code == null || code.isEmpty()) {
            return Result.error("微信登录凭证code不能为空");
        }
        // 2. 执行业务：登录/注册（原有逻辑不变）
        try {
            UserXcx user = userxcxService.wxLogin(code);
            System.out.println("这个3"+user);
            return Result.success(user); // code=0，data=用户对象
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("微信登录失败：" + e.getMessage()); // code=1
        }
    }

    // 小程序绑定房屋ID接口：/userxcx/bindRoomid
    @PostMapping("/bindRoomid")
    public Result<Boolean> bindRoomid(@RequestBody Map<String, String> param) {
        String openid = param.get("openid");
        String roomid = param.get("roomid");
        // 1. 参数校验
        if (openid == null || openid.isEmpty() || roomid == null || roomid.isEmpty()) {
            return Result.error("openid和房屋ID不能为空");
        }
        // 2. 执行业务：绑定房屋ID
        try {
            boolean isSuccess = userxcxService.bindRoomid(openid, roomid);
            if (isSuccess) {
                return Result.success(true); // code=0，data=true
            } else {
                return Result.error("房屋ID绑定失败，用户不存在"); // code=1
            }
        } catch (Exception e) {
            return Result.error("房屋ID绑定失败：" + e.getMessage()); // code=1
        }
    }

    // 小程序根据openid查询用户：/userxcx/getUserByOpenid
    @PostMapping("/getUserByOpenid")
    public Result<UserXcx> getUserByOpenid(@RequestBody Map<String, String> param) {
        String openid = param.get("openid");
        if (openid == null || openid.isEmpty()) {
            return Result.error("openid不能为空");
        }
        try {
            UserXcx user = userxcxService.getUserByOpenid(openid);
            if (user != null) {
                return Result.success(user); // code=0，data=用户对象
            } else {
                return Result.error("用户不存在"); // code=1
            }
        } catch (Exception e) {
            return Result.error("查询用户信息失败：" + e.getMessage()); // code=1
        }
    }

}
