package com.wuye.usercenter.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;


import com.wuye.api.client.SysUserRoleClinet;
import com.wuye.api.dto.SysUserRole;
import com.wuye.usercenter.domain.Admin;
import com.wuye.usercenter.domain.PageBean;
import com.wuye.usercenter.mapper.AdminMapper;
import com.wuye.usercenter.service.AdminService;
import com.wuye.usercenter.utils.HashUtil;
import com.wuye.usercenter.utils.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper,Admin> implements AdminService {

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

//    @Override
//    public void updatePwd(String newPwd, @RequestHeader(value = "user-info",required = false) String userInfo) {
////        Map<String, Object> map = ThreadLocalUtil.get();
////        String id = (String) map.get("id");
//        adminMapper.updatePwd(Md5Util.getMD5String(newPwd),userInfo);
//    }

    @Override
    public void updatePwdAndSalt(Integer userId, String newPwd, String newSalt) {
        adminMapper.updatePwdAndSalt(userId, newPwd, newSalt);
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


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Admin register(Admin admin) {

        System.out.println("注册用户名：" + admin.getUsername());

        // 1. 非空校验
        if (admin == null || admin.getUsername() == null || admin.getPwd() == null) {
            throw new RuntimeException("账号或密码不能为空");
        }

        // ========================
        // ✅ 升级：SHA-256 + 随机盐（替换原来的 MD5）
        // ========================
        try {
            String salt = HashUtil.generateSalt();
            String sha256Pwd = HashUtil.sha256WithSalt(admin.getPwd(), salt);

            // 设置进 admin 对象
            admin.setPwd(sha256Pwd);
            admin.setSalt(salt); // 把盐也存入数据库 ✅
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败");
        }

        // 2. 插入用户
        int number = adminMapper.insert(admin);
        if (number <= 0) {
            throw new RuntimeException("注册失败，用户名可能已存在");
        }

        // 3. 获取刚插入的 userId
        Integer userid = adminMapper.getUserId(admin.getUsername());

        // 4. 分配角色
        SysUserRole sysUserRole = new SysUserRole();
        sysUserRole.setUserId(userid);
        sysUserRole.setRoleId(2);
        Integer roleNumber = sysUserRoleClinet.register(sysUserRole);
        if (roleNumber <= 0) {
            throw new RuntimeException("角色分配失败");
        }

        // 5. 安全返回
        admin.setPwd(null);
        admin.setSalt(null);
        return admin;
    }
}
