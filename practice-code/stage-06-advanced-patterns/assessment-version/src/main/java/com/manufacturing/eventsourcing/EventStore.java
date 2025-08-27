package com.manufacturing.eventsourcing;

import java.util.List;
import java.util.Optional;

/**
 * 事件存储接口
 * 
 * 事件存储是Event Sourcing架构的核心组件，负责：
 * - 事件的持久化存储
 * - 聚合状态的重建支持
 * - 全局事件流的提供
 * - 快照机制的支持
 * 
 * TODO 任务：实现PostgreSQL事件存储
 * 位置：com.manufacturing.eventsourcing.impl.PostgreSQLEventStore
 * 
 * 实现要点：
 * 1. 事件只能追加，不能修改或删除
 * 2. 使用乐观锁处理并发冲突
 * 3. 支持高性能的事件查询
 * 4. 集成快照机制优化性能
 * 5. 提供全局有序的事件流
 * 
 * 数据库表设计：
 * ```sql
 * CREATE TABLE event_store (
 *     id BIGSERIAL PRIMARY KEY,
 *     aggregate_id VARCHAR(255) NOT NULL,
 *     event_type VARCHAR(255) NOT NULL,
 *     event_data JSONB NOT NULL,
 *     event_version INTEGER NOT NULL,
 *     global_position BIGINT NOT NULL,
 *     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 *     UNIQUE(aggregate_id, event_version)
 * );
 * ```
 */
public interface EventStore {
    
    /**
     * 保存聚合事件
     * 
     * TODO：实现事件保存逻辑
     * 关键实现点：
     * 1. 检查乐观锁版本号
     * 2. 批量插入事件提升性能
     * 3. 更新聚合版本表
     * 4. 处理并发冲突异常
     * 
     * @param aggregateId 聚合根ID
     * @param events 事件列表
     * @param expectedVersion 期望的聚合版本号（乐观锁）
     * @throws ConcurrencyException 并发冲突异常
     * @throws EventStoreException 事件存储异常
     */
    void saveEvents(String aggregateId, List<DomainEvent> events, int expectedVersion);
    
    /**
     * 获取聚合的所有事件
     * 
     * TODO：实现事件查询
     * - 按版本号排序返回
     * - 支持大量事件的分页加载
     * - 考虑查询性能优化
     * 
     * @param aggregateId 聚合根ID
     * @return 按版本排序的事件列表
     */
    List<DomainEvent> getEventsForAggregate(String aggregateId);
    
    /**
     * 获取聚合的事件（指定版本范围）
     * 
     * TODO：实现范围查询
     * 用于快照后的增量事件加载
     * 
     * @param aggregateId 聚合根ID
     * @param fromVersion 起始版本（包含）
     * @param toVersion 结束版本（包含），-1表示最新版本
     * @return 指定版本范围的事件列表
     */
    List<DomainEvent> getEventsForAggregate(String aggregateId, int fromVersion, int toVersion);
    
    /**
     * 获取全局事件流
     * 
     * TODO：实现全局事件流查询
     * 用途：
     * - 事件投影到读模型
     * - 系统间事件集成
     * - 事件重放和审计
     * 
     * @param fromPosition 起始位置
     * @param maxCount 最大事件数量
     * @return 事件流
     */
    EventStream getEventStream(long fromPosition, int maxCount);
    
    /**
     * 获取全局事件流（按时间范围）
     * 
     * TODO：实现时间范围查询
     * 用于特定时间段的事件分析
     * 
     * @param fromTimestamp 起始时间戳
     * @param toTimestamp 结束时间戳
     * @return 事件流
     */
    EventStream getEventStreamByTime(long fromTimestamp, long toTimestamp);
    
    /**
     * 保存聚合快照
     * 
     * TODO：实现快照存储
     * - 序列化聚合状态
     * - 与对应版本关联
     * - 支持快照的查询和清理
     * 
     * @param aggregateId 聚合根ID
     * @param snapshot 快照数据
     * @param version 快照对应的版本号
     */
    void saveSnapshot(String aggregateId, AggregateSnapshot snapshot, int version);
    
    /**
     * 获取最新快照
     * 
     * TODO：实现快照查询
     * 用于优化聚合加载性能
     * 
     * @param aggregateId 聚合根ID
     * @return 快照（如果存在）
     */
    Optional<AggregateSnapshot> getLatestSnapshot(String aggregateId);
    
    /**
     * 获取指定版本的快照
     * 
     * @param aggregateId 聚合根ID
     * @param version 版本号
     * @return 快照（如果存在）
     */
    Optional<AggregateSnapshot> getSnapshotByVersion(String aggregateId, int version);
    
    /**
     * 删除旧快照
     * 保留最新的N个快照，删除更旧的快照以节省存储空间
     * 
     * TODO：实现快照清理策略
     * 
     * @param aggregateId 聚合根ID
     * @param keepCount 保留的快照数量
     */
    void cleanupOldSnapshots(String aggregateId, int keepCount);
    
    /**
     * 获取聚合的当前版本号
     * 
     * @param aggregateId 聚合根ID
     * @return 当前版本号，如果聚合不存在返回-1
     */
    int getCurrentVersion(String aggregateId);
    
    /**
     * 检查聚合是否存在
     * 
     * @param aggregateId 聚合根ID
     * @return 是否存在
     */
    boolean aggregateExists(String aggregateId);
    
    /**
     * 获取事件存储统计信息
     * 
     * TODO：实现统计信息收集
     * 包括：总事件数、聚合数、平均事件数等
     * 
     * @return 统计信息
     */
    EventStoreStats getStats();
}

/**
 * 事件流数据结构
 */
class EventStream {
    private final List<EventStreamItem> events;
    private final long nextPosition;
    
    public EventStream(List<EventStreamItem> events, long nextPosition) {
        this.events = events;
        this.nextPosition = nextPosition;
    }
    
    public List<EventStreamItem> getEvents() { return events; }
    public long getNextPosition() { return nextPosition; }
    public boolean hasMoreEvents() { return !events.isEmpty(); }
}

/**
 * 事件流项
 */
class EventStreamItem {
    private final String aggregateId;
    private final DomainEvent event;
    private final long position;
    private final java.time.Instant createdAt;
    
    public EventStreamItem(String aggregateId, DomainEvent event, long position, java.time.Instant createdAt) {
        this.aggregateId = aggregateId;
        this.event = event;
        this.position = position;
        this.createdAt = createdAt;
    }
    
    // Getters
    public String getAggregateId() { return aggregateId; }
    public DomainEvent getEvent() { return event; }
    public long getPosition() { return position; }
    public java.time.Instant getCreatedAt() { return createdAt; }
}

/**
 * 聚合快照接口
 */
interface AggregateSnapshot {
    String getAggregateId();
    String getAggregateType();
    int getVersion();
    java.time.Instant getCreatedAt();
    Object getSnapshotData();
}

/**
 * 事件存储统计信息
 */
class EventStoreStats {
    private final long totalEvents;
    private final long totalAggregates;
    private final double averageEventsPerAggregate;
    private final long totalSnapshots;
    
    public EventStoreStats(long totalEvents, long totalAggregates, 
                          double averageEventsPerAggregate, long totalSnapshots) {
        this.totalEvents = totalEvents;
        this.totalAggregates = totalAggregates;
        this.averageEventsPerAggregate = averageEventsPerAggregate;
        this.totalSnapshots = totalSnapshots;
    }
    
    // Getters
    public long getTotalEvents() { return totalEvents; }
    public long getTotalAggregates() { return totalAggregates; }
    public double getAverageEventsPerAggregate() { return averageEventsPerAggregate; }
    public long getTotalSnapshots() { return totalSnapshots; }
}