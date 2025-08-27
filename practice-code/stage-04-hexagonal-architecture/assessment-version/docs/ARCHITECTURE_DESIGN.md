# 六边形架构设计文档

## 架构概述

六边形架构（Hexagonal Architecture），也称为端口和适配器模式（Ports and Adapters），是一种软件架构模式，旨在创建松散耦合的应用程序组件，可以通过端口和适配器轻松连接到软件环境中。

## 核心概念

### 1. 六边形的含义

六边形中的"六"并非固定数字，而是表示应用程序可以有多个端口。每个面代表不同的接口：
- Web接口（HTTP/REST）
- 数据库接口
- 消息队列接口
- 外部服务接口
- 测试接口
- 管理接口

### 2. 端口（Ports）

端口是应用程序的边界，定义了应用程序与外部世界的交互契约。

#### 输入端口（Primary Ports）
- 定义应用程序提供的服务
- 由驱动适配器调用
- 例如：用例接口、命令处理器

#### 输出端口（Secondary Ports）
- 定义应用程序需要的外部服务
- 由被驱动适配器实现
- 例如：仓储接口、外部服务接口

### 3. 适配器（Adapters）

适配器负责将外部技术细节转换为端口定义的契约格式。

#### 驱动适配器（Driving Adapters）
- 主动调用应用程序
- 位于左侧（输入侧）
- 例如：Web控制器、消息监听器、测试

#### 被驱动适配器（Driven Adapters）
- 被应用程序调用
- 位于右侧（输出侧）
- 例如：数据库适配器、外部服务客户端

## 项目结构分析

```
wiseconsult/
├── wiseconsult-domain/           # 领域层（核心）
│   ├── shared/                   # 共享内核
│   ├── task/                     # 任务聚合
│   ├── user/                     # 用户标识
│   └── project/                  # 项目标识
├── wiseconsult-application/      # 应用层（端口）
│   ├── task/                     # 任务用例
│   ├── common/                   # 通用组件
│   └── port/                     # 输出端口
├── wiseconsult-web-adapter/      # Web适配器（输入）
│   ├── task/                     # 任务控制器
│   ├── request/                  # 请求对象
│   ├── response/                 # 响应对象
│   └── common/                   # 通用响应
├── wiseconsult-infrastructure/   # 基础设施适配器（输出）
│   ├── persistence/              # 持久化适配器
│   ├── external/                 # 外部服务适配器
│   └── messaging/                # 消息适配器
└── wiseconsult-config/           # 配置层
    ├── config/                   # Spring配置
    └── resources/                # 配置文件
```

## 依赖关系图

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web Adapter   │    │  Test Adapter   │    │  CLI Adapter    │
│  (Driving)      │    │   (Driving)     │    │   (Driving)     │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                      │
          └──────────────────────┼──────────────────────┘
                                 │
                    ┌─────────────▼───────────────┐
                    │      Application Layer      │
                    │        (Use Cases)          │
                    │         (Ports)             │
                    └─────────────┬───────────────┘
                                  │
                    ┌─────────────▼───────────────┐
                    │       Domain Layer          │
                    │    (Business Logic)         │
                    │      (Core/Kernel)          │
                    └─────────────┬───────────────┘
                                  │
          ┌───────────────────────┼───────────────────────┐
          │                       │                       │
┌─────────▼───────┐    ┌─────────▼───────┐    ┌─────────▼───────┐
│  DB Adapter     │    │ External Service│    │ Message Adapter │
│   (Driven)      │    │    Adapter      │    │    (Driven)     │
│                 │    │   (Driven)      │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 层级职责详解

### 1. 领域层（Domain Layer）
**职责**: 封装核心业务逻辑和规则
**特点**: 
- 不依赖任何外部框架
- 包含实体、值对象、聚合、领域服务
- 定义领域事件

**关键组件**:
- **实体（Entity）**: 有唯一标识的业务对象
- **值对象（Value Object）**: 无标识的不可变对象
- **聚合根（Aggregate Root）**: 管理聚合一致性边界
- **领域服务（Domain Service）**: 不属于特定实体的业务逻辑
- **领域事件（Domain Event）**: 领域中发生的重要业务事件

### 2. 应用层（Application Layer）
**职责**: 协调业务流程，不包含业务逻辑
**特点**:
- 定义用例（Use Cases）
- 声明输出端口（Repository、Service接口）
- 处理事务边界

**关键组件**:
- **用例接口（Use Case）**: 定义应用程序的功能
- **命令和查询对象**: 封装输入参数
- **DTO（Data Transfer Object）**: 数据传输对象
- **输出端口（Output Port）**: 定义对外部服务的需求

### 3. 适配器层（Adapter Layer）

#### Web适配器（输入适配器）
**职责**: 处理HTTP请求，转换为应用层调用
**特点**:
- 处理Web特定逻辑（路由、认证、序列化）
- 不包含业务逻辑
- 转换外部格式到内部格式

#### 持久化适配器（输出适配器）
**职责**: 实现数据持久化
**特点**:
- 实现仓储接口
- 处理数据库技术细节
- 对象关系映射

### 4. 配置层（Configuration Layer）
**职责**: 组装和配置所有组件
**特点**:
- 依赖注入配置
- Bean定义和装配
- 环境特定配置

## 依赖规则

### 核心原则
1. **依赖倒置**: 所有依赖指向内层
2. **稳定性**: 内层比外层更稳定
3. **抽象**: 依赖抽象而非具体实现

### 依赖方向
```
外层 → 内层
Web Adapter → Application → Domain
Infrastructure Adapter → Application → Domain
```

### 禁止的依赖
- ❌ 领域层依赖应用层
- ❌ 领域层依赖适配器层
- ❌ 应用层依赖适配器层
- ❌ 输入适配器直接调用输出适配器

## 关键设计模式

### 1. 端口和适配器模式
```java
// 端口（应用层定义）
public interface TaskRepository {
    Task save(Task task);
    Optional<Task> findById(TaskId id);
}

// 适配器（基础设施层实现）
@Repository
public class TaskRepositoryImpl implements TaskRepository {
    // 具体实现
}
```

### 2. 命令查询职责分离（CQRS）
```java
// 命令端口
public interface TaskManagementUseCase {
    TaskDto createTask(CreateTaskCommand command);
    TaskDto updateTask(UpdateTaskCommand command);
}

// 查询端口
public interface TaskQueryUseCase {
    Optional<TaskDto> getTaskById(TaskId id);
    PagedResult<TaskSummaryDto> searchTasks(TaskSearchQuery query);
}
```

### 3. 仓储模式
```java
// 抽象仓储（领域层或应用层）
public interface TaskRepository {
    Task save(Task task);
    Optional<Task> findById(TaskId id);
    List<Task> findByStatus(TaskStatus status);
}

// 具体实现（基础设施层）
@Repository
public class JpaTaskRepository implements TaskRepository {
    // JPA具体实现
}
```

### 4. 领域事件模式
```java
// 领域事件（领域层）
public class TaskCreatedEvent extends DomainEvent {
    private final TaskId taskId;
    private final TaskTitle title;
    // ...
}

// 事件处理（应用层）
@EventHandler
public class TaskCreatedEventHandler {
    public void handle(TaskCreatedEvent event) {
        // 处理事件
    }
}
```

## 测试策略

### 1. 单元测试
- **领域层**: 测试业务逻辑，无外部依赖
- **应用层**: 使用Mock对象测试用例流程
- **适配器层**: 测试转换和集成逻辑

### 2. 集成测试
- **适配器集成**: 测试适配器与外部系统的集成
- **端到端**: 通过真实适配器测试完整流程

### 3. 架构测试
```java
@Test
public void domainShouldNotDependOnApplication() {
    noClasses()
        .that().resideInAPackage("..domain..")
        .should().dependOnClassesThat()
        .resideInAPackage("..application..");
}
```

## 优势分析

### 1. 可测试性
- 业务逻辑独立于技术细节
- 易于编写快速的单元测试
- 支持测试驱动开发

### 2. 可维护性
- 清晰的责任分离
- 技术变更影响范围有限
- 业务逻辑稳定不变

### 3. 可扩展性
- 新增适配器不影响核心逻辑
- 支持多种交互方式
- 易于添加新功能

### 4. 技术无关性
- 核心业务逻辑不依赖框架
- 可以更换技术栈
- 延迟技术决策

## 实施建议

### 1. 从内向外开发
1. 首先定义领域模型
2. 然后定义应用服务
3. 最后实现适配器

### 2. 接口先行
- 先定义端口接口
- 再实现适配器
- 保持接口稳定

### 3. 测试先行
- 领域逻辑优先单元测试
- 适配器集成测试
- 端到端验证

### 4. 持续重构
- 识别边界问题
- 优化依赖关系
- 提取共同抽象

## 常见陷阱

### 1. 过度设计
- 避免为简单场景引入过多抽象
- 根据复杂度选择合适的架构

### 2. 边界不清
- 明确每层的职责范围
- 避免跨层的紧耦合

### 3. 贫血模型
- 避免只有getter/setter的实体
- 将行为放入领域对象中

### 4. 事务边界混乱
- 在应用层管理事务
- 避免跨聚合事务

## 总结

六边形架构通过端口和适配器的分离，实现了业务逻辑与技术实现的解耦。这种架构模式特别适合复杂的业务系统，能够在保持业务逻辑稳定的同时，支持技术栈的演进和多样化的交互方式。

成功实施六边形架构的关键在于：
1. 严格遵守依赖规则
2. 明确层级职责边界
3. 保持接口设计的稳定性
4. 持续的测试和重构

通过本项目的实践，你将深入理解六边形架构的设计思想，并具备在实际项目中应用这一架构模式的能力。