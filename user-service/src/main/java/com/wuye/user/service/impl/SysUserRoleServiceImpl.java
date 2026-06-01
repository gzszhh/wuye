package com.wuye.user.service.impl;


import com.wuye.api.client.AdminClient;
import com.wuye.api.dto.Admin;
import com.wuye.user.domain.SysUserRole;
import com.wuye.user.mapper.SysUserRoleMapper;
import com.wuye.user.service.SysUserRoleService;
import jakarta.annotation.Resource;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysUserRoleServiceImpl implements SysUserRoleService {

    // 依赖注入Mapper（持久层），操作数据库
    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    @Resource
    private AdminClient adminClient;

    /**
     * 功能1：绑定用户角色（核心业务逻辑：先删后加，避免重复绑定）
     * @Transactional：事务注解，确保删除和新增原子性
     */
    @Override
    public void bindUserRole(Integer userId, Integer roleId) {
        // 步骤1：先删除该用户已有的所有角色关联（保证一个用户仅绑定一个角色，多角色场景可调整）
        sysUserRoleMapper.deleteUserRoleByUserId(userId);
        // 步骤2：新增用户-角色关联
        SysUserRole sysUserRole = new SysUserRole();
        sysUserRole.setUserId(userId);
        sysUserRole.setRoleId(roleId);
        sysUserRoleMapper.insertUserRole(sysUserRole);
    }

    /**
     * 功能2：修改用户角色（复用绑定逻辑，简化代码）
     */
    @Override
    public void updateUserRole(Integer userId, Integer newRoleId) {
        // 直接复用绑定逻辑（先删后加）
        this.bindUserRole(userId, newRoleId);
    }


    @Override
    public void insertUserRole(SysUserRole sysUserRole) {
        sysUserRoleMapper.insertUserRole(sysUserRole);
    }

    /**
     * 功能3：根据用户ID查询角色ID列表（供前端回显）
     */
    @Override
    public Integer getRoleIdsByUserId(Integer userId) {
        // 直接调用Mapper查询，无复杂业务逻辑
        return sysUserRoleMapper.selectRoleIdsByUserId(userId);
    }


    @Override
    public List<String> selectPermCodesByUserId(Integer userId) {
        return sysUserRoleMapper.selectPermCodesByUserId(userId);
    }

    @Override
    public void updateRole(Integer roleId, Integer userId) {
        sysUserRoleMapper.updateRole(roleId,userId);
    }


    @Override
    public List<String> selectRoleNamesByUserId(Integer userId) {
        return sysUserRoleMapper.selectRoleNamesByUserId(userId);
    }


    @Override
    public String getRoleName(Integer roleId) {
        return sysUserRoleMapper.getRoleName(roleId);
    }

    // 实现UserDetailsService的方法，加载用户+权限
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 查询用户基本信息
        Admin admin = adminClient.findByAdminNum(username);
        if (admin == null) {
            throw new UsernameNotFoundException("用户不存在");
        }

        // 2. 查询用户对应的权限列表
        List<String> permCodes = sysUserRoleMapper.selectPermCodesByUserId(admin.getUserId());
        // 3. 将权限字符串封装为GrantedAuthority（Spring Security识别的权限对象）
        List<GrantedAuthority> authorities = permCodes.stream()
                .map(SimpleGrantedAuthority::new) // 核心：将权限字符串转为SimpleGrantedAuthority
                .collect(Collectors.toList());

        // 4. 返回UserDetails对象（包含用户名、密码、权限）
        return new User(
                admin.getUsername(),
                admin.getPwd(), // 注意：密码需是加密后的（若后端启用密码加密）
                authorities
        );
    }


    @Override
    public Integer register(@RequestBody SysUserRole sysUserRole) {
        return sysUserRoleMapper.register(sysUserRole);
    }
}
