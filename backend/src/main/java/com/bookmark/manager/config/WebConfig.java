package com.bookmark.manager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private AuthInterceptor authInterceptor;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        System.out.println("========== 注册拦截器 ==========");
        System.out.println("拦截器实例: " + authInterceptor);
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")  // 修改为 /**，因为 context-path 已经是 /api
                .excludePathPatterns(
                        "/auth/register",  // 排除路径也去掉 /api 前缀
                        "/auth/login"
                );
        System.out.println("拦截器注册完成");
        System.out.println("拦截路径: /**");
        System.out.println("排除路径: /auth/register, /auth/login");
        System.out.println("================================\n");
    }
}
