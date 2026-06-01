package com.wuye.user.utils;





import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
    @Slf4j
    public class JwtAuthenticationFilter extends OncePerRequestFilter {

        @Resource
        private JwtUtil jwtUtil;
        @Resource(name = "dbUserDetailsManager")
        private UserDetailsService userDetailsService;
        @Resource
        private StringRedisTemplate stringRedisTemplate;

        // 核心：定义需要跳过Token校验的URL列表（支持模糊匹配）
        private static final List<String> EXCLUDE_URLS = Arrays.asList(
                "/user-role/selectPermCodesByUserId",
                "/user-role/query/{userId}",
                "/user-role/getRoleName",
                "/user-role/selectRoleNamesByUserId",
                "/user-role/insertUserRole",
                "/user-role/register",
//                "/user/current",
                "/common/login",
                "/common/register",
                "/admin/findByAdminNum", // 登录接口
                "/admin/findByUserId"
        );

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                throws ServletException, IOException {


            // ===== 1. 优先判断是否跳过Token校验（支持/api前缀模糊匹配）=====
            // 2.1 校验Authorization头格式
            String internalCall = request.getHeader("X-Internal-Call");
            if ("true".equals(internalCall)) {
                filterChain.doFilter(request, response);
                return;
            }

            // ===== 2. 再判断是否跳过Token校验（URL放行列表）=====
            String requestURI = request.getRequestURI();
            if (isExcludedUrl(requestURI)) {
                log.info("请求URI: {}", requestURI);
                filterChain.doFilter(request, response);
                return;
            }


            // ===== 2. Token校验核心逻辑 =====
            String authHeader = request.getHeader("Authorization");
            String token = null;
            Long userId = null; // 统一用Long类型（和JwtUtil返回值一致）

            // 2.1 校验Authorization头格式
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                sendUnauthorizedResponse(response, "请携带有效的Token");
                return;
            }

            // 2.2 截取Token并去空格
            token = authHeader.substring(7).trim();
            if (token.isEmpty()) {
                sendUnauthorizedResponse(response, "Token不能为空");
                return;
            }

            // 2.3 解析Token（捕获所有异常，返回401）
            try {
                // 正确解析Token：JwtUtil返回Long型userId（载荷字段是"user"）
                userId = jwtUtil.parseToken(token);
            } catch (Exception e) {
                e.printStackTrace();
                sendUnauthorizedResponse(response, "Token无效或已过期：" + e.getMessage());
                return;
            }

            // 2.4 加载用户信息+重建权限上下文
            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 验证Token是否在Redis中（防止已登出的Token）
                String redisToken = stringRedisTemplate.opsForValue().get(token);
                if (redisToken == null) {
                    sendUnauthorizedResponse(response, "Token已登出，请重新登录");
                    return;
                }

                // 调用UserDetailsService加载用户信息（按用户ID查询）
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(String.valueOf(userId));
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            filterChain.doFilter(request, response);
        }

        // ===== 优化：支持/api前缀的模糊匹配 =====
        private boolean isExcludedUrl(String requestURI) {
            // 移除/api前缀后匹配（适配前端带/api的请求）
            String cleanURI = requestURI.replaceFirst("^/api", "");
            return EXCLUDE_URLS.contains(cleanURI);
        }

        // ===== 新增：统一返回401响应 =====
        private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401状态码
            // 返回统一的错误格式（和前端Result类适配）
            String json = "{\"code\":401,\"msg\":\"" + message + "\",\"data\":null}";
            response.getWriter().write(json);
        }
    }