package com.wuye.usercenter.controller;



import com.wuye.usercenter.domain.Admin;
import com.wuye.usercenter.domain.PageBean;
import com.wuye.usercenter.domain.Result;
import com.wuye.usercenter.service.AdminService;
import com.wuye.usercenter.utils.HashUtil;
import com.wuye.usercenter.utils.JwtTool;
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
    @Autowired
    private JwtTool jwtTool;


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
     * @param
     * @return
     */
//    @PatchMapping("/updatePwd")
//    public Result updatePwd(@RequestBody Map<String, String> params,@RequestHeader("Authorization") String token, @RequestHeader(value = "user-info",required = false) String userInfo){
//        //1.校验参数
//        String oldPwd = params.get("old_pwd");
//        String newPwd = params.get("new_pwd");
//        String rePwd = params.get("re_pwd");
//
//        if(!StringUtils.hasLength(oldPwd) || !StringUtils.hasLength(newPwd) || !StringUtils.hasLength(rePwd)){
//            return Result.error("缺少必要的参数");
//        }
//
//
//        Admin loginadmin=adminService.findByAdminNum(userInfo);
//        if(!loginadmin.getPwd().equals(Md5Util.getMD5String(oldPwd))){
//            return Result.error("原密码填写不正确");
//        }
//
//        //newPwd和rePwd是否一样
//        if(!rePwd.equals(newPwd)){
//            return Result.error("两次填写的新密码不一样");
//        }
//
//        //2.调用service完成密码更新
//
//        adminService.updatePwd(newPwd,userInfo);
//        //删除redis中对应的token
//        ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
//        operations.getOperations().delete(token);
//        return Result.success();
//    }
    @PatchMapping("/updatePwd")
    public Result updatePwd(
            @RequestBody Map<String, String> params,
            @RequestHeader("Authorization") String token
    ){
        // 1. 校验参数
        String oldPwd = params.get("old_pwd");
        String newPwd = params.get("new_pwd");
        String rePwd = params.get("re_pwd");

        if(!StringUtils.hasLength(oldPwd) || !StringUtils.hasLength(newPwd) || !StringUtils.hasLength(rePwd)){
            return Result.error("缺少必要的参数");
        }

        // ========================
        // ✅ 从 token 解析 userId（完全匹配你的 JwtTool）
        // ========================
        if (token == null || !token.startsWith("Bearer ")) {
            return Result.error("未登录，请先登录");
        }
        String realToken = token.replace("Bearer ", "");
        Long userIdLong = jwtTool.parseToken(realToken);
        Integer userId = userIdLong.intValue();

        // 根据 userId 查询用户
        Admin loginadmin = adminService.findByUserId(userId);
        if(loginadmin == null){
            return Result.error("用户不存在");
        }

        // ===== 密码校验：兼容 MD5 / SHA256 + 盐 =====
        boolean oldPwdCorrect = false;
        String dbPwd = loginadmin.getPwd();
        String dbSalt = loginadmin.getSalt();

        try {
            if (dbSalt == null || dbSalt.isEmpty()) {
                // 老用户：MD5
                oldPwdCorrect = dbPwd.equals(Md5Util.getMD5String(oldPwd));
            } else {
                // 新用户：SHA256 + 盐
                String inputHash = HashUtil.sha256WithSalt(oldPwd, dbSalt);
                oldPwdCorrect = inputHash.equals(dbPwd);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("系统错误");
        }

        if(!oldPwdCorrect){
            return Result.error("原密码填写不正确");
        }

        // 两次新密码是否一致
        if(!rePwd.equals(newPwd)){
            return Result.error("两次填写的新密码不一样");
        }

        // ===== 更新密码：SHA256 + 随机盐 =====
        try {
            String newSalt = HashUtil.generateSalt();
            String newEncryptPwd = HashUtil.sha256WithSalt(newPwd, newSalt);
            adminService.updatePwdAndSalt(userId, newEncryptPwd, newSalt);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("密码更新失败");
        }

        // 删除 redis 中的 token（强制重新登录）
        stringRedisTemplate.delete(realToken);

        return Result.success("修改密码成功，请重新登录");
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
