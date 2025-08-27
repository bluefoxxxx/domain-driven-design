package com.wiseconsult.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 * 
 * 配置Web相关的设置，如CORS、拦截器、消息转换器等。
 * 作为Web适配器层配置的一部分。
 * 
 * 学习要点：
 * 1. Spring MVC配置的要点
 * 2. CORS配置的最佳实践
 * 3. 拦截器和过滤器的配置
 * 4. 消息转换和序列化配置
 * 
 * TODO: 完善Web配置
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    /**
     * TODO: 配置CORS跨域设置
     * 
     * @param registry CORS注册器
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // TODO: 实现CORS配置
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH")
                .allowedHeaders("*")
                .maxAge(3600);
    }
    
    // TODO: 添加拦截器配置
    // TODO: 添加消息转换器配置
    // TODO: 添加异常处理器配置
}