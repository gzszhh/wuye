package com.wuye.api.client;

// 新建Feign拦截器配置类（common-service中）
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {
    @Bean
    public RequestInterceptor internalRequestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // 给所有Feign调用添加内部请求头
                template.header("X-Internal-Request", "true");
            }
        };
    }
}
