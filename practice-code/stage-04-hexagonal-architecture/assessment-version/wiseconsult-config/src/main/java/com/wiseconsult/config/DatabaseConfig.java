package com.wiseconsult.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 数据库配置类
 * 
 * 配置JPA、数据源和事务管理相关的设置。
 * 作为基础设施层配置的一部分。
 * 
 * 学习要点：
 * 1. JPA配置的最佳实践
 * 2. 事务管理的配置
 * 3. 数据源的配置策略
 * 4. 仓储接口的扫描配置
 * 
 * TODO: 完善数据库配置
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.wiseconsult.infrastructure.persistence")
@EntityScan(basePackages = "com.wiseconsult.infrastructure.persistence.*.entity")
@EnableTransactionManagement
public class DatabaseConfig {
    
    // TODO: 添加数据源配置
    // TODO: 添加JPA配置
    // TODO: 添加事务管理器配置
}