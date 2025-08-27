package com.wiseconsult;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WiseConsult应用主启动类
 * 
 * Spring Boot应用的入口点，负责启动整个应用程序。
 * 使用@SpringBootApplication注解自动配置Spring Boot应用。
 * 
 * 学习要点：
 * 1. Spring Boot应用启动流程
 * 2. 自动配置的工作原理
 * 3. 组件扫描的范围和规则
 * 4. 应用上下文的初始化
 * 
 * TODO: 完善应用启动配置
 */
@SpringBootApplication
public class WiseConsultApplication {
    
    /**
     * 应用程序主入口
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(WiseConsultApplication.class, args);
    }
    
    // TODO: 添加必要的应用启动配置
}