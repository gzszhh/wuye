package com.wuye.usercenter.mapper;




import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wuye.usercenter.domain.Admin;
import jakarta.validation.constraints.NotBlank;
import org.apache.ibatis.annotations.*;
import org.checkerframework.checker.units.qual.A;

import java.util.List;

@Mapper
public interface AdminMapper extends BaseMapper<Admin> {

    @Results({
            @Result(property = "userId", column = "user_id"),
            @Result(property = "username", column = "username"),
            @Result(property = "pwd", column = "pwd"),
            @Result(property = "admName", column = "adm_name"),
            @Result(property = "admSex", column = "adm_sex"),
            @Result(property = "admAge", column = "adm_age"),
            @Result(property = "admPhone", column = "adm_phone"),
            @Result(property = "admMemo", column = "adm_memo"),
            @Result(property = "avatar", column = "avatar"),
    })

    //查询用户
    Admin findByAdminNum(String username);  // 使用@Param

    //添加
    @Insert("insert into admin(username,pwd)" +
            " values (#{id},#{pwd})")
    void add(String id, String pwd);


    @Update("update admin set adm_name=#{admName},adm_sex=#{admSex},adm_age=#{admAge},adm_phone=#{admPhone} where username=#{id}")
    void update(Admin admin);

    @Update("update admin set avatar=#{avatar} where username=#{id}")
    void updateAvatar(String avatar,String id);

//    @Update("update admin set pwd=#{md5String} where username=#{id}")
//    void updatePwd(String md5String, String id);
    @Update("update admin set pwd=#{newPwd}, salt=#{newSalt} where user_id = #{userId}")
    void updatePwdAndSalt(
            @Param("userId") Integer userId,
            @Param("newPwd") String newPwd,
            @Param("newSalt") String newSalt
    );


    void addEmployee(Admin admin);

    @Select("SELECT * FROM admin WHERE user_id = #{userId}")
    Admin findByUserId(Integer userId);

    List<Admin> paging(String username);

    @Delete("delete from admin where username = #{username}")
    void deleteAdmin(String username);

    Admin register(String username, String pwd);


    @Select("SELECT user_id FROM admin WHERE username = #{username}")
    Integer getUserId(String username);

}
