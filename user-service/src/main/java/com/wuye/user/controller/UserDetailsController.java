package com.wuye.user.controller;


import jakarta.annotation.Resource;


import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.wuye.api.client.AdminClient;
import com.wuye.api.dto.Admin;
import com.wuye.api.dto.Result;
import com.wuye.user.domain.UserDetailResponse;
import com.wuye.user.domain.UserInfoResponse;
import com.wuye.user.domain.UserRoleBindForm;
import com.wuye.user.mapper.SysUserRoleMapper;
import com.wuye.user.service.SysUserRoleService;
import org.springframework.security.core.Authentication;
import jakarta.annotation.Resource;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserDetailsController {

    // 注入用户Mapper（纯MyBatis，操作admin表）
    @Resource
    private AdminClient adminClient;
    // 注入用户-角色Mapper（查询用户权限/角色）
    @Resource
    private SysUserRoleMapper sysUserRoleMapper;
    // 注入密码编码器（密码加密/校验）
    @Resource
    private SysUserRoleService sysUserRoleService;

    /**
     * 功能1：查询当前登录用户的信息和权限（供前端展示/权限控制）
     */
    @GetMapping("/current")
    // 可选：添加权限控制，仅登录用户可访问
//    @PreAuthorize("isAuthenticated()")
    public Result<?> getCurrentUser() {
        // 1. 从Spring Security上下文获取当前登录用户名
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("当前用户权限：" + ((org.springframework.security.core.Authentication) authentication).getAuthorities());
        // 排除匿名用户
        if (authentication == null || "anonymousUser".equals(authentication.getName())) {
            return Result.error("用户未登录，请先登录");
        }
        String username = authentication.getName();

        // 2. 纯MyBatis查询：根据用户名获取用户基础信息
        Admin currentUser = adminClient.findByAdminNum(username);
        if (currentUser == null) {
            return Result.error("用户信息不存在");
        }

        // 3. 纯MyBatis查询：根据用户ID获取权限编码列表（供前端控制页面显隐）
        List<String> permCodes = sysUserRoleMapper.selectPermCodesByUserId(currentUser.getUserId());

        System.out.println("当前用户权限列表："+permCodes);

        // 处理空值：避免返回null，给前端返回空列表
        permCodes = permCodes == null ? Collections.emptyList() : permCodes;


        List<String> roleNames = sysUserRoleMapper.selectRoleNamesByUserId(currentUser.getUserId());
        roleNames = roleNames == null ? Collections.emptyList() : roleNames;
        // 取第一个角色（超级管理员/普通管理员），无则默认普通管理员
        String roleName = roleNames.isEmpty() ? "ROLE_ORDINARY" : roleNames.get(0);     //这里会没有给prdinary

//        String roleName = "ROLE_SUPER";
        System.out.println("当前用户角色：" + roleName);
//        System.out.println("当前用户角色：" + roleName);


        // 4. 隐藏敏感信息（密码不返回给前端）
        currentUser.setPwd(null);

        // 5. 封装返回结果
        UserInfoResponse response = new UserInfoResponse();
        response.setUser(currentUser);
        response.setPermCodes(permCodes);
        response.setRoleNames(roleNames);
        response.setRole(roleName);



        return Result.success(response);
    }

    /**
     * 功能3：查询指定用户的详情（仅超级管理员可访问，用于用户管理）
     */
    @GetMapping("/detail/{userId}")
    // 修正：兼容角色前缀，若角色表是ROLE_ADMIN则写hasRole('ADMIN')，若直接是ADMIN则用hasAuthority('ADMIN')
//    @PreAuthorize("hasRole('SUPER')") // 等价于 hasAuthority('ROLE_ADMIN')
    public Result<?> getUserDetail(@PathVariable Integer userId) {
        // 1. 参数校验
        if (userId == null || userId <= 0) {
            return Result.error("用户ID不能为空且需为正整数");
        }

        // 2. 纯MyBatis查询：根据userId查询用户（新增的Mapper方法）
        Admin user = adminClient.findByUserId(userId);
        if (user == null) {
            return Result.error("该用户不存在");
        }

        // 3. 查询该用户的角色ID列表
        Integer roleIds = sysUserRoleMapper.selectRoleIdsByUserId(userId);
//        // 处理空值：避免返回null
//        roleIds = roleIds == null ? Collections.emptyList() : roleIds;

        // 4. 隐藏敏感信息
        user.setPwd(null);

        // 5. 封装返回
        UserDetailResponse response = new UserDetailResponse();
        response.setUser(user);
        response.setRoleIds(Collections.singletonList(roleIds));

        return Result.success(response);
    }


    @PutMapping("/updateRole")
    public Result updateRole(@RequestBody UserRoleBindForm dto) {
        System.out.println("这个"+dto);

        Admin admin = adminClient.findByAdminNum(dto.getUsername());
        if (admin == null) {
            return Result.error("员工不存在");
        }
        Integer userId = admin.getUserId(); // 假设admin表有user_id字段



        System.out.println("这个2"+ userId);
        System.out.println("这个3"+ dto.getRoleId());
        // 2. 更新user_role表
        sysUserRoleMapper.updateRole(userId, dto.getRoleId());
        return Result.success("修改成功");
    }
}