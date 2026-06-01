package com.wuye.api.client;

import com.wuye.api.dto.Result;
import com.wuye.api.dto.SysUserRole;
import feign.RequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@FeignClient(value = "user-service", configuration = FeignInternalConfig.class)
public interface SysUserRoleClinet {

    @GetMapping("/user-role/selectPermCodesByUserId")
    List<String> selectPermCodesByUserId(
            @RequestParam Integer userId
    );


    @PostMapping("/user-role/insertUserRole")
    Boolean insertUserRole(@RequestBody SysUserRole sysUserRole);


    @GetMapping("/user-role/query/{userId}")
    Integer queryUserRoles(@PathVariable Integer userId);


    @GetMapping("/user-role/getRoleName")
    String getRoleName(@RequestParam Integer roleId);


    @GetMapping("/user-role/selectRoleNamesByUserId")
    List<String> selectRoleNamesByUserId(@RequestParam Integer userId);

    @PostMapping("/user-role/register")
    Integer register(@RequestBody SysUserRole sysUserRole);

}


