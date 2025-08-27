# Event Sourcing实现指南

## 📖 Event Sourcing概述

Event Sourcing（事件溯源）是一种将应用程序状态的所有变更记录为一系列事件的架构模式。系统状态可以通过重放这些事件来重建。

### 核心概念
- **事件**：不可变的业务事实，记录已发生的状态变更
- **事件存储**：持久化事件序列的专用存储
- **状态重建**：通过重放事件序列重建聚合状态
- **快照**：定期保存的状态快照，优化重建性能

## 🎯 实现任务清单

### 1. 事件存储实现

#### 1.1 PostgreSQL事件存储（15分）
```java
// TODO: 实现PostgreSQL事件存储
// 位置: src/main/java/com/manufacturing/eventsourcing/impl/PostgreSQLEventStore.java

@Repository
@Transactional
public class PostgreSQLEventStore implements EventStore {
    
    private final JdbcTemplate jdbcTemplate;
    private final EventSerializer eventSerializer;
    private final OptimisticLockingService lockingService;
    
    @Override
    public void saveEvents(String aggregateId, List<DomainEvent> events, int expectedVersion) {
        // TODO: 实现事件保存逻辑
        // 1. 乐观锁版本检查
        // 2. 批量插入事件
        // 3. 更新聚合版本号
        // 4. 处理并发冲突异常
        
        try {
            // TODO: 检查并发冲突
            lockingService.checkVersion(aggregateId, expectedVersion);
            
            // TODO: 构建SQL插入语句
            String sql = """
                INSERT INTO event_store 
                (aggregate_id, event_type, event_data, event_version, created_at, global_position) 
                VALUES (?, ?, ?::jsonb, ?, ?, nextval('event_store_position_seq'))
                """;
                
            // TODO: 批量插入事件
            List<Object[]> batchArgs = events.stream()
                .map(event -> new Object[]{
                    // TODO: 构建参数数组
                })
                .toList();
                
            jdbcTemplate.batchUpdate(sql, batchArgs);
            
            // TODO: 更新聚合版本
            updateAggregateVersion(aggregateId, expectedVersion + events.size());
            
        } catch (Exception e) {
            // TODO: 异常处理和日志记录
            throw new EventStoreException("事件保存失败", e);
        }
    }
    
    @Override
    public List<DomainEvent> getEventsForAggregate(String aggregateId) {
        // TODO: 实现聚合事件查询
        // 1. 构建查询SQL
        // 2. 执行查询
        // 3. 反序列化事件
        // 4. 按版本排序返回
        throw new UnsupportedOperationException("待实现");
    }
    
    @Override
    public EventStream getEventStream(long fromPosition, int maxCount) {
        // TODO: 实现全局事件流查询
        // 用于事件投影和集成
        throw new UnsupportedOperationException("待实现");
    }
    
    // TODO: 实现其他接口方法
    private void updateAggregateVersion(String aggregateId, int version) {
        // TODO: 更新聚合版本号
    }
}
```

**数据库表结构：**
```sql
-- TODO: 创建事件存储表
-- 位置: src/main/resources/db/migration/V001__create_event_store.sql

CREATE TABLE event_store (
    id BIGSERIAL PRIMARY KEY,
    aggregate_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    event_data JSONB NOT NULL,
    event_version INTEGER NOT NULL,
    global_position BIGINT NOT NULL DEFAULT nextval('event_store_position_seq'),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(aggregate_id, event_version)
);

CREATE SEQUENCE event_store_position_seq;

-- TODO: 创建索引优化查询性能
CREATE INDEX idx_event_store_aggregate ON event_store(aggregate_id, event_version);
CREATE INDEX idx_event_store_global_position ON event_store(global_position);
CREATE INDEX idx_event_store_event_type ON event_store(event_type);
```

#### 1.2 事件序列化器（5分）
```java
// TODO: 实现事件序列化器
// 位置: src/main/java/com/manufacturing/eventsourcing/serialization/EventSerializer.java

@Component
public class JacksonEventSerializer implements EventSerializer {
    
    private final ObjectMapper objectMapper;
    private final Map<String, Class<?>> eventTypeRegistry;
    
    @Override
    public String serialize(DomainEvent event) {
        // TODO: 实现事件序列化
        // 1. 转换为JSON
        // 2. 添加类型信息
        // 3. 处理序列化异常
        throw new UnsupportedOperationException("待实现");
    }
    
    @Override
    public DomainEvent deserialize(String eventData, String eventType) {
        // TODO: 实现事件反序列化
        // 1. 查找事件类型
        // 2. JSON转对象
        // 3. 处理版本兼容性
        throw new UnsupportedOperationException("待实现");
    }
    
    // TODO: 注册事件类型
    @PostConstruct
    public void registerEventTypes() {
        // TODO: 注册所有事件类型
        registerEventType("DeviceRegistered", DeviceRegisteredEvent.class);
        registerEventType("DeviceStatusUpdated", DeviceStatusUpdatedEvent.class);
        // 添加更多事件类型...
    }
}
```

### 2. 聚合根实现

#### 2.1 设备聚合根（8分）
```java
// TODO: 完善设备聚合根
// 位置: src/main/java/com/manufacturing/domain/device/Device.java

public class Device extends AggregateRoot {
    
    private DeviceId id;
    private String name;
    private DeviceType type;
    private DeviceStatus status;
    private String location;
    private List<MaintenanceRecord> maintenanceHistory;
    private Instant lastUpdated;
    
    // TODO: 私有构造函数，用于从事件重建
    private Device() {
        super();
        this.maintenanceHistory = new ArrayList<>();
    }
    
    // TODO: 从命令创建设备（新设备注册）
    public static Device register(RegisterDeviceCommand command) {
        var device = new Device();
        
        // TODO: 应用设备注册事件
        device.applyEvent(new DeviceRegisteredEvent(
            UUID.randomUUID(),
            command.deviceId().getValue(),
            "Device",
            "DeviceRegistered",
            1,
            Instant.now(),
            command.operatorId(),
            command.getCorrelationId(),
            command.getCommandId().toString(),
            0,
            Map.of(
                "deviceName", command.deviceName(),
                "deviceType", command.deviceType().name(),
                "manufacturer", command.manufacturer(),
                "model", command.model(),
                "location", command.location()
            ),
            Map.of("source", "RegisterDeviceCommand")
        ));
        
        return device;
    }
    
    // TODO: 业务操作方法
    public void updateStatus(DeviceStatus newStatus, String operatorId, String reason) {
        // TODO: 业务规则验证
        if (!this.status.canTransitionTo(newStatus)) {
            throw new BusinessRuleViolationException(
                "设备状态不能从 " + this.status + " 转换到 " + newStatus);
        }
        
        // TODO: 应用状态更新事件
        applyEvent(new DeviceStatusUpdatedEvent(
            UUID.randomUUID(),
            this.id.getValue(),
            "Device", 
            "DeviceStatusUpdated",
            1,
            Instant.now(),
            operatorId,
            UUID.randomUUID().toString(),
            UUID.randomUUID().toString(),
            getVersion() + 1,
            Map.of(
                "previousStatus", this.status.name(),
                "newStatus", newStatus.name(),
                "reason", reason
            ),
            Map.of()
        ));
    }
    
    @Override
    protected void handleEvent(DomainEvent event) {
        // TODO: 实现事件处理分发
        switch (event.getEventType()) {
            case "DeviceRegistered" -> handleDeviceRegistered((DeviceRegisteredEvent) event);
            case "DeviceStatusUpdated" -> handleDeviceStatusUpdated((DeviceStatusUpdatedEvent) event);
            // TODO: 添加更多事件处理
            default -> throw new UnsupportedOperationException("未知事件类型: " + event.getEventType());
        }
    }
    
    private void handleDeviceRegistered(DeviceRegisteredEvent event) {
        // TODO: 处理设备注册事件
        this.id = DeviceId.of(event.getAggregateId());
        this.name = (String) event.getEventData().get("deviceName");
        this.type = DeviceType.valueOf((String) event.getEventData().get("deviceType"));
        this.status = DeviceStatus.REGISTERED;
        this.location = (String) event.getEventData().get("location");
        this.lastUpdated = event.getOccurredAt();
    }
    
    private void handleDeviceStatusUpdated(DeviceStatusUpdatedEvent event) {
        // TODO: 处理状态更新事件
        this.status = DeviceStatus.valueOf((String) event.getEventData().get("newStatus"));
        this.lastUpdated = event.getOccurredAt();
    }
    
    @Override
    protected void applySnapshot(AggregateSnapshot snapshot) {
        // TODO: 应用快照恢复聚合状态
        if (snapshot instanceof DeviceSnapshot deviceSnapshot) {
            this.id = deviceSnapshot.deviceId();
            this.name = deviceSnapshot.name();
            this.type = deviceSnapshot.type();
            this.status = deviceSnapshot.status();
            this.location = deviceSnapshot.location();
            this.maintenanceHistory = new ArrayList<>(deviceSnapshot.maintenanceHistory());
            this.lastUpdated = deviceSnapshot.lastUpdated();
        }
    }
    
    @Override
    public AggregateSnapshot createSnapshot() {
        // TODO: 创建当前聚合状态的快照
        return new DeviceSnapshot(
            this.id,
            this.name,
            this.type,
            this.status,
            this.location,
            new ArrayList<>(this.maintenanceHistory),
            this.lastUpdated,
            getVersion()
        );
    }
    
    @Override
    public String getAggregateType() {
        return "Device";
    }
    
    // TODO: 添加getter方法
}
```

### 3. 快照机制实现

#### 3.1 快照服务（2分）
```java
// TODO: 实现快照服务
// 位置: src/main/java/com/manufacturing/eventsourcing/snapshot/SnapshotService.java

@Service
public class SnapshotService {
    
    private final EventStore eventStore;
    private final SnapshotSerializer snapshotSerializer;
    
    @Value("${snapshot.frequency:50}")
    private int snapshotFrequency;
    
    public <T extends AggregateRoot> T loadAggregate(String aggregateId, Class<T> aggregateType) {
        // TODO: 实现聚合加载逻辑
        // 1. 尝试获取最新快照
        // 2. 从快照或空聚合开始
        // 3. 应用快照之后的事件
        // 4. 检查是否需要创建新快照
        throw new UnsupportedOperationException("待实现");
    }
    
    private boolean shouldCreateSnapshot(int currentVersion) {
        return currentVersion > 0 && currentVersion % snapshotFrequency == 0;
    }
}
```

## 🔧 实现指南

### 步骤1：数据库准备
1. 创建事件存储表和索引
2. 创建聚合版本表
3. 创建快照存储表

### 步骤2：事件存储实现
1. 实现PostgreSQL事件存储
2. 完成事件序列化和反序列化
3. 实现乐观锁并发控制

### 步骤3：聚合根改造
1. 继承AggregateRoot基类
2. 实现事件应用逻辑
3. 添加快照创建和恢复

### 步骤4：集成测试
1. 测试事件存储的CRUD操作
2. 验证聚合状态重建的正确性
3. 测试快照机制的性能优化效果

## 📝 验证检查点

### 功能验证
- [ ] 事件可以正确保存到事件存储
- [ ] 聚合状态可以从事件历史重建
- [ ] 快照机制可以正常工作
- [ ] 并发冲突可以正确处理

### 性能验证
- [ ] 事件保存性能 < 10ms/事件
- [ ] 聚合重建性能 < 100ms（100事件内）
- [ ] 快照创建间隔合理
- [ ] 数据库查询有合适的索引

### 数据一致性
- [ ] 事件顺序正确
- [ ] 版本号连续递增
- [ ] 快照状态与事件重建状态一致
- [ ] 并发更新不会丢失数据

## ⚠️ 常见陷阱

1. **事件不可变性**：确保事件一旦保存就不能修改
2. **版本管理**：正确处理聚合版本号和乐观锁
3. **事件序列化**：处理事件结构变化和版本兼容性
4. **内存管理**：避免加载过多事件导致内存溢出

## 📊 评分要点

- **事件存储实现**（60%）：持久化机制、并发控制、性能优化
- **聚合重建**（25%）：事件应用逻辑、状态重建正确性
- **快照机制**（10%）：快照创建和恢复、性能优化
- **代码质量**（5%）：异常处理、测试覆盖率

完成Event Sourcing实现后，你将深入理解事件驱动的状态管理方式，为构建高可靠性的业务系统奠定基础。