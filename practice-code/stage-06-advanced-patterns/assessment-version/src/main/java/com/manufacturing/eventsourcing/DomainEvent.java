package com.manufacturing.eventsourcing;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * 领域事件接口
 * 
 * 领域事件代表业务领域中已发生的重要业务事实，具有以下特征：
 * - 不可变性：事件一旦发生就不能修改
 * - 过去时态：事件名称使用过去时，如"DeviceRegistered"
 * - 完整性：包含重建聚合状态所需的所有信息
 * - 可追溯性：支持完整的审计和追踪
 * 
 * TODO 任务：设计和实现具体的领域事件
 * 需要实现的事件：
 * 1. DeviceRegisteredEvent - 设备注册事件
 * 2. DeviceStatusUpdatedEvent - 设备状态更新事件
 * 3. MaintenanceScheduledEvent - 维护安排事件
 * 4. ProductionOrderCreatedEvent - 生产订单创建事件
 * 5. ProductionStepCompletedEvent - 生产步骤完成事件
 * 
 * 事件设计要点：
 * 1. 包含足够信息用于状态重建
 * 2. 支持事件版本化演进
 * 3. 考虑事件的业务语义
 * 4. 提供必要的元数据信息
 */
public interface DomainEvent {
    
    /**
     * 获取事件唯一标识
     */
    UUID getEventId();
    
    /**
     * 获取聚合根ID
     * 事件所属的聚合根标识
     */
    String getAggregateId();
    
    /**
     * 获取聚合类型
     * 用于事件路由和反序列化
     */
    String getAggregateType();
    
    /**
     * 获取事件类型
     * 用于事件处理器路由，如"DeviceRegistered"
     */
    String getEventType();
    
    /**
     * 获取事件版本
     * 用于事件版本管理和兼容性处理
     */
    int getEventVersion();
    
    /**
     * 获取事件发生时间
     */
    Instant getOccurredAt();
    
    /**
     * 获取事件发起者
     * 可以是用户ID、系统ID等
     */
    String getInitiatedBy();
    
    /**
     * 获取关联ID
     * 用于跨聚合的业务流程追踪
     */
    String getCorrelationId();
    
    /**
     * 获取因果ID
     * 表示导致此事件的原因（如命令ID或其他事件ID）
     */
    String getCausationId();
    
    /**
     * 获取事件序号
     * 在聚合内的序号，用于事件排序
     */
    long getSequenceNumber();
    
    /**
     * 获取事件数据
     * 包含事件的业务数据，用于状态重建
     * 
     * TODO：实现时考虑数据结构的版本化
     */
    Map<String, Object> getEventData();
    
    /**
     * 获取元数据
     * 包含事件的元信息，如IP地址、用户代理等
     */
    Map<String, Object> getMetadata();
    
    /**
     * 检查事件是否为快照事件
     * 快照事件特殊标记，用于优化聚合重建
     */
    default boolean isSnapshot() {
        return false;
    }
    
    /**
     * 获取事件的哈希值
     * 用于事件完整性验证
     */
    default String getEventHash() {
        return String.valueOf(this.hashCode());
    }
    
    /**
     * 检查事件是否可以重放
     * 某些事件可能不适合重放（如发送邮件）
     */
    default boolean isReplayable() {
        return true;
    }
    
    /**
     * 获取事件的业务重要性级别
     * 用于事件处理优先级和存储策略
     */
    default EventImportance getImportance() {
        return EventImportance.NORMAL;
    }
    
    /**
     * 事件重要性枚举
     */
    enum EventImportance {
        CRITICAL,   // 关键业务事件，必须立即处理
        HIGH,       // 高优先级事件
        NORMAL,     // 普通事件
        LOW         // 低优先级事件
    }
}