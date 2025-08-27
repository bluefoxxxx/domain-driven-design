package com.wiseconsult.legacy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 遗留系统应用启动类
 * 
 * 这是一个典型的Spring Boot应用启动类，
 * 用于演示传统三层架构的遗留系统。
 * 
 * 遗留系统特点总结：
 * 1. 传统三层架构：Controller -> Service -> DAO
 * 2. 贫血模型：实体只有getter/setter，没有业务逻辑
 * 3. 事务脚本：所有业务逻辑集中在Service层
 * 4. 数据库驱动：以数据表结构为中心设计
 * 5. 紧耦合：各层之间存在大量直接依赖
 * 
 * 主要问题：
 * - 意大利面条代码：复杂的调用链和循环依赖
 * - 神类问题：单个Service类承担过多职责
 * - 重复代码：大量重复的业务逻辑和数据访问代码
 * - 测试困难：缺乏单元测试，集成测试覆盖不足
 * - 维护困难：修改一个小功能可能影响多个地方
 * 
 * 本模块的目的：
 * 1. 展示典型的遗留系统设计问题
 * 2. 为后续的DDD重构提供对比基础
 * 3. 演示渐进式重构的起点
 * 4. 教学如何识别和分析遗留系统问题
 */
@SpringBootApplication
public class LegacySystemApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(LegacySystemApplication.class, args);
        
        System.out.println();
        System.out.println("========================================");
        System.out.println("   遗留系统启动完成 - 传统三层架构演示");
        System.out.println("========================================");
        System.out.println();
        System.out.println("系统特点：");
        System.out.println("1. 传统三层架构：Controller -> Service -> Entity");
        System.out.println("2. 贫血模型：实体只有数据，没有业务逻辑");
        System.out.println("3. 事务脚本：业务逻辑集中在Service层");
        System.out.println("4. 神类设计：单个Service承担过多职责");
        System.out.println();
        System.out.println("主要问题：");
        System.out.println("- 代码复杂度高，维护困难");
        System.out.println("- 业务逻辑分散，缺乏封装");
        System.out.println("- 测试覆盖不足，质量保证困难");
        System.out.println("- 扩展性差，新功能开发成本高");
        System.out.println();
        System.out.println("测试接口：");
        System.out.println("- 创建订单：POST /api/orders");
        System.out.println("- 查询订单：GET /api/orders/{orderId}");
        System.out.println("- 确认支付：PUT /api/orders/{orderId}/payment");
        System.out.println("- 取消订单：PUT /api/orders/{orderId}/cancel");
        System.out.println();
        System.out.println("========================================");
        System.out.println("   准备开始渐进式重构之旅！");
        System.out.println("========================================");
        System.out.println();
    }
}