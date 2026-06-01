package com.wuye.user.domain;

import com.wuye.api.dto.Admin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDetailResponse {

    private Admin user;

    // 一、用户基础信息（已隐藏密码等敏感字段）
    private Integer userId;         // 用户ID
    private String username;         // 登录账号
    private String realName;         // 真实姓名
    private Integer enabled;         // 是否启用（1=启用，0=禁用）
    private Date createTime;         // 创建时间

    // 二、用户角色关联信息（便于前端回显角色选择和展示）
    private List<Integer> roleIds;   // 绑定的角色ID列表（如[1,2]，对应超级管理员、普通管理员）
    private List<String> roleNames;  // 绑定的角色名称列表（如["超级管理员", "普通管理员"]，友好展示）

    // 三、可选：用户权限信息（如需前端展示用户拥有的权限，可添加）
    private List<String> permCodes;  // 用户拥有的权限编码列表
    private List<String> permNames;  // 用户拥有的权限名称列表

}
