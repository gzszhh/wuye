package com.wuye.user.domain;

import com.wuye.api.dto.Admin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponse {
    // 用户基础信息（已隐藏密码等敏感字段）
    private Admin user;

    // 用户权限编码列表（如["USER_LIST", "ADMIN_ADD"]，供前端做权限显隐控制）
    private List<String> permCodes;

    // 用户角色ID列表（可选，如需前端展示角色信息可添加）
    private List<Integer> roleIds;

    // 用户角色名称列表（可选，如["超级管理员"]，更友好的展示给前端）
    private List<String> roleNames;

    // 新增：单个角色名称（供前端直接使用）
    private String role;


}
