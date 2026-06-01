package com.wuye.usercenter.controller;

import cn.hutool.core.util.RandomUtil;
import com.wuye.api.client.AdminClient;
import com.wuye.api.client.SysUserRoleClinet;

import com.wuye.usercenter.domain.Admin;
import com.wuye.api.dto.Common;
import com.wuye.api.dto.Result;

import com.wuye.usercenter.config.JwtProperties;
import com.wuye.usercenter.domain.LoginFormDTO;
import com.wuye.usercenter.mapper.AdminMapper;
import com.wuye.usercenter.service.AdminService;
import com.wuye.usercenter.utils.HashUtil;
import com.wuye.usercenter.utils.JwtTool;
import com.wuye.usercenter.utils.Md5Util;
import com.wuye.usercenter.utils.RegexUtils;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.wuye.usercenter.utils.RedisConstants.LOGIN_CODE_KEY;
import static com.wuye.usercenter.utils.RedisConstants.LOGIN_CODE_TTL;


@Slf4j
@RestController
@RequestMapping("/common")
@RequiredArgsConstructor
public class CommonController {


    private final SysUserRoleClinet sysUserRoleClinet;


    private final AdminClient adminClient;


    private final JwtProperties jwtProperties;


    private final JwtTool jwtTool;


    private final StringRedisTemplate stringRedisTemplate;

    @Autowired
    private AdminService adminService;


    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public Object login(Common common) {
        System.out.println("登录请求参数：" + common);

        // 1. 参数校验
        if (common == null || common.getUsername() == null || common.getPwd() == null) {
            return Result.error("登录参数缺失");
        }

        // 2. 查询用户
        com.wuye.api.dto.Admin loginAdmin = adminClient.findByAdminNum(common.getUsername());
        if (loginAdmin == null) {
            return Result.error("用户名错误");
        }

//

        boolean passwordMatch = false;
        String dbPwd = loginAdmin.getPwd();
        String dbSalt = loginAdmin.getSalt();

        try {
            // ==============================================
            // 兼容逻辑：自动识别 MD5 / SHA256
            // ==============================================
            if (dbSalt == null || dbSalt.isEmpty()) {
                // 老用户：MD5 验证
                String inputMd5 = Md5Util.getMD5String(common.getPwd());
                passwordMatch = dbPwd.equals(inputMd5);
            } else {
                // 新用户/已修改密码：SHA256 + 盐 验证
                String inputSha256 = HashUtil.sha256WithSalt(common.getPwd(), dbSalt);
                passwordMatch = dbPwd.equals(inputSha256);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("系统错误");
        }

        if (!passwordMatch) {
            return Result.error("密码错误");
        }


        // 4. 查询角色信息（核心：添加ROLE_前缀）
        Integer roleId = sysUserRoleClinet.queryUserRoles(loginAdmin.getUserId());
        String roleName = sysUserRoleClinet.getRoleName(roleId);

        // 强制添加ROLE_前缀（兼容Spring Security）
        String finalRoleName = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName.toUpperCase();
        loginAdmin.setRoleId(roleId);
        loginAdmin.setRoleName(finalRoleName); // 存储带前缀的角色名

        // 5. 生成Token（使用修复后的JwtUtil）
        Duration ttl = jwtProperties.getTokenTTL(); // 获取 Duration 对象（例如 PT30M 表示 30 分钟）
        long ttlSeconds = ttl.getSeconds();
        String token = jwtTool.createToken(loginAdmin.getUserId().longValue(), ttl);

        // ========== 关键修改：Token作为Key，用户ID作为Value ==========
        stringRedisTemplate.opsForValue()
                .set(token, String.valueOf(loginAdmin.getUserId()), ttl.getSeconds(), TimeUnit.SECONDS);
        // （可选）保留原Key，方便根据用户ID查Token（登出时用）
        stringRedisTemplate.opsForValue()
                .set("USER_TOKEN:" + loginAdmin.getUserId(), token, ttl.getSeconds(), TimeUnit.SECONDS);

        loginAdmin.setPwd(null);

        // 7. 构造返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("token", token);
        resultMap.put("userInfo", loginAdmin);

        // 10. 打印日志（调试用）
        System.out.println("登录成功，用户：" + loginAdmin.getUsername() + "，角色：" + finalRoleName);
        System.out.println("生成 Token：" + token.substring(0, 20) + "...（完整长度：" + token.length() + "）");

        return Result.success(resultMap);
    }


    //            String token = jwtTool.createToken(Long.valueOf(loginAdmin.getUserId()), jwtProperties.getTokenTTL());
//            System.out.println("这里token:"+token);
//            把token存储到redis中
//            ValueOperations<String, String> operations=stringRedisTemplate.opsForValue();
//            operations.set(token,token,1, TimeUnit.HOURS);
//            return Result.success(token);


    /**
     * 发送手机验证码
     */
    @PostMapping("code")
    public Result sendCode(@RequestParam("phone") String phone) {
        // 发送短信验证码并保存验证码

//        String phonenumber = String.valueOf(adminClient.sendCode(phone));


//        // 1.校验手机号
//        if (phonenumber == null) {
//            // 2.如果不符合，返回错误信息
//            return Result.error("请先注册");
//        }
        // 3.符合，生成验证码
        String code = RandomUtil.randomNumbers(6);

        // 4.保存验证码到 session
        stringRedisTemplate.opsForValue().set(LOGIN_CODE_KEY + phone, code, LOGIN_CODE_TTL, TimeUnit.MINUTES);

        System.out.println(code);
        // 5.发送验证码
        log.debug("发送短信验证码成功，验证码：{}", code);
        // 返回ok
        return Result.success("发送成功");
    }



    @PostMapping("/verify") // 或 @GetMapping，根据前端请求方式选择,登录到忘记密码
    public Result verifyCode(
            @RequestBody LoginFormDTO loginForm, HttpSession session) {

        //1.校验参数
        String newPwd = loginForm.getNewPwd();;


        if(!StringUtils.hasLength(newPwd)){
            return Result.error("缺少必要的参数");
        }

        // 1.校验手机号
        String phone = loginForm.getPhone();


        if (RegexUtils.isPhoneInvalid(phone)) {
            // 2.如果不符合，返回错误信息
            return Result.error("手机号格式错误！");
        }
        // 3.从redis获取验证码并校验
        String cacheCode = stringRedisTemplate.opsForValue().get(LOGIN_CODE_KEY + phone);
        String code = loginForm.getCode();
        if (cacheCode == null || !cacheCode.equals(code)) {
            // 不一致，报错
            return Result.error("验证码错误");
        }

//        //2.调用service完成密码更新
//        ownerClient.forgetPwd(newPwd,phone);

        return Result.success();
    }


    //注册
    @PostMapping("/register")
    public Result register(@RequestBody Admin admin){
        adminService.register(admin);
        return Result.success("注册成功");
    }



}
