package com.wuye.usercenter.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.wuye.usercenter.domain.Admin;
import com.wuye.usercenter.domain.PageBean;

public interface AdminService extends IService<Admin> {


    Admin findByAdminNum(String username);

    Admin findByUserId(Integer userId);

    void update(Admin admin);

    void updateAvatar(String avatar,String userInfo);

//    void updatePwd(String newPwd,String userInfo);


    void addEmployee(Admin admin);

    PageBean<Admin> paging(Integer pageNum, Integer pageSize, String username);

    void deleteAdmin(String username);


    Admin register(Admin admin);


    void updatePwdAndSalt(Integer userId, String newEncryptPwd, String newSalt);
}
