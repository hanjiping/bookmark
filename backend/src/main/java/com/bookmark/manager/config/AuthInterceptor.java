package com.bookmark.manager.config;

import com.bookmark.manager.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        System.out.println("\n========== AuthInterceptor.preHandle 开始 ==========");
        System.out.println("请求URL: " + request.getRequestURI());
        System.out.println("请求方法: " + request.getMethod());
        
        //  OPTIONS请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            System.out.println("OPTIONS请求，直接放行");
            return true;
        }

        String token = request.getHeader("Authorization");
        System.out.println("Authorization header: " + (token != null ? token.substring(0, Math.min(30, token.length())) + "..." : "null"));
        System.out.println("Authorization header长度: " + (token != null ? token.length() : 0));
        
        if (token == null || token.isEmpty()) {
            System.out.println("错误: 未提供认证令牌");
            sendErrorResponse(response, "未提供认证令牌", HttpStatus.UNAUTHORIZED);
            return false;
        }

        // 移除 "Bearer " 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
            System.out.println("移除Bearer前缀后的token: " + token.substring(0, Math.min(30, token.length())) + "...");
        }

        System.out.println("开始验证token...");
        boolean isValid = jwtUtil.validateToken(token);
        System.out.println("Token验证结果: " + isValid);
        
        if (!isValid) {
            System.out.println("错误: 无效的认证令牌");
            sendErrorResponse(response, "无效的认证令牌", HttpStatus.UNAUTHORIZED);
            return false;
        }

        // 将用户信息存入request属性中，供后续使用
        System.out.println("开始从token中提取用户信息...");
        Long userId = jwtUtil.getUserIdFromToken(token);
        String username = jwtUtil.getUsernameFromToken(token);
        String role = jwtUtil.getRoleFromToken(token);
        
        System.out.println("========== JWT Token解析 ==========");
        System.out.println("用户ID: " + userId);
        System.out.println("用户名: " + username);
        System.out.println("角色: " + role);
        System.out.println("角色长度: " + (role != null ? role.length() : "null"));
        System.out.println("角色是否为ADMIN: " + "ADMIN".equals(role));
        System.out.println("===================================");
        
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("role", role);

        System.out.println("========== AuthInterceptor.preHandle 结束 ==========\n");
        return true;
    }

    private void sendErrorResponse(HttpServletResponse response, String message, HttpStatus status) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + status.value() + ",\"message\":\"" + message + "\"}");
    }
}
