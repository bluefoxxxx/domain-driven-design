package com.manufacturing.cqrs.command;

import java.time.Instant;
import java.util.UUID;

/**
 * CQRS模式中的命令接口
 * 
 * 命令代表用户的意图和操作请求，具有以下特征：
 * - 不可变性：命令一旦创建就不能修改
 * - 完整性：包含执行操作所需的所有信息
 * - 可追踪性：具有唯一标识用于审计和幂等性处理
 * 
 * 学习要点：
 * 1. 命令 vs 事件：命令表示意图（可能失败），事件表示已发生的事实
 * 2. 命令验证：在处理器中进行业务规则验证
 * 3. 命令路由：通过命令总线路由到对应的处理器
 */
public interface Command {
    
    /**
     * 获取命令的唯一标识
     * 用于幂等性处理和命令追踪
     */
    UUID getCommandId();
    
    /**
     * 获取命令创建时间
     * 用于审计和超时处理
     */
    Instant getTimestamp();
    
    /**
     * 获取触发命令的用户或系统标识
     * 用于权限验证和审计日志
     */
    String getInitiator();
    
    /**
     * 获取命令的关联ID（如聚合根ID）
     * 用于命令路由和分区策略
     */
    String getCorrelationId();
    
    /**
     * 命令是否需要事务处理
     * 默认为true，某些查询类命令可能不需要
     */
    default boolean requiresTransaction() {
        return true;
    }
    
    /**
     * 获取命令的超时时间（秒）
     * 用于防止长时间运行的命令阻塞系统
     */
    default int getTimeoutSeconds() {
        return 30;
    }
}