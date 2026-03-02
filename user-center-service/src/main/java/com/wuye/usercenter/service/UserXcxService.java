package com.wuye.usercenter.service;


import com.wuye.usercenter.domain.UserXcx;

public interface UserXcxService {


    UserXcx wxLogin(String code);

    boolean bindRoomid(String openid, String roomid);

    UserXcx getUserByOpenid(String openid);
}
