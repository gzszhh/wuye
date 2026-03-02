package com.wuye.usercenter.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;


import com.wuye.api.client.SysUserRoleClinet;
import com.wuye.api.dto.SysUserRole;
import com.wuye.usercenter.domain.Admin;
import com.wuye.usercenter.domain.PageBean;
import com.wuye.usercenter.mapper.AdminMapper;
import com.wuye.usercenter.service.AdminService;
import com.wuye.usercenter.utils.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminMapper adminMapper;
    @Autowired
    private SysUserRoleClinet sysUserRoleClinet;



    //登录的
    @Override
    public Admin findByAdminNum(String userInfo) {
        System.out.println(adminMapper.findByAdminNum(userInfo));
        Admin admin = adminMapper.findByAdminNum(userInfo);
        return admin;
    }


    @Override
    public void update(Admin admin) {
        adminMapper.update(admin);
    }

    @Override
    public void updateAvatar(String avatar,@RequestHeader(value = "user-info",required = false) String userInfo) {
        adminMapper.updateAvatar(avatar,userInfo);
    }

    @Override
    public void updatePwd(String newPwd, @RequestHeader(value = "user-info",required = false) String userInfo) {
//        Map<String, Object> map = ThreadLocalUtil.get();
//        String id = (String) map.get("id");
        adminMapper.updatePwd(Md5Util.getMD5String(newPwd),userInfo);
    }

    @Override
    public Admin findByUserId(Integer userId) {
        return adminMapper.findByUserId(userId);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)    //要么都成功，要么都失败
    public void addEmployee(Admin admin) {
        adminMapper.addEmployee(admin);

        // 调试：打印userId，确认是否获取到（开发阶段用，上线后删除）
        System.out.println("新增员工的user_id：" + admin.getUserId());

        // 2. 插入user_role表，关联普通管理员角色（role_id=2）
        SysUserRole sysUserRole = new SysUserRole();
        sysUserRole.setUserId(admin.getUserId()); // 注意：需确保admin插入后能获取到自增的user_id
        sysUserRole.setRoleId(2); // 普通管理员的role_id
        sysUserRoleClinet.insertUserRole(sysUserRole);

    }


    @Override
    public PageBean<Admin> paging(Integer pageNum, Integer pageSize, String username) {
        //1.创建PageBean对象

        PageHelper.startPage(pageNum, pageSize);
        List<Admin> adminList = adminMapper.paging(username);
        Page<Admin> pageResult = (Page<Admin>) adminList;

        PageBean<Admin> pb = new PageBean<>();
        pb.setTotal(pageResult.getTotal());
        pb.setItems(pageResult.getResult());

        return pb;
    }


    @Override
    public void deleteAdmin(String username) {
        adminMapper.deleteAdmin(username);
    }


}
