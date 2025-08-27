package com.manufacturing.eventsourcing.impl;

import com.manufacturing.eventsourcing.DomainEvent;
import com.manufacturing.eventsourcing.EventStore;
import com.manufacturing.eventsourcing.EventStreamNotFoundException;
import com.manufacturing.eventsourcing.ConcurrencyException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * PostgreSQL事件存储实现
 * 
 * TODO: 学生需要完成的实现内容：
 * 1. 完善事件序列化和反序列化机制
 * 2. 实现乐观锁并发控制
 * 3. 完善事件版本管理和演进策略
 * 4. 实现事件流的快照机制
 * 5. 完成事件存储的性能优化
 * 
 * Event Sourcing核心概念：
 * - 事件不可变：事件一旦存储就不能修改
 * - 顺序保证：同一聚合的事件严格按顺序存储
 * - 并发控制：使用乐观锁防止并发冲突
 * - 完整审计：保存所有状态变更的完整历史
 */
@Repository
@Transactional
public class PostgreSQLEventStore implements EventStore {
    
    private static final Logger log = LoggerFactory.getLogger(PostgreSQLEventStore.class);
    
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final EventSerializer eventSerializer;
    
    // SQL查询语句
    private static final String INSERT_EVENT_SQL = """
        INSERT INTO event_store (
            aggregate_id, aggregate_type, event_type, event_data, 
            event_version, aggregate_version, event_timestamp, correlation_id, causation_id
        ) VALUES (?, ?, ?, ?::jsonb, ?, ?, ?, ?, ?)
        """;
    
    private static final String SELECT_EVENTS_SQL = """
        SELECT aggregate_id, aggregate_type, event_type, event_data, 
               event_version, aggregate_version, event_timestamp, correlation_id, causation_id
        FROM event_store 
        WHERE aggregate_id = ? 
        ORDER BY aggregate_version ASC
        """;
    
    private static final String SELECT_EVENTS_FROM_VERSION_SQL = """
        SELECT aggregate_id, aggregate_type, event_type, event_data, 
               event_version, aggregate_version, event_timestamp, correlation_id, causation_id
        FROM event_store 
        WHERE aggregate_id = ? AND aggregate_version >= ?
        ORDER BY aggregate_version ASC
        """;
    
    private static final String GET_CURRENT_VERSION_SQL = """
        SELECT COALESCE(MAX(aggregate_version), 0) 
        FROM event_store 
        WHERE aggregate_id = ?
        """;
    
    public PostgreSQLEventStore(JdbcTemplate jdbcTemplate, 
                               ObjectMapper objectMapper,
                               EventSerializer eventSerializer) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
        this.eventSerializer = eventSerializer;
    }
    
    /**
     * TODO: 学生实现 - 保存单个事件
     * 
     * 实现要点：
     * 1. 验证事件的有效性
     * 2. 序列化事件数据
     * 3. 检查并发版本冲突
     * 4. 原子性保存事件
     * 5. 更新聚合版本号
     */
    @Override
    public void saveEvent(String aggregateId, DomainEvent event) {
        log.debug("保存事件，聚合ID：{}，事件类型：{}", aggregateId, event.getClass().getSimpleName());
        
        try {
            // TODO: 学生实现 - 获取当前聚合版本
            int currentVersion = getCurrentVersion(aggregateId);
            int newVersion = currentVersion + 1;
            
            // TODO: 学生实现 - 验证事件
            validateEvent(aggregateId, event);
            
            // TODO: 学生实现 - 序列化事件数据
            String eventData = eventSerializer.serialize(event);
            
            // TODO: 学生实现 - 保存事件到数据库
            int rowsAffected = jdbcTemplate.update(
                INSERT_EVENT_SQL,
                aggregateId,
                event.getAggregateType(),
                event.getClass().getSimpleName(),
                eventData,
                event.getEventVersion(),
                newVersion,
                event.getOccurredOn(),
                event.getCorrelationId(),
                event.getCausationId()
            );
            
            if (rowsAffected != 1) {
                throw new RuntimeException("事件保存失败，影响行数：" + rowsAffected);
            }
            
            log.debug("事件保存成功，聚合ID：{}，新版本：{}", aggregateId, newVersion);
            
        } catch (OptimisticLockingFailureException e) {
            log.warn("并发冲突，聚合ID：{}", aggregateId);
            throw new ConcurrencyException("聚合版本冲突", e);
        } catch (Exception e) {
            log.error("保存事件失败，聚合ID：" + aggregateId, e);
            throw new RuntimeException("事件保存失败", e);
        }
    }
    
    /**
     * TODO: 学生实现 - 批量保存事件
     * 
     * 实现要点：
     * 1. 事务性批量保存
     * 2. 版本号连续性检查
     * 3. 批量序列化优化
     * 4. 批量插入性能优化
     */
    @Override
    public void saveEvents(String aggregateId, List<DomainEvent> events) {
        log.debug("批量保存事件，聚合ID：{}，事件数量：{}", aggregateId, events.size());
        
        if (events.isEmpty()) {
            return;
        }
        
        try {
            // TODO: 学生实现 - 获取当前版本并检查连续性
            int currentVersion = getCurrentVersion(aggregateId);
            
            // TODO: 学生实现 - 验证事件序列
            validateEventSequence(aggregateId, events);
            
            // TODO: 学生实现 - 批量保存事件
            for (int i = 0; i < events.size(); i++) {
                DomainEvent event = events.get(i);
                int newVersion = currentVersion + i + 1;
                
                String eventData = eventSerializer.serialize(event);
                
                jdbcTemplate.update(
                    INSERT_EVENT_SQL,
                    aggregateId,
                    event.getAggregateType(),
                    event.getClass().getSimpleName(),
                    eventData,
                    event.getEventVersion(),
                    newVersion,
                    event.getOccurredOn(),
                    event.getCorrelationId(),
                    event.getCausationId()
                );
            }
            
            log.debug("批量事件保存成功，聚合ID：{}，新版本：{}", aggregateId, currentVersion + events.size());
            
        } catch (Exception e) {
            log.error("批量保存事件失败，聚合ID：" + aggregateId, e);
            throw new RuntimeException("批量事件保存失败", e);
        }
    }
    
    /**
     * TODO: 学生实现 - 获取聚合的所有事件
     * 
     * 实现要点：
     * 1. 按版本顺序查询事件
     * 2. 反序列化事件数据
     * 3. 处理事件版本演进
     * 4. 优化大量事件的查询性能
     */
    @Override
    public List<DomainEvent> getEvents(String aggregateId) {
        log.debug("获取聚合事件，聚合ID：{}", aggregateId);
        
        try {
            List<DomainEvent> events = jdbcTemplate.query(
                SELECT_EVENTS_SQL,
                new Object[]{aggregateId},
                new EventRowMapper()
            );
            
            if (events.isEmpty()) {
                throw new EventStreamNotFoundException("未找到聚合事件流：" + aggregateId);
            }
            
            log.debug("获取事件成功，聚合ID：{}，事件数量：{}", aggregateId, events.size());
            return events;
            
        } catch (EventStreamNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取聚合事件失败，聚合ID：" + aggregateId, e);
            throw new RuntimeException("获取事件失败", e);
        }
    }
    
    /**
     * TODO: 学生实现 - 获取指定版本之后的事件
     * 
     * 实现要点：
     * 1. 版本范围查询优化
     * 2. 增量事件加载
     * 3. 支持事件流的部分重建
     */
    @Override
    public List<DomainEvent> getEventsFromVersion(String aggregateId, int fromVersion) {
        log.debug("获取聚合事件（从版本{}），聚合ID：{}", fromVersion, aggregateId);
        
        try {
            List<DomainEvent> events = jdbcTemplate.query(
                SELECT_EVENTS_FROM_VERSION_SQL,
                new Object[]{aggregateId, fromVersion},
                new EventRowMapper()
            );
            
            log.debug("获取增量事件成功，聚合ID：{}，事件数量：{}", aggregateId, events.size());
            return events;
            
        } catch (Exception e) {
            log.error("获取增量事件失败，聚合ID：" + aggregateId, e);
            throw new RuntimeException("获取增量事件失败", e);
        }
    }
    
    /**
     * TODO: 学生实现 - 获取当前聚合版本
     */
    @Override
    public int getCurrentVersion(String aggregateId) {
        try {
            Integer version = jdbcTemplate.queryForObject(
                GET_CURRENT_VERSION_SQL,
                new Object[]{aggregateId},
                Integer.class
            );
            
            return version != null ? version : 0;
            
        } catch (Exception e) {
            log.error("获取聚合版本失败，聚合ID：" + aggregateId, e);
            return 0;
        }
    }
    
    /**
     * TODO: 学生实现 - 检查聚合是否存在
     */
    @Override
    public boolean exists(String aggregateId) {
        try {
            int version = getCurrentVersion(aggregateId);
            return version > 0;
        } catch (Exception e) {
            log.error("检查聚合存在性失败，聚合ID：" + aggregateId, e);
            return false;
        }
    }
    
    /**
     * TODO: 学生实现 - 保存快照
     * 
     * 实现要点：
     * 1. 快照数据序列化
     * 2. 快照版本管理
     * 3. 快照压缩和清理策略
     * 4. 快照一致性保证
     */
    public void saveSnapshot(String aggregateId, Object aggregateSnapshot, int version) {
        log.debug("保存快照，聚合ID：{}，版本：{}", aggregateId, version);
        
        try {
            // TODO: 学生实现快照保存逻辑
            String snapshotData = objectMapper.writeValueAsString(aggregateSnapshot);
            
            String sql = """
                INSERT INTO aggregate_snapshots (aggregate_id, aggregate_type, snapshot_data, version, created_at)
                VALUES (?, ?, ?::jsonb, ?, ?)
                ON CONFLICT (aggregate_id) 
                DO UPDATE SET 
                    snapshot_data = EXCLUDED.snapshot_data,
                    version = EXCLUDED.version,
                    created_at = EXCLUDED.created_at
                """;
            
            jdbcTemplate.update(sql, 
                aggregateId,
                aggregateSnapshot.getClass().getSimpleName(),
                snapshotData,
                version,
                LocalDateTime.now()
            );
            
            log.debug("快照保存成功，聚合ID：{}", aggregateId);
            
        } catch (Exception e) {
            log.error("保存快照失败，聚合ID：" + aggregateId, e);
            throw new RuntimeException("快照保存失败", e);
        }
    }
    
    /**
     * TODO: 学生实现 - 获取快照
     */
    @SuppressWarnings("unchecked")
    public <T> Optional<SnapshotData<T>> getSnapshot(String aggregateId, Class<T> aggregateType) {
        log.debug("获取快照，聚合ID：{}", aggregateId);
        
        try {
            String sql = """
                SELECT snapshot_data, version, created_at 
                FROM aggregate_snapshots 
                WHERE aggregate_id = ?
                """;
            
            List<SnapshotData<T>> snapshots = jdbcTemplate.query(sql, 
                new Object[]{aggregateId},
                (rs, rowNum) -> {
                    try {
                        String snapshotJson = rs.getString("snapshot_data");
                        T snapshot = objectMapper.readValue(snapshotJson, aggregateType);
                        int version = rs.getInt("version");
                        LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
                        
                        return new SnapshotData<>(snapshot, version, createdAt);
                    } catch (Exception e) {
                        log.error("反序列化快照失败", e);
                        return null;
                    }
                });
            
            if (snapshots.isEmpty() || snapshots.get(0) == null) {
                return Optional.empty();
            }
            
            log.debug("获取快照成功，聚合ID：{}，快照版本：{}", aggregateId, snapshots.get(0).getVersion());
            return Optional.of(snapshots.get(0));
            
        } catch (Exception e) {
            log.error("获取快照失败，聚合ID：" + aggregateId, e);
            return Optional.empty();
        }
    }
    
    // ============================================
    // 私有辅助方法
    // ============================================
    
    /**
     * TODO: 学生实现 - 验证单个事件
     */
    private void validateEvent(String aggregateId, DomainEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("事件不能为空");
        }
        
        if (aggregateId == null || aggregateId.trim().isEmpty()) {
            throw new IllegalArgumentException("聚合ID不能为空");
        }
        
        // TODO: 学生实现更多验证逻辑
        // 例如：事件版本验证、事件数据完整性检查等
    }
    
    /**
     * TODO: 学生实现 - 验证事件序列
     */
    private void validateEventSequence(String aggregateId, List<DomainEvent> events) {
        if (events == null || events.isEmpty()) {
            throw new IllegalArgumentException("事件列表不能为空");
        }
        
        // TODO: 学生实现事件序列验证
        // 例如：事件顺序检查、版本连续性验证等
        for (DomainEvent event : events) {
            validateEvent(aggregateId, event);
        }
    }
    
    // ============================================
    // 内部类和接口定义
    // ============================================
    
    /**
     * 事件行映射器
     */
    private class EventRowMapper implements RowMapper<DomainEvent> {
        @Override
        public DomainEvent mapRow(ResultSet rs, int rowNum) throws SQLException {
            try {
                String eventType = rs.getString("event_type");
                String eventData = rs.getString("event_data");
                
                // TODO: 学生实现 - 事件反序列化
                return eventSerializer.deserialize(eventData, eventType);
                
            } catch (Exception e) {
                log.error("反序列化事件失败，行：{}", rowNum, e);
                throw new SQLException("事件反序列化失败", e);
            }
        }
    }
    
    /**
     * 快照数据包装器
     */
    public static class SnapshotData<T> {
        private final T snapshot;
        private final int version;
        private final LocalDateTime createdAt;
        
        public SnapshotData(T snapshot, int version, LocalDateTime createdAt) {
            this.snapshot = snapshot;
            this.version = version;
            this.createdAt = createdAt;
        }
        
        public T getSnapshot() { return snapshot; }
        public int getVersion() { return version; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }
    
    /**
     * 事件序列化器接口
     */
    public interface EventSerializer {
        String serialize(DomainEvent event) throws Exception;
        DomainEvent deserialize(String eventData, String eventType) throws Exception;
    }
}