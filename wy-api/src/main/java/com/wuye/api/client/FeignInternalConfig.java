package com.wuye.api.client;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignInternalConfig {
    @Bean
    public RequestInterceptor internalCallInterceptor() {
        return template -> {
            // 添加内部调用标识头
            template.header("X-Internal-Call", "true");
            // 可额外添加服务标识，方便排查
            template.header("X-Service-Name", "common-service");
        };
    }
}
