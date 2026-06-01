package com.wuye.usercenter.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * 通用配置类，声明应用所需的Bean
 */
@Configuration
public class WebConfig {

    /**
     * 声明RestTemplate Bean，供其他组件注入使用
     * @return RestTemplate实例
     */
    @Bean
    public RestTemplate restTemplate() {
        // 可以根据需要配置拦截器、超时时间等
        return new RestTemplate();
    }
}
