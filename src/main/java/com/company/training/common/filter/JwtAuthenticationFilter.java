package com.company.training.common.filter;

import com.company.training.common.util.JwtUtil;
import com.company.training.common.util.UserContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 全局 token 校验
 * 只验证 JWT 是否有效并把 userId 写入 request attribute，不校验密码
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String ATTR_USER_ID = "userId";

    private final JwtUtil jwtUtil;

    @Value("${app.auth.enabled:true}")
    private boolean authEnabled;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 线程池复用场景下先清理一次，避免残留上一个请求的用户
        UserContext.clear();
        try {
            if (!authEnabled || isWhitelisted(request)) {
                filterChain.doFilter(request, response);
                return;
            }

            String token = request.getHeader("Authorization");
            if (token == null || token.isBlank()) {
                log.warn("认证失败: {} {} 未携带 token, ip={}",
                        request.getMethod(), request.getRequestURI(), request.getRemoteAddr());
                writeUnauthorized(response, "未提供有效的认证令牌");
                return;
            }

            try {
                Long userId = jwtUtil.parseUserId(token);
                UserContext.setUserId(userId);
                request.setAttribute(ATTR_USER_ID, userId);
                log.debug("认证通过: userId={}, {} {}", userId, request.getMethod(), request.getRequestURI());
                filterChain.doFilter(request, response);
            } catch (Exception e) {
                log.warn("认证失败: {} {} token 无效或过期, ip={}, reason={}",
                        request.getMethod(), request.getRequestURI(), request.getRemoteAddr(), e.getMessage());
                writeUnauthorized(response, "Token无效或已过期");
            }
        } finally {
            UserContext.clear();
        }
    }

    private boolean isWhitelisted(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        return "/".equals(uri)
                || "/api/auth/login".equals(uri)
                || "/api/student/login".equals(uri)
                || "/error".equals(uri)
                || uri.startsWith("/uploads/")
                || uri.startsWith("/v3/api-docs")
                || uri.startsWith("/swagger-ui")
                || "/actuator".equals(uri)
                || uri.startsWith("/actuator/");
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + message + "\",\"data\":null}");
    }
}
