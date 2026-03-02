package com.wuye.api.client;


import com.wuye.api.dto.Admin;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "user-center-service")
public interface AdminClient {

    AdminClient a = new AdminClient() {
        @Override
        public Admin findByAdminNum(String username) {
            return null;
        }

        @Override
        public Admin findByUserId(Integer userId) {
            return null;
        }
    };

    // 关键：给请求头参数设置默认值，且标记为非必须
    @GetMapping("/admin/findByAdminNum")
    Admin findByAdminNum(@RequestParam("username") String username);

    @GetMapping("/admin/findByUserId")
    Admin findByUserId(@RequestParam Integer userId);

}
