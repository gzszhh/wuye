package com.wuye.usercenter.controller;



import com.wuye.usercenter.domain.Admin;
import com.wuye.usercenter.domain.PageBean;
import com.wuye.usercenter.domain.Result;
import com.wuye.usercenter.service.AdminService;
import com.wuye.usercenter.utils.Md5Util;
import com.wuye.usercenter.utils.ThreadLocalUtil;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.URL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@Validated
@RequiredArgsConstructor
public class AdminController {

    @Autowired
    private AdminService adminService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;



    @GetMapping("/findByUserId")
    public Admin findByUserId(@RequestParam Integer userId){
        return  adminService.findByUserId(userId);
    };


    @GetMapping("/findByAdminNum")
    public Admin findByAdminNum(String username){
        return adminService.findByAdminNum(username);
    };



    @PutMapping("/update")
    public Result update(@RequestBody Admin admin){
        adminService.update(admin);
        return Result.success();
    }

    //更新头像
    @PatchMapping("/updateAvatar")
    public Result updateAvatar(@RequestParam @URL String avatar,@RequestHeader(value = "user-info",required = false) String userInfo){
        adminService.updateAvatar(avatar,userInfo);
        return Result.success();
    }


    /**
     * TODO:这里的userinfo不知道行不行
     * @param params
     * @param token
     * @param userInfo
     * @return
     */
    @PatchMapping("/updatePwd")
    public Result updatePwd(@RequestBody Map<String, String> params,@RequestHeader("Authorization") String token, @RequestHeader(value = "user-info",required = false) String userInfo){
        //1.校验参数
        String oldPwd = params.get("old_pwd");
        String newPwd = params.get("new_pwd");
        String rePwd = params.get("re_pwd");

        if(!StringUtils.hasLength(oldPwd) || !StringUtils.hasLength(newPwd) || !StringUtils.hasLength(rePwd)){
            return Result.error("缺少必要的参数");
        }


        Admin loginadmin=adminService.findByAdminNum(userInfo);
        if(!loginadmin.getPwd().equals(Md5Util.getMD5String(oldPwd))){
            return Result.error("原密码填写不正确");
        }

        //newPwd和rePwd是否一样
        if(!rePwd.equals(newPwd)){
            return Result.error("两次填写的新密码不一样");
        }

        //2.调用service完成密码更新

        adminService.updatePwd(newPwd,userInfo);
        //删除redis中对应的token
        ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
        operations.getOperations().delete(token);
        return Result.success();
    }


    //基本信息
    @GetMapping("/adminInfo")
    public Result<Admin> adminInfo(){

        Map<String,Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");

        Admin admin=adminService.findByUserId(userId);
        return Result.success(admin);
    }


    //超级管理员，添加
    @PostMapping("/addEmployee")
//    @PreAuthorize("hasAuthority('ADMIN_ADD')")
    public Result addEmployee(@RequestBody Admin admin){
//        try {
            adminService.addEmployee(admin);
            return Result.success("添加员工成功");
//        } catch (AccessDeniedException e) {
//            // 明确提示“无添加权限”
//            return Result.error("操作失败：您没有添加员工的权限");
//        } catch (RuntimeException e) {
//            return Result.error(e.getMessage());
//        }
    }

    //分页列表
    @GetMapping("/paging")
//    @PreAuthorize("hasAuthority('ADMIN_PAGING')")
    public Result<PageBean<Admin>> paging(Integer pageNum, Integer pageSize, @RequestParam(required = false) String username){
        PageBean<Admin> pd = adminService.paging(pageNum,pageSize,username);
        return Result.success(pd);
    }

    //删除
    @DeleteMapping("/deleteadmin")
//    @PreAuthorize("hasAuthority('ADMIN_DELETE')")
    public Result deleteAdmin(String username){
        adminService.deleteAdmin(username);
        return Result.success();
    }

}
