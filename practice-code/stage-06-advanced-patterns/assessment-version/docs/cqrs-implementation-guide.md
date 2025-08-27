# CQRS实现详细指南

## 📖 CQRS模式概述

CQRS（Command Query Responsibility Segregation，命令查询职责分离）是一种将数据修改操作（命令）和数据查询操作分离的架构模式。

### 核心理念
- **命令端**：处理业务操作，修改系统状态
- **查询端**：处理数据查询，优化读取性能
- **分离优化**：命令和查询可以独立优化和扩展

## 🎯 实现任务清单

### 1. 命令端实现

#### 1.1 CommandBus实现（10分）
```java
// TODO: 实现命令总线
// 位置: src/main/java/com/manufacturing/cqrs/command/impl/DefaultCommandBus.java

public class DefaultCommandBus implements CommandBus {
    
    // TODO: 实现处理器注册表
    private final Map<Class<? extends Command>, CommandHandler<?>> handlers = new ConcurrentHashMap<>();
    
    // TODO: 实现命令拦截器链
    private final List<CommandInterceptor> interceptors = new ArrayList<>();
    
    @Override
    public CommandResult send(Command command) {
        // TODO: 实现以下步骤：
        // 1. 命令验证
        // 2. 查找处理器
        // 3. 执行拦截器
        // 4. 调用处理器
        // 5. 处理结果和异常
        throw new UnsupportedOperationException("待实现");
    }
    
    @Override
    public CompletableFuture<CommandResult> sendAsync(Command command) {
        // TODO: 实现异步命令处理
        throw new UnsupportedOperationException("待实现");
    }
    
    // TODO: 实现其他接口方法
}
```

**实现要点：**
- 使用线程安全的Map存储处理器
- 实现命令验证和权限检查
- 支持命令拦截器链
- 提供详细的错误处理和日志记录

#### 1.2 设备命令处理器（10分）
```java
// TODO: 实现设备命令处理器
// 位置: src/main/java/com/manufacturing/domain/device/handlers/DeviceCommandHandler.java

@Component
public class DeviceCommandHandler implements CommandHandler<RegisterDeviceCommand> {
    
    private final EventStore eventStore;
    private final DeviceRepository deviceRepository;
    private final DomainEventPublisher eventPublisher;
    
    @Override
    public CommandResult handle(RegisterDeviceCommand command) {
        // TODO: 实现设备注册逻辑
        // 1. 验证设备是否已存在
        // 2. 创建设备聚合根
        // 3. 保存事件到事件存储
        // 4. 发布领域事件
        // 5. 返回处理结果
        
        try {
            // TODO: 检查设备是否已存在
            if (deviceRepository.exists(command.deviceId())) {
                return CommandResult.failure(command.getCommandId(), 
                    "设备已存在: " + command.deviceId());
            }
            
            // TODO: 创建设备聚合根
            var device = Device.register(command);
            
            // TODO: 保存事件
            var events = device.getUncommittedEvents();
            eventStore.saveEvents(command.deviceId().getValue(), events, -1);
            
            // TODO: 发布事件
            events.forEach(eventPublisher::publish);
            
            // TODO: 标记事件已提交
            device.markEventsAsCommitted();
            
            return CommandResult.success(command.getCommandId(), device.getId());
            
        } catch (Exception e) {
            // TODO: 异常处理和日志记录
            return CommandResult.failure(command.getCommandId(), e);
        }
    }
    
    @Override
    public Class<RegisterDeviceCommand> getSupportedCommandType() {
        return RegisterDeviceCommand.class;
    }
}
```

#### 1.3 命令验证器（5分）
```java
// TODO: 实现命令验证器
// 位置: src/main/java/com/manufacturing/cqrs/command/validation/CommandValidator.java

public interface CommandValidator<T extends Command> {
    ValidationResult validate(T command);
}

@Component
public class RegisterDeviceCommandValidator implements CommandValidator<RegisterDeviceCommand> {
    
    @Override
    public ValidationResult validate(RegisterDeviceCommand command) {
        // TODO: 实现验证逻辑
        // 1. 参数非空验证
        // 2. 业务规则验证
        // 3. 权限验证
        throw new UnsupportedOperationException("待实现");
    }
}
```

### 2. 查询端实现

#### 2.1 QueryBus实现（8分）
```java
// TODO: 实现查询总线
// 位置: src/main/java/com/manufacturing/cqrs/query/impl/DefaultQueryBus.java

@Service
public class DefaultQueryBus implements QueryBus {
    
    private final Map<Class<? extends Query>, QueryHandler<?, ?>> handlers = new ConcurrentHashMap<>();
    private final RedisTemplate<String, Object> redisTemplate;
    private final QueryPerformanceMonitor performanceMonitor;
    
    @Override
    public <T extends Query, R> R ask(T query) {
        // TODO: 实现查询处理逻辑
        // 1. 查找查询处理器
        // 2. 检查缓存
        // 3. 执行查询
        // 4. 更新缓存
        // 5. 记录性能指标
        throw new UnsupportedOperationException("待实现");
    }
    
    @Override
    public <T extends Query, R> CompletableFuture<R> askAsync(T query) {
        // TODO: 实现异步查询
        return CompletableFuture.supplyAsync(() -> ask(query));
    }
    
    // TODO: 实现缓存管理方法
    private String generateCacheKey(Query query) {
        // TODO: 生成缓存键
        throw new UnsupportedOperationException("待实现");
    }
}
```

#### 2.2 设备查询处理器（7分）
```java
// TODO: 实现设备查询处理器
// 位置: src/main/java/com/manufacturing/domain/device/queries/DeviceQueryHandler.java

@Component
public class DeviceStatusQueryHandler implements QueryHandler<GetDeviceStatusQuery, DeviceStatusDto> {
    
    private final DeviceStatusViewRepository repository;
    
    @Override
    public DeviceStatusDto handle(GetDeviceStatusQuery query) {
        // TODO: 实现设备状态查询
        // 1. 从读模型查询设备状态
        // 2. 转换为DTO
        // 3. 处理未找到的情况
        throw new UnsupportedOperationException("待实现");
    }
    
    @Override
    public Class<GetDeviceStatusQuery> getSupportedQueryType() {
        return GetDeviceStatusQuery.class;
    }
    
    @Override
    public Class<DeviceStatusDto> getResultType() {
        return DeviceStatusDto.class;
    }
}
```

### 3. 读模型设计

#### 3.1 设备状态视图（5分）
```java
// TODO: 设计设备状态读模型
// 位置: src/main/java/com/manufacturing/readmodel/DeviceStatusView.java

@Entity
@Table(name = "device_status_view")
public class DeviceStatusView {
    
    @Id
    private String deviceId;
    
    // TODO: 添加查询优化的字段
    // - 设备名称
    // - 设备类型
    // - 当前状态
    // - 位置信息
    // - 运行时长
    // - 效率评分
    // - 最后更新时间
    
    // TODO: 添加业务查询方法
    // - 是否在线
    // - 是否需要维护
    // - 效率等级评估
}
```

#### 3.2 投影处理器（5分）
```java
// TODO: 实现事件投影处理器
// 位置: src/main/java/com/manufacturing/cqrs/projection/DeviceProjectionHandler.java

@Component
public class DeviceProjectionHandler {
    
    private final DeviceStatusViewRepository repository;
    
    @EventHandler
    public void on(DeviceRegisteredEvent event) {
        // TODO: 处理设备注册事件
        // 创建设备状态视图记录
        throw new UnsupportedOperationException("待实现");
    }
    
    @EventHandler 
    public void on(DeviceStatusUpdatedEvent event) {
        // TODO: 处理设备状态更新事件
        // 更新设备状态视图
        throw new UnsupportedOperationException("待实现");
    }
    
    // TODO: 添加其他事件处理方法
}
```

## 🔧 实现指南

### 步骤1：搭建基础框架
1. 创建命令总线和查询总线的基本结构
2. 实现处理器注册和查找机制
3. 添加基础的日志和监控

### 步骤2：实现命令端
1. 完成命令总线的核心功能
2. 实现设备相关命令处理器
3. 添加命令验证和错误处理

### 步骤3：实现查询端
1. 完成查询总线和缓存集成
2. 设计优化的读模型
3. 实现查询处理器和投影逻辑

### 步骤4：测试验证
1. 编写单元测试验证各组件功能
2. 集成测试验证命令和查询的端到端流程
3. 性能测试验证读写分离的效果

## 📝 验证检查点

### 功能验证
- [ ] 命令可以正确路由到对应的处理器
- [ ] 命令处理产生正确的事件
- [ ] 查询可以从优化的读模型获取数据
- [ ] 读模型可以正确同步命令端的变更

### 性能验证  
- [ ] 查询响应时间 < 100ms
- [ ] 命令处理时间 < 500ms
- [ ] 缓存命中率 > 80%
- [ ] 读模型同步延迟 < 1秒

### 质量验证
- [ ] 单元测试覆盖率 > 80%
- [ ] 异常场景处理完整
- [ ] 日志记录完整清晰
- [ ] 代码符合规范要求

## ⚠️ 常见陷阱

1. **命令处理器线程安全**：确保处理器是无状态的
2. **读模型一致性**：处理事件投影的最终一致性
3. **缓存失效策略**：正确处理缓存更新和失效
4. **性能监控**：及时发现性能瓶颈和异常

## 📊 评分要点

- **架构设计**（40%）：命令查询分离的清晰度，接口设计的合理性
- **功能实现**（35%）：命令处理和查询处理的正确性
- **性能优化**（15%）：缓存策略和读模型优化效果  
- **代码质量**（10%）：测试覆盖率、异常处理、代码规范

完成这部分实现后，你将掌握CQRS模式的核心思想和实践技巧，为后续的Event Sourcing和Saga模式实现奠定坚实基础。