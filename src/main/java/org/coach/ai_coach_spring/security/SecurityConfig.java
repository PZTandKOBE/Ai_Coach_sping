package org.coach.ai_coach_spring.security;

import org.coach.ai_coach_spring.security.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 因为我们采用了前后端分离的无状态 Token 机制
                .csrf(AbstractHttpConfigurer::disable)
                // 禁用默认的 Session 状态
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 配置路由权限拦截规则
                .authorizeHttpRequests(auth -> auth
                        // 放行登录相关的认证接口和健康检查探针
                        .requestMatchers("/api/v1/auth/**",
                                "/health",
                                "/v3/api-docs/**",      // OpenAPI 接口描述 (JSON)
                                "/swagger-ui/**",       // Swagger UI 界面
                                "/swagger-ui.html").permitAll()
                        // 其他所有请求都必须携带有效 Token
                        .anyRequest().authenticated()
                )
                // 将我们刚才写好的 JWT 拦截器插在默认的密码拦截器之前
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}