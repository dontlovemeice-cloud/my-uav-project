package com.uav.config;

import com.uav.interceptor.JwtInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//这段代码配置了Spring MVC拦截器。它注册了JwtInterceptor拦截所有请求，但排除登录接口、Swagger文档、Druid监控等无需认证的路径。实现了基于
//JWT的身份验证机制，确保除公开接口外的所有请求都必须携带有效的Token才能访问。
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/login",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/swagger-ui.html",
                        "/druid/**",
                        "/error"
                );
    }
}
