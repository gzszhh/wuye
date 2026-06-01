package com.wuye.user.service;

import com.wuye.user.domain.SysUserRole;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;


import java.util.List;

public interface SysUserRoleService {


    // 实现UserDetailsService的方法，加载用户+权限
    UserDetails loadUserByUsername(String username) throws UsernameNotFoundException;

    void bindUserRole(Integer userId, Integer roleId);

    void updateUserRole(Integer userId, Integer roleId);

    Integer getRoleIdsByUserId(Integer userId);

    void updateRole(Integer roleId, Integer userId);

    List<String> selectPermCodesByUserId(Integer userId);

    void insertUserRole(SysUserRole sysUserRole);

    List<String> selectRoleNamesByUserId(Integer userId);

    String getRoleName(Integer roleId);

    Integer register(SysUserRole sysUserRole);
}
