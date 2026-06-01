package com.wuye.user.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Feign拦截器 - 传递JWT Token
 */
@Configuration
public class FeignJwtConfig {

    // JWT Token的请求头名称（根据你的JwtAuthenticationFilter中的实际名称修改）
    private static final String TOKEN_HEADER = "Authorization"; // 常见值：Authorization、token、jwt-token

    @Bean
    public RequestInterceptor jwtRequestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // 1. 获取当前请求的上下文（从前端传入的请求中拿到JWT Token）
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = attributes.getRequest();
                    // 2. 从请求头中获取JWT Token
                    String jwtToken = request.getHeader(TOKEN_HEADER);
                    // 3. 将Token传递到Feign调用的请求头中
                    if (jwtToken != null && !jwtToken.isEmpty()) {
                        template.header(TOKEN_HEADER, jwtToken);
                    }
                }
            }
        };
    }
}
