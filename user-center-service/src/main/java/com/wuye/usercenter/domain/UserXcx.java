package com.wuye.usercenter.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserXcx {
    private Integer id;         // 主键（自增）
    private String openid;      // 微信用户唯一标识
    private String roomid;      // 房间ID（可为空）
    private String name;        // 用户名（可为空）
    private String phone;       // 手机号（可为空）
    private String sex;         // 性别（可为空）
    private String idNumber;    // 身份证号（可为空）
    private String avatar;      // 头像（可为空）
    private Date createTime;    // 创建时间


}
