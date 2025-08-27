# 聚合设计指南

## 聚合设计基础

### 什么是聚合？

聚合是一组相关对象的集合，作为数据修改的单元。聚合定义了一致性边界，确保业务规则的完整性。

**核心特征：**
1. **一致性边界** - 聚合内部保持强一致性
2. **封装性** - 外部只能通过聚合根访问内部对象
3. **生命周期** - 聚合内对象具有相同的生命周期
4. **业务完整性** - 聚合代表一个完整的业务概念

### 聚合根设计原则

**聚合根职责：**
- 控制对聚合内部的访问
- 维护聚合的不变性约束
- 协调聚合内对象的变化
- 发布领域事件

**设计原则：**
1. **单一职责** - 每个聚合根只负责一个核心业务概念
2. **小聚合原则** - 尽量保持聚合的小而专注
3. **引用原则** - 聚合间通过ID引用，避免直接对象引用
4. **事务边界** - 一个事务只修改一个聚合

## WiseConsult业务聚合分析

### 业务上下文回顾

WiseConsult是一个数字化转型咨询平台，主要业务流程：
1. 客户注册和信息管理
2. 咨询师资源管理和技能评估
3. 咨询项目的创建、分配和执行
4. 数字化成熟度评估和报告生成

### 聚合识别方法

#### 1. 数据聚合分析
识别经常一起变化的数据：
- 客户基本信息 + 成熟度状态 + 项目统计
- 咨询师信息 + 技能评估 + 可用性状态
- 项目信息 + 阶段状态 + 交付物

#### 2. 事务边界分析
识别需要在同一事务中修改的对象：
- 创建项目时：项目基本信息 + 初始阶段 + 分配记录
- 完成评估时：评估报告 + 客户成熟度更新
- 咨询师评级时：技能评估 + 等级调整 + 认证状态

#### 3. 不变性约束分析
识别必须同时满足的业务规则：
- 客户优先级必须与其数字化成熟度和项目历史匹配
- 项目分配必须考虑咨询师技能和可用性
- 评估报告必须与当前客户状态保持一致

### 聚合设计决策

## 聚合一：客户聚合（扩展）

### 聚合边界
```
Customer Aggregate
├── Customer (聚合根)
├── CustomerProfile (实体)
├── MaturityHistory (实体集合)
├── ProjectStatistics (值对象)
└── PreferenceSettings (值对象)
```

### 设计理由
- **一致性需求**：客户信息、成熟度历史、项目统计需要同步更新
- **查询频率**：这些信息经常一起被查询和显示
- **业务操作**：大多数客户相关操作都需要这些信息

### 聚合根职责
1. 管理客户基本信息的变更
2. 记录和维护成熟度评估历史
3. 更新项目参与统计
4. 控制客户状态转换

## 聚合二：咨询师聚合

### 聚合边界
```
Consultant Aggregate
├── Consultant (聚合根)
├── SkillAssessment (实体集合)
├── Availability (实体)
├── CertificationRecord (实体集合)
└── PerformanceMetrics (值对象)
```

### 设计理由
- **技能管理**：技能评估和认证需要与咨询师信息同步维护
- **资源调度**：可用性状态影响项目分配决策
- **绩效跟踪**：绩效指标需要实时更新

### 聚合根职责
1. 管理咨询师基本信息和状态
2. 维护技能评估记录
3. 控制可用性和工作负载
4. 更新绩效指标

## 聚合三：咨询项目聚合

### 聚合边界
```
ConsultingProject Aggregate
├── ConsultingProject (聚合根)
├── ProjectPhase (实体集合)
├── Deliverable (实体集合)
├── Assignment (实体集合)
└── ProjectProgress (值对象)
```

### 设计理由
- **项目完整性**：项目信息、阶段、交付物构成完整的项目概念
- **进度管理**：项目进度需要根据阶段和交付物状态计算
- **团队协作**：分配信息影响项目执行

### 聚合根职责
1. 管理项目生命周期状态
2. 协调项目阶段推进
3. 跟踪交付物完成情况
4. 管理团队分配变更

## 聚合四：评估报告聚合

### 聚合边界
```
AssessmentReport Aggregate
├── AssessmentReport (聚合根)
├── AssessmentCriteria (实体集合)
├── ScoreCard (实体集合)
├── Recommendation (实体集合)
└── ReportMetadata (值对象)
```

### 设计理由
- **报告完整性**：评估报告是一个完整的业务文档
- **评估一致性**：评估标准、评分、建议需要保持一致
- **版本管理**：报告修改需要版本控制

### 聚合根职责
1. 管理评估流程和状态
2. 维护评估标准的一致性
3. 协调评分和建议的生成
4. 控制报告的发布和修订

## 聚合间交互原则

### 1. 通过ID引用
```java
public class ConsultingProject {
    private CustomerId customerId;        // 不直接持有Customer对象
    private ConsultantId leadConsultantId; // 不直接持有Consultant对象
}
```

### 2. 使用领域服务协调
```java
public class ProjectAssignmentService {
    // 协调客户需求、咨询师技能、项目要求
    public Assignment assignConsultantToProject(
        ProjectId projectId, 
        ConsultantId consultantId
    ) {
        // 领域服务实现跨聚合的业务逻辑
    }
}
```

### 3. 通过领域事件通信
```java
public class Customer {
    public void updateMaturityLevel(DigitalMaturityLevel newLevel) {
        // 更新客户成熟度
        this.digitalMaturityLevel = newLevel;
        
        // 发布事件，其他聚合可以订阅处理
        DomainEventPublisher.publish(
            new CustomerMaturityUpdatedEvent(this.id, newLevel)
        );
    }
}
```

## 聚合大小考虑

### 性能影响
- **加载性能**：聚合越大，加载时间越长
- **内存占用**：大聚合消耗更多内存
- **锁粒度**：聚合是锁的最小单位

### 一致性需求
- **强一致性**：聚合内部保证强一致性
- **最终一致性**：聚合间可以是最终一致性
- **业务规则**：根据业务规则权衡一致性需求

### 设计权衡
```
小聚合优势：
✓ 更好的性能
✓ 更少的并发冲突
✓ 更灵活的扩展

大聚合优势：
✓ 更强的一致性保证
✓ 更简单的事务管理
✓ 更完整的业务概念
```

## 实现指导

### 1. 聚合根基类设计
```java
public abstract class AggregateRoot<T extends Identifier> extends Entity<T> {
    private final List<DomainEvent> domainEvents = new ArrayList<>();
    
    protected void addDomainEvent(DomainEvent event) {
        domainEvents.add(event);
    }
    
    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }
    
    public void clearDomainEvents() {
        domainEvents.clear();
    }
}
```

### 2. 仓储接口设计
```java
public interface CustomerRepository {
    void save(Customer customer);
    Customer findById(CustomerId id);
    List<Customer> findByStatus(CustomerStatus status);
    void delete(CustomerId id);
}
```

### 3. 工厂模式应用
```java
public class ConsultingProjectFactory {
    public static ConsultingProject createProject(
        CustomerId customerId,
        ProjectRequirement requirement,
        ConsultantId leadConsultantId
    ) {
        // 复杂聚合的创建逻辑
    }
}
```

### 4. 领域事件发布
```java
public class Customer extends AggregateRoot<CustomerId> {
    public void activate() {
        if (this.status != CustomerStatus.PROSPECTIVE) {
            throw new IllegalStateException("只有潜在客户可以被激活");
        }
        
        this.status = CustomerStatus.ACTIVE;
        
        // 发布领域事件
        addDomainEvent(new CustomerActivatedEvent(this.id, LocalDateTime.now()));
    }
}
```

## 测试策略

### 1. 聚合内测试
- 测试聚合不变性约束
- 测试业务规则的完整性
- 测试状态转换的正确性

### 2. 聚合间交互测试
- 使用测试替身模拟外部聚合
- 测试领域事件的发布和处理
- 测试最终一致性场景

### 3. 并发测试
- 测试聚合级别的乐观锁
- 测试高并发场景下的一致性
- 测试死锁检测和恢复

## 常见设计陷阱

### 1. 聚合过大
**问题**：把所有相关对象都放在一个聚合中
**后果**：性能问题、并发冲突、扩展困难
**解决**：按照事务边界和一致性需求合理划分

### 2. 聚合过小
**问题**：过度拆分聚合，忽略业务完整性
**后果**：复杂的跨聚合协调、一致性难以保证
**解决**：基于业务概念的完整性设计聚合

### 3. 直接引用
**问题**：聚合间直接持有对象引用
**后果**：紧耦合、循环依赖、事务边界模糊
**解决**：使用ID引用和领域服务

### 4. 忽略领域事件
**问题**：不使用领域事件进行聚合间通信
**后果**：紧耦合、难以扩展、业务逻辑分散
**解决**：合理使用领域事件解耦聚合

## 实践检查清单

### 聚合设计
- [ ] 聚合边界清晰合理
- [ ] 聚合根职责明确
- [ ] 不变性约束正确实现
- [ ] 聚合大小适中

### 聚合交互
- [ ] 使用ID引用其他聚合
- [ ] 领域服务处理跨聚合逻辑
- [ ] 领域事件实现解耦通信
- [ ] 事务边界明确

### 代码质量
- [ ] 代码结构清晰
- [ ] 业务逻辑内聚
- [ ] 异常处理完善
- [ ] 测试覆盖充分

这份指南将帮助你理解和实现高质量的聚合设计。记住，聚合设计是一个迭代过程，需要根据实际业务需求不断优化调整。