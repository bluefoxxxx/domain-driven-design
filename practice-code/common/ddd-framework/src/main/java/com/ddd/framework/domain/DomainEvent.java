package com.ddd.framework.domain;

import java.time.Instant;

/**
 * 领域事件标记接口
 * 
 * 核心概念：
 * - 领域事件表示领域中发生的有业务意义的事情
 * - 事件是过去发生的事实，一旦发生就不可更改
 * - 事件用于解耦聚合之间的交互，实现最终一致性
 * - 事件是实现CQRS和事件溯源模式的基础
 * 
 * 设计原则：
 * 1. 不变性：事件一旦创建就不可修改
 * 2. 过去时命名：使用过去时态命名（如BookBorrowedEvent）
 * 3. 包含必要信息：包含处理事件所需的所有数据
 * 4. 版本化：考虑事件结构的版本演进
 * 
 * 事件类型：
 * - 聚合内事件：聚合状态变化产生的事件
 * - 集成事件：跨限界上下文的集成事件
 * - 系统事件：基础设施层产生的技术事件
 * 
 * 使用场景：
 * - 聚合间通信：通过事件实现松耦合
 * - 最终一致性：异步处理保证数据一致性
 * - 审计日志：记录重要业务操作
 * - 业务流程：触发下游业务处理
 * 
 * 实现示例：
 * <pre>
 * public record ProjectAssignedEvent(
 *     ProjectId projectId,
 *     ConsultantId consultantId,
 *     Instant assignedAt,
 *     LocalDate estimatedCompletion
 * ) implements DomainEvent {
 *     
 *     public static ProjectAssignedEvent create(ProjectId projectId, ConsultantId consultantId) {
 *         return new ProjectAssignedEvent(
 *             projectId,
 *             consultantId, 
 *             Instant.now(),
 *             LocalDate.now().plusMonths(3)
 *         );
 *     }
 * }
 * </pre>
 */
public interface DomainEvent {
    
    /**
     * 获取事件发生的时间
     * 
     * 说明：
     * - 记录事件发生的准确时间戳
     * - 用于事件排序、审计追踪、时间窗口查询等
     * - 建议使用Instant类型记录UTC时间
     * 
     * @return 事件发生的时间戳
     */
    default Instant occurredAt() {
        return Instant.now();
    }
    
    /**
     * 获取事件的聚合标识
     * 
     * 说明：
     * - 标识产生此事件的聚合实例
     * - 用于事件存储的分区键
     * - 便于查询特定聚合的事件历史
     * 
     * @return 聚合标识，如果事件不属于特定聚合可返回null
     */
    default Identifier getAggregateId() {
        return null;
    }
    
    /**
     * 获取事件版本号
     * 
     * 说明：
     * - 用于事件结构的版本管理
     * - 支持事件模式的演进和向后兼容
     * - 在事件溯源系统中特别重要
     * 
     * @return 事件版本号，默认为1
     */
    default int getVersion() {
        return 1;
    }
    
    /**
     * 获取事件类型名称
     * 
     * 说明：
     * - 用于事件的序列化和反序列化
     * - 便于事件路由和处理器匹配
     * - 通常使用类的简单名称
     * 
     * @return 事件类型名称
     */
    default String getEventType() {
        return this.getClass().getSimpleName();
    }
}