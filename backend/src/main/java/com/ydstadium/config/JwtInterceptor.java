package com.ydstadium.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ydstadium.common.JwtUtils;
import com.ydstadium.common.Result;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT登录拦截器
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();

        if (uri.equals("/api/member") && "POST".equals(request.getMethod())) {
            return true;
        }

        if (uri.contains("/api/member/login")) {
            return true;
        }

        if (uri.startsWith("/api/trial")) {
            return true;
        }

        if ("GET".equals(request.getMethod())) {
            if (uri.startsWith("/api/course") ||
                uri.startsWith("/api/coach") ||
                uri.startsWith("/api/venue") ||
                uri.startsWith("/api/competition") ||
                uri.startsWith("/api/notice") ||
                uri.startsWith("/api/score")) {
                return true;
            }
        }

        String token = request.getHeader("Authorization");
        if (token != null && !token.trim().isEmpty()) {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            if (JwtUtils.validateToken(token)) {
                request.setAttribute("userId", JwtUtils.getUserId(token));
                return true;
            }
        }

        // Token无效
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        Result<Void> result = Result.error(401, "未登录或Token已过期");
        response.getWriter().write(objectMapper.writeValueAsString(result));
        return false;
    }
}
