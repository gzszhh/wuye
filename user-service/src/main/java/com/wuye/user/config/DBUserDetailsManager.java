package com.wuye.user.config;



import com.wuye.api.client.AdminClient;
import com.wuye.api.client.SysUserRoleClinet;
import com.wuye.api.dto.Admin;
import jakarta.annotation.Resource;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 纯MyBatis实现的用户信息加载服务
 * 实现UserDetailsService接口，为Spring Security提供用户认证和授权的数据源
 */
@Service("dbUserDetailsManager") // 给Bean命名，便于WebSecurityConfig注入
public class DBUserDetailsManager implements UserDetailsService {

    // 注入纯MyBatis Mapper，操作数据库查询用户信息
    @Resource
    private AdminClient adminClient;

    // 注入纯MyBatis Mapper，查询用户对应的权限编码
    @Resource
    private SysUserRoleClinet sysUserRoleClinet;

    // DBUserDetailsManager.java
    @Override
    public UserDetails loadUserByUsername(String userIdStr) throws UsernameNotFoundException {
        // 将入参（用户ID字符串）转为Integer
        Integer userId = Integer.parseInt(userIdStr);
        // 按用户ID查询用户
        Admin admin = adminClient.findByUserId(userId);
        if (admin == null) {
            throw new UsernameNotFoundException("登录失败：用户ID不存在，请检查账号");
        }

        // 查询该用户的权限列表
        List<String> permCodes = sysUserRoleClinet.selectPermCodesByUserId(userId);
        // 封装为Spring Security识别的权限对象
        Collection<GrantedAuthority> authorities = permCodes.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        List<String> roles = sysUserRoleClinet.selectRoleNamesByUserId(userId); // 需新增Mapper方法，查询用户的role_name
        roles.forEach(role -> authorities.add(new SimpleGrantedAuthority(role)));

        // 返回UserDetails对象（Spring Security认证用）
        return new User(
                admin.getUsername(), // 用户名（可保留）
                admin.getPwd(),      // 加密后的密码（Spring Security自动校验）
                authorities          // 用户权限
        );
    }
}