package com.wuye.user.controller;


import com.wuye.api.dto.Result;
import com.wuye.user.domain.SysUserRole;
import com.wuye.user.domain.UserRoleBindForm;
import com.wuye.user.service.SysUserRoleService;
import jakarta.annotation.Resource;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("user-role") // 统一请求前缀
//@PreAuthorize("hasRole('ROLE_SUPER')") // 仅超级管理员可访问该控制器所有接口
public class SysUserRoleController {
    // 依赖注入服务层接口（面向接口编程，解耦）
    @Resource
    private SysUserRoleService sysUserRoleService;

    /**
     * 功能1：给单个用户绑定角色（如普通管理员升级为超级管理员）
     * 前端传递：{ "userId": 3, "roleId": 1 }
     */
    @PostMapping("/bind")
    public Result<UserRoleBindForm> bindUserRole(@RequestBody UserRoleBindForm form) {
        // 校验参数（简单校验，复杂校验可使用Validator）

        if (form.getUserId()== null || form.getRoleId() == null) {
            return Result.error("用户ID和角色ID不能为空");
        }
        // 转发给Service层处理业务逻辑
        sysUserRoleService.bindUserRole(form.getUserId(), form.getRoleId());
        // 返回统一响应
        return Result.success();
    }

    /**
     * 功能2：修改指定用户的角色（如超级管理员降级为普通管理员）
     */
    @PutMapping("/update")
    public Result<?> updateUserRole(@RequestBody UserRoleBindForm form) {
        if (form.getUserId() == null || form.getRoleId() == null) {
            return Result.error("用户ID和角色ID不能为空");
        }
        sysUserRoleService.updateUserRole(form.getUserId(), form.getRoleId());
        return Result.success("角色修改成功");
    }

    /**
     * 功能3：查询指定用户已绑定的角色ID列表（供前端回显角色选择框）
     */
    @GetMapping("/query/{userId}")
    public Integer queryUserRoles(@PathVariable Integer userId) {
        Integer roleIds = sysUserRoleService.getRoleIdsByUserId(userId);
        return roleIds;
    }


    @GetMapping("/selectPermCodesByUserId")
    public List<String> selectPermCodesByUserId(@RequestParam Integer userId){
        List<String> permCodes = sysUserRoleService.selectPermCodesByUserId(userId);
        return permCodes;
    }


    @GetMapping("/selectRoleNamesByUserId")
    public List<String> selectRoleNamesByUserId(@RequestParam Integer userId){
        List<String> roleNames  = sysUserRoleService.selectRoleNamesByUserId(userId);
        return roleNames;
    };



    @PostMapping("/insertUserRole")
    public void insertUserRole(@RequestBody SysUserRole sysUserRole){
        sysUserRoleService.insertUserRole(sysUserRole);
    };


    @GetMapping("/getRoleName")
    public String getRoleName(@RequestParam Integer roleId){
        String rolename = sysUserRoleService.getRoleName(roleId);
        return rolename;
    }


    @PostMapping("/register")
    public Integer register(@RequestBody SysUserRole sysUserRole){
        System.out.println("这个"+sysUserRole.getUserId());
        System.out.println("这个2"+sysUserRole.getRoleId());
        return sysUserRoleService.register(sysUserRole);
    }


}
