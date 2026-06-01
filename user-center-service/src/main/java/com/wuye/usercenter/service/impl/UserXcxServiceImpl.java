package com.wuye.usercenter.service.impl;


import com.wuye.usercenter.domain.UserXcx;
import com.wuye.usercenter.mapper.UserXcxMapper;
import com.wuye.usercenter.service.UserXcxService;
import com.wuye.usercenter.utils.WxUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class UserXcxServiceImpl implements UserXcxService {


    @Resource
    private UserXcxMapper userxcxMapper;
    @Resource
    private WxUtils wxUtils;

    /**
     * 微信登录/注册
     * @param code 前端传入的微信code
     * @return 用户信息（已存在则返回，不存在则注册后返回）
     */
    public UserXcx wxLogin(String code) {
        // 1. 解析code获取openid
        String openid = wxUtils.getOpenidByCode(code);
        // 2. 根据openid查询用户
        UserXcx user = userxcxMapper.selectByOpenid(openid);
        // 3. 无用户则注册
        if (user == null) {
            user = new UserXcx();
            user.setOpenid(openid);
            userxcxMapper.insertUserxcx(user);
            // 注册后查询最新用户信息
            user = userxcxMapper.selectByOpenid(openid);
        }
        return user;
    }

    @Override
    public boolean bindRoomid(String openid, String roomid) {
        // 1. 先查询用户是否存在
        UserXcx user = userxcxMapper.selectByOpenid(openid);
        if (user == null) {
            // 用户不存在，绑定失败
            return false;
        }

        // 2. 更新房屋ID
        int rows = userxcxMapper.updateRoomidByOpenid(openid, roomid);
        // 受影响行数=1则表示更新成功
        return rows > 0;
    }

    /**
     * 根据openid查询用户（直接调用Mapper）
     */
    @Override
    public UserXcx getUserByOpenid(String openid) {
        return userxcxMapper.selectByOpenid(openid);
    }


}
