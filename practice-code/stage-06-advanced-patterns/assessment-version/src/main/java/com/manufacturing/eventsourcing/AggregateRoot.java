package com.manufacturing.eventsourcing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 支持事件溯源的聚合根基类
 * 
 * 这个基类提供了事件溯源的核心功能：
 * - 事件的应用和管理
 * - 状态的重建机制
 * - 快照的支持
 * - 版本控制和并发处理
 * 
 * TODO 任务：实现具体的聚合根
 * 需要实现的聚合根：
 * 1. Device - 设备聚合根
 * 2. ProductionOrder - 生产订单聚合根
 * 3. QualityInspection - 质量检验聚合根
 * 
 * 实现要点：
 * 1. 继承此基类
 * 2. 实现handleEvent方法处理具体事件
 * 3. 实现applySnapshot和createSnapshot方法
 * 4. 业务方法通过applyEvent产生事件
 * 5. 确保聚合的业务规则和不变量
 */
public abstract class AggregateRoot {
    
    private String aggregateId;
    private int version = -1;
    private final List<DomainEvent> uncommittedEvents = new ArrayList<>();
    private final List<DomainEvent> appliedEvents = new ArrayList<>();
    
    protected AggregateRoot() {
        // 默认构造函数，用于从事件重建聚合
    }
    
    protected AggregateRoot(String aggregateId) {
        this.aggregateId = aggregateId;
    }
    
    /**
     * 应用事件到聚合
     * 
     * 这个方法会：
     * 1. 调用具体的事件应用方法更新聚合状态
     * 2. 将事件添加到未提交事件列表
     * 3. 更新聚合版本号
     * 
     * @param event 要应用的事件
     */
    protected final void applyEvent(DomainEvent event) {
        applyEvent(event, true);
    }
    
    /**
     * 应用事件到聚合（可选择是否为新事件）
     * 
     * @param event 要应用的事件
     * @param isNewEvent 是否为新产生的事件
     */
    protected final void applyEvent(DomainEvent event, boolean isNewEvent) {
        // 调用具体的事件处理方法
        handleEvent(event);
        
        // 更新聚合状态
        if (this.aggregateId == null) {
            this.aggregateId = event.getAggregateId();
        }
        
        this.version++;
        this.appliedEvents.add(event);
        
        // 如果是新事件，添加到未提交列表
        if (isNewEvent) {
            this.uncommittedEvents.add(event);
        }
    }
    
    /**
     * 子类实现的事件处理方法
     * 
     * TODO：子类必须实现此方法
     * 根据事件类型分发到具体的处理方法
     * 
     * 实现示例：
     * ```java
     * @Override
     * protected void handleEvent(DomainEvent event) {
     *     switch (event.getEventType()) {
     *         case "DeviceRegistered" -> handleDeviceRegistered((DeviceRegisteredEvent) event);
     *         case "DeviceStatusUpdated" -> handleDeviceStatusUpdated((DeviceStatusUpdatedEvent) event);
     *         default -> throw new UnsupportedOperationException("未知事件类型: " + event.getEventType());
     *     }
     * }
     * ```
     * 
     * @param event 要处理的事件
     */
    protected abstract void handleEvent(DomainEvent event);
    
    /**
     * 从事件历史重建聚合
     * 
     * 用于从事件存储加载聚合的完整状态
     * 
     * @param events 事件列表
     */
    public final void loadFromHistory(List<DomainEvent> events) {
        for (DomainEvent event : events) {
            applyEvent(event, false);
        }
    }
    
    /**
     * 从快照重建聚合
     * 
     * TODO：子类可以重写此方法优化快照加载
     * 
     * @param snapshot 快照数据
     */
    public void loadFromSnapshot(AggregateSnapshot snapshot) {
        this.aggregateId = snapshot.getAggregateId();
        this.version = snapshot.getVersion();
        
        // 子类实现具体的快照加载逻辑
        applySnapshot(snapshot);
    }
    
    /**
     * 子类实现的快照应用方法
     * 
     * TODO：子类必须实现此方法
     * 从快照数据恢复聚合的状态字段
     * 
     * @param snapshot 快照数据
     */
    protected abstract void applySnapshot(AggregateSnapshot snapshot);
    
    /**
     * 创建当前聚合的快照
     * 
     * TODO：子类必须实现此方法
     * 将聚合的当前状态序列化为快照
     * 
     * @return 快照对象
     */
    public abstract AggregateSnapshot createSnapshot();
    
    /**
     * 获取未提交的事件
     * 
     * @return 未提交事件的只读列表
     */
    public final List<DomainEvent> getUncommittedEvents() {
        return Collections.unmodifiableList(uncommittedEvents);
    }
    
    /**
     * 标记事件已提交
     * 清空未提交事件列表
     */
    public final void markEventsAsCommitted() {
        uncommittedEvents.clear();
    }
    
    /**
     * 获取所有已应用的事件
     * 
     * @return 已应用事件的只读列表
     */
    public final List<DomainEvent> getAppliedEvents() {
        return Collections.unmodifiableList(appliedEvents);
    }
    
    /**
     * 检查聚合是否有未提交的变更
     * 
     * @return 是否有未提交的变更
     */
    public final boolean hasUncommittedEvents() {
        return !uncommittedEvents.isEmpty();
    }
    
    /**
     * 获取未提交事件的数量
     * 
     * @return 未提交事件数量
     */
    public final int getUncommittedEventCount() {
        return uncommittedEvents.size();
    }
    
    /**
     * 检查聚合是否需要创建快照
     * 
     * TODO：子类可以重写此方法实现自定义策略
     * 默认策略：每50个事件创建一次快照
     * 
     * @return 是否需要创建快照
     */
    public boolean shouldCreateSnapshot() {
        return version > 0 && version % 50 == 0;
    }
    
    // Getter方法
    public String getAggregateId() {
        return aggregateId;
    }
    
    public int getVersion() {
        return version;
    }
    
    /**
     * 获取聚合类型
     * 
     * TODO：子类必须实现此方法
     * 返回聚合的类型标识，用于事件路由和序列化
     * 
     * @return 聚合类型
     */
    public abstract String getAggregateType();
    
    @Override
    public String toString() {
        return String.format("%s{id='%s', version=%d, uncommittedEvents=%d}", 
            getClass().getSimpleName(), aggregateId, version, uncommittedEvents.size());
    }
}