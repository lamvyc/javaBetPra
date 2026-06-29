package com.admin.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// @Configuration 表示这是配置类，相当于以前的 XML 配置文件
@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 关闭 CSRF（跨站请求伪造防护）
            // 前后端分离项目用 JWT，不需要这个
            .csrf(csrf -> csrf.disable())

            // 不用 Session，每次请求都靠 token 验证
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // 配置哪些接口需要登录，哪些可以直接访问
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                // 管理员专属接口
                .requestMatchers("/api/users/**").hasRole("ADMIN")
                .requestMatchers("/api/approvals/*/approve").hasRole("ADMIN")
                .requestMatchers("/api/approvals/*/reject").hasRole("ADMIN")
                // 其他所有接口登录即可（用户列表由接口内部判断角色）
                .anyRequest().authenticated()
            )

            // 把我们写的 JWT 过滤器加进来，在用户名密码验证之前执行
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 注册密码加密器，项目里用 @Autowired PasswordEncoder 时用的就是这个
    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt 是目前密码存储的标准方案，每次加密结果不同，但验证时能匹配
        return new BCryptPasswordEncoder();
    }
}
