package com.wuye.gateway.filters;

import com.wuye.share.exception.UnauthorizedException;
import com.wuye.gateway.config.AuthProperties;
import com.wuye.gateway.utils.JwtTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;


import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j // 新增：添加日志注解
public class AuthGlobalFilter implements GlobalFilter , Ordered {

    private final AuthProperties authProperties;
    private final JwtTool jwtTool;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().toString();
        log.info("网关接收到请求：{}，路径：{}", request.getMethod(), path); // 新增：打印请求路径

        // 1. 判断是否放行（白名单）
        if(isExclude(path)){
            log.info("路径 {} 在白名单，直接放行", path); // 新增：打印白名单放行日志
            return chain.filter(exchange);
        }

        // 2. 获取并处理Token
        String token =null;
        List<String> headers = request.getHeaders().get("authorization");
        if(headers != null && !headers.isEmpty()){
            token = headers.get(0);
            log.info("原始Authorization头：{}", token); // 新增：打印原始Token
            if(token.startsWith("Bearer ")){
                token = token.substring(7).trim();
                log.info("去掉Bearer前缀后的Token：{}", token); // 新增：打印处理后的Token
            }
        }

        // 3. 校验Token是否为空
        if(token == null || token.isEmpty()){
            log.error("请求 {} 无Token，返回401", path); // 新增：打印无Token日志
            ServerHttpResponse response =exchange.getResponse();
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return response.setComplete();
        }

        System.out.println("Gateway received token: " + token);

        // 4. 校验并解析Token
        Long userId = null;
        try{
            userId = jwtTool.parseToken(token);
            log.info("Token解析成功，userId：{}", userId); // 新增：打印解析成功日志
        }catch (UnauthorizedException e){
            log.error("Token解析失败：{}，路径：{}", e.getMessage(), path, e); // 新增：打印解析失败日志
            ServerHttpResponse response =exchange.getResponse();
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return response.setComplete();
        }

        // 5. 传递用户信息（注意：你之前的header名是user-info，下游要对应，传下游关键）
        String userInfo = userId.toString();
        ServerWebExchange swe = exchange.mutate()
                .request(builder -> builder.header("user-info", userInfo))
                .build();
        log.info("用户信息已透传，放行请求：{}", path); // 新增：打印放行日志

        // 6. 放行
        return chain.filter(swe);
    }

    private boolean isExclude(String path){
        for(String pathPattern : authProperties.getExcludePaths()){
            if(antPathMatcher.match(pathPattern, path)){
                return true;
            }
        }
        return false;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}

