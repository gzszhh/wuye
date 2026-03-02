package com.wuye.user.domain;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SysUserRole {

    private Integer userRoleId; // 关联ID（自增主键）
    private Integer userId; // 用户ID
    private Integer roleId; // 角色ID


}
