package com.wiseconsult.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 应用程序配置类
 * 
 * 集中配置应用程序的各种Spring Bean和组件扫描规则。
 * 体现六边形架构中配置层的职责。
 * 
 * 学习要点：
 * 1. Spring配置类的设计原则
 * 2. 组件扫描的配置策略
 * 3. 依赖注入的最佳实践
 * 4. 六边形架构中配置的职责
 * 
 * TODO: 完善应用程序配置
 */
@Configuration
@ComponentScan(basePackages = {
    "com.wiseconsult.domain",
    "com.wiseconsult.application",
    "com.wiseconsult.adapter",
    "com.wiseconsult.infrastructure"
})
public class ApplicationConfig {
    
    // TODO: 添加必要的Bean配置
    
    /**
     * TODO: 配置时钟Bean
     * 
     * 为系统提供统一的时间源，便于测试和时间管理
     * 
     * @return 时钟实例
     */
    // @Bean
    // public Clock clock() {
    //     return Clock.systemDefaultZone();
    // }
    
    /**
     * TODO: 配置事件发布器
     * 
     * 为领域事件发布提供统一的机制
     * 
     * @return 事件发布器
     */
    // @Bean
    // public ApplicationEventPublisher eventPublisher() {
    //     // 实现事件发布器配置
    // }
}