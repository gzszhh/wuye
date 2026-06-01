package com.wuye.user.mapper;


import com.wuye.user.domain.SysUserRole;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysUserRoleMapper {

    List<String> selectPermCodesByUserId(@Param("userId") Integer userId);

    void deleteUserRoleByUserId(Integer userId);

    void insertUserRole(SysUserRole sysUserRole);

    Integer selectRoleIdsByUserId(Integer userId);

    List<String> selectRoleNamesByUserId(Integer userId);


    @Update("update user_role set role_id = #{roleId} where user_id = #{userId}")
    void updateRole(Integer userId, Integer roleId);


    @Select("select role_name from role where role_id = #{roleId}")
    String getRoleName(Integer roleId);


    @Insert("insert into user_role(user_id, role_id) values(#{userId}, #{roleId})")
    Integer register(SysUserRole sysUserRole);
}
