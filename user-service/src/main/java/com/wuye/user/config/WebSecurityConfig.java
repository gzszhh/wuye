package com.wuye.user.config;







import com.wuye.user.utils.JwtAuthenticationFilter;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {

    @Resource(name = "dbUserDetailsManager")
    private UserDetailsService userDetailsService;
    @Resource
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(authorize -> authorize
//                                .requestMatchers("/admin/findByAdminNum").permitAll()
                                .requestMatchers("/user-role/selectPermCodesByUserId",
                                        "/user-role/query/{userId}",
                                        "/user-role/getRoleName",
                                        "/user-role/selectRoleNamesByUserId",
                                        "/user-role/insertUserRole",
                                        "/user-role/register"
                                        ).permitAll()
                                .requestMatchers("/common/login",
                                        "/common/register"
                                        ).permitAll()
                                .requestMatchers("/admin/findByAdminNum",
                                        "/admin/findByUserId").permitAll()
                                .anyRequest().authenticated()

//                        "/user/current"
                )
                // 2. 关键：先移除JWT过滤器（临时），让permitAll规则生效
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .userDetailsService(userDetailsService);

        return http.build();
    }
}