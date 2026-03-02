package com.wuye.usercenter;

import com.wuye.api.config.DefaultFeignConfig;
import com.wuye.usercenter.config.JwtProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients(basePackages = "com.wuye.api.client",defaultConfiguration = DefaultFeignConfig.class)
@MapperScan("com.wuye.usercenter.mapper")
@EnableConfigurationProperties(JwtProperties.class)
@SpringBootApplication
public class UserCenterServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserCenterServiceApplication.class, args);
    }

}
