package com.tourism.config;

import com.tourism.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equals(request.getMethod())) return true;

        String path = request.getRequestURI();

        if (path.startsWith("/api/auth/")) return true;

        if ("GET".equals(request.getMethod())) {
            if (path.startsWith("/api/route/") || path.startsWith("/api/category/")
                    || path.startsWith("/api/article/") || path.startsWith("/api/banner/")) {
                return true;
            }
        }

        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            throw new RuntimeException("未登录，请先登录");
        }
        token = token.substring(7);

        try {
            Claims claims = JwtUtil.parse(token);
            if (claims.getExpiration().before(new Date())) {
                throw new RuntimeException("token已过期");
            }
            request.setAttribute("userId", JwtUtil.getUserId(token));
            request.setAttribute("role", JwtUtil.getRole(token));
            return true;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("token无效");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        request.removeAttribute("userId");
        request.removeAttribute("role");
    }
}
