package org.coach.ai_coach_spring.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.coach.ai_coach_spring.security.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // 1. 如果没有Authorization头或者不是以Bearer开头，直接放行（让SecurityConfig决定是否阻拦）
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. 提取Token
        jwt = authHeader.substring(7);
        try {
            username = jwtUtils.extractUsername(jwt);

            // 3. 如果解析到了username，并且当前上下文中没有认证信息
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 此处为了配合架构简化，暂不查数据库，直接信任解析出的合法Token
                if (jwtUtils.validateToken(jwt, username)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            username, null, new ArrayList<>() // 这里先给空权限列表，后续可以扩充RBAC
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    // 强制存入 Security 上下文
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Token解析失败或已过期，记录日志并放行（上下文仍为未认证）
            logger.error("JWT 解析异常或已失效: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}