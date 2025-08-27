# 考核版本实现指南

## 概述

本指南旨在帮助学员完成考核版本中的各种TODO标记实现。考核版本基于教学版本创建，但移除了关键的业务逻辑实现，需要学员根据业务需求和架构设计原则自行完成。

## 实现优先级

### 第一阶段：核心领域模型（必须完成）

#### 1. 值对象实现
- **TaskId**: 基于UUID的任务标识符
- **TaskTitle**: 任务标题值对象，包含验证逻辑
- **TaskDescription**: 任务描述值对象，支持富文本和清理
- **Priority**: 任务优先级枚举，包含业务规则
- **TaskStatus**: 任务状态枚举，包含状态转换逻辑
- **TaskDeadline**: 截止时间值对象，支持时区和计算
- **TaskComment**: 任务评论值对象
- **Email**: 邮箱地址值对象（已提供完整实现）

#### 2. 聚合根实现
- **Task**: 任务聚合根，核心业务逻辑的载体

#### 3. 领域事件实现
- **TaskCreatedEvent**: 任务创建事件
- **TaskStatusChangedEvent**: 状态变更事件
- **TaskAssignedEvent**: 任务分配事件

### 第二阶段：应用服务层（必须完成）

#### 1. 用例接口实现
- **TaskManagementUseCase**: 任务管理用例
- **TaskQueryUseCase**: 任务查询用例

#### 2. 命令对象实现
- **CreateTaskCommand**: 创建任务命令
- **UpdateTaskCommand**: 更新任务命令
- **ChangeTaskStatusCommand**: 状态变更命令
- **AssignTaskCommand**: 任务分配命令
- **AddTaskCommentCommand**: 添加评论命令

#### 3. 查询对象实现
- **TaskSearchQuery**: 任务搜索查询

#### 4. DTO实现
- **TaskDto**: 任务数据传输对象
- **TaskSummaryDto**: 任务摘要DTO
- **TaskCommentDto**: 任务评论DTO

### 第三阶段：适配器层（推荐完成）

#### 1. Web适配器实现
- **TaskController**: REST API控制器
- **请求对象**: CreateTaskRequest, UpdateTaskRequest等
- **响应对象**: TaskResponse, TaskListResponse等
- **通用响应**: ApiResponse, PagedResponse

#### 2. 持久化适配器实现
- **TaskRepositoryImpl**: 仓储实现
- **TaskJpaRepository**: JPA仓储接口
- **TaskEntity**: JPA实体
- **TaskMapper**: 领域对象与实体映射

### 第四阶段：配置和集成（可选完成）

#### 1. Spring配置
- **ApplicationConfig**: 应用程序配置
- **DatabaseConfig**: 数据库配置
- **WebConfig**: Web配置

#### 2. 启动和运行
- **WiseConsultApplication**: 主启动类
- **application.yml**: 配置文件

## 详细实现指南

### 1. 值对象实现要点

#### TaskId实现示例
```java
public static TaskId generate() {
    return new TaskId(UUID.randomUUID().toString());
}

public static TaskId of(String id) {
    if (id == null || id.trim().isEmpty()) {
        throw new IllegalArgumentException("任务ID不能为空");
    }
    return new TaskId(id.trim());
}

@Override
protected boolean validate() {
    if (value == null || value.trim().isEmpty()) {
        return false;
    }
    return isValidUUIDFormat(value);
}
```

#### TaskTitle实现要点
- 长度验证（1-100字符）
- 特殊字符过滤
- 紧急任务标识检查
- 关键词搜索功能

#### Priority实现要点
- 权重值计算
- 颜色代码映射
- 优先级比较逻辑
- 升级规则算法

### 2. 聚合根实现要点

#### Task聚合根关键方法
```java
public static Task create(TaskTitle title, TaskDescription description,
                         Priority priority, UserId assigneeId, ProjectId projectId,
                         TaskDeadline deadline, UserId createdBy) {
    // 1. 参数验证
    validateRequiredParameters(title, createdBy, projectId);
    
    // 2. 创建任务实例
    Task task = new Task(TaskId.generate(), title, description, priority,
                        assigneeId, projectId, deadline, createdBy);
    
    // 3. 发布领域事件
    task.publishEvent(TaskCreatedEvent.of(task.id, title, priority, 
                                         assigneeId, projectId, createdBy));
    
    return task;
}

public void changeStatus(TaskStatus newStatus, UserId changedBy, String reason) {
    // 1. 验证状态转换
    if (!status.canTransitionTo(newStatus)) {
        throw new IllegalStateException("不允许从" + status + "转换到" + newStatus);
    }
    
    // 2. 检查权限
    if (!canBeEditedBy(changedBy)) {
        throw new SecurityException("用户无权限变更任务状态");
    }
    
    // 3. 执行状态变更
    TaskStatus oldStatus = this.status;
    this.status = newStatus;
    this.updatedAt = Instant.now();
    
    // 4. 特殊状态处理
    if (newStatus == TaskStatus.COMPLETED) {
        this.completedAt = this.updatedAt;
    }
    
    // 5. 发布事件
    publishEvent(TaskStatusChangedEvent.of(id, oldStatus, newStatus, changedBy, reason));
    
    // 6. 检查不变量
    checkInvariants();
}
```

### 3. 应用服务实现要点

#### 用例实现模式
```java
@Override
@Transactional
public TaskDto createTask(CreateTaskCommand command) {
    // 1. 参数验证
    command.validate();
    
    // 2. 业务规则检查
    validateBusinessRules(command);
    
    // 3. 创建领域对象
    Task task = Task.create(
        TaskTitle.of(command.getTitle()),
        TaskDescription.of(command.getDescription()),
        command.getPriority(),
        UserId.of(command.getAssigneeId()),
        ProjectId.of(command.getProjectId()),
        command.hasDeadline() ? TaskDeadline.of(command.getDeadline(), command.isHardDeadline()) : null,
        command.getCreatedBy()
    );
    
    // 4. 添加标签
    if (command.hasTags()) {
        command.getTags().forEach(task::addTag);
    }
    
    // 5. 持久化
    Task savedTask = taskRepository.save(task);
    
    // 6. 返回DTO
    return TaskDto.fromDomain(savedTask);
}
```

### 4. 持久化适配器实现要点

#### 仓储实现模式
```java
@Override
public PagedResult<Task> search(TaskSearchQuery query, PageRequest pageRequest) {
    // 1. 构建查询规范
    Specification<TaskEntity> spec = buildSpecification(query);
    
    // 2. 执行分页查询
    Pageable pageable = buildPageable(pageRequest);
    Page<TaskEntity> page = taskJpaRepository.findAll(spec, pageable);
    
    // 3. 转换为领域对象
    List<Task> tasks = page.getContent().stream()
        .map(taskMapper::toDomain)
        .collect(Collectors.toList());
    
    // 4. 构建分页结果
    return new PagedResult<>(tasks, page.getTotalElements(), 
                           pageRequest.getPage(), pageRequest.getSize());
}

private Specification<TaskEntity> buildSpecification(TaskSearchQuery query) {
    return Specification.where(null)
        .and(keywordSpec(query.getKeyword()))
        .and(statusSpec(query.getStatuses()))
        .and(prioritySpec(query.getPriorities()))
        .and(dateRangeSpec(query.getCreatedAfter(), query.getCreatedBefore()));
}
```

### 5. Web适配器实现要点

#### 控制器实现模式
```java
@PostMapping
public ResponseEntity<ApiResponse<TaskResponse>> createTask(
        @Valid @RequestBody CreateTaskRequest request,
        @AuthenticationPrincipal String currentUserId) {
    try {
        // 1. 转换请求为命令
        CreateTaskCommand command = CreateTaskCommand.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .priority(Priority.valueOf(request.getPriority()))
            .assigneeId(UserId.of(request.getAssigneeId()))
            .projectId(ProjectId.of(request.getProjectId()))
            .deadline(request.getDeadline())
            .isHardDeadline(request.isHardDeadline())
            .createdBy(UserId.of(currentUserId))
            .tags(request.getTags())
            .estimatedHours(request.getEstimatedHours())
            .build();
        
        // 2. 执行用例
        TaskDto taskDto = taskManagementUseCase.createTask(command);
        
        // 3. 转换为响应
        TaskResponse response = TaskResponse.fromDto(taskDto);
        
        // 4. 返回成功响应
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("任务创建成功", response));
            
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest()
            .body(ApiResponse.error(e.getMessage(), "INVALID_PARAMETER"));
    } catch (BusinessException e) {
        return ResponseEntity.badRequest()
            .body(ApiResponse.error(e.getMessage(), e.getErrorCode()));
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error("系统内部错误", "INTERNAL_ERROR"));
    }
}
```

## 测试策略

### 单元测试
- 值对象测试：验证业务规则和不变量
- 聚合根测试：测试业务方法和事件发布
- 应用服务测试：测试用例流程和异常处理

### 集成测试
- 仓储测试：验证数据持久化和查询
- 控制器测试：测试HTTP接口和参数验证

### 架构测试
- 依赖方向测试：验证六边形架构的依赖规则
- 包结构测试：确保正确的分层和模块化

## 评分标准

### 基础分（60分）
- 领域模型基本实现
- 核心业务逻辑正确
- 基本的CRUD操作

### 进阶分（80分）
- 完整的业务规则实现
- 事件发布和处理
- 应用服务完整实现

### 优秀分（90分）
- 适配器层完整实现
- 异常处理和验证完善
- 代码质量和设计模式运用

### 卓越分（100分）
- 测试覆盖率达标
- 性能优化考虑
- 架构原则严格遵循

## 常见问题

### Q1: 如何处理循环依赖？
A: 使用依赖倒置原则，定义抽象接口，让具体实现依赖抽象。

### Q2: 如何实现事务管理？
A: 在应用服务层使用@Transactional注解，确保业务操作的原子性。

### Q3: 如何处理并发问题？
A: 使用JPA的@Version注解实现乐观锁，处理并发更新冲突。

### Q4: 如何实现搜索功能？
A: 使用JPA的Specification接口构建动态查询条件。

## 提交要求

1. 代码编译通过，无语法错误
2. 核心功能可以正常运行
3. 包含基础的单元测试
4. 遵循代码规范和最佳实践
5. 提供简要的实现说明文档

祝你实现顺利！