# WiseConsult平台领域模型设计文档

## 📋 文档说明

**文档用途**：Stage-01阶段的领域模型设计文档，学员需要基于业务调研结果完成领域建模。

**完成目标**：
- 将业务概念转化为清晰的领域模型
- 设计合理的聚合边界和实体关系
- 定义完整的值对象和业务规则
- 为代码实现提供明确的设计指导

---

## 1. 领域建模概述

### 1.1 建模范围和边界
**TODO**: 基于业务调研结果，明确本阶段的建模范围

**包含的业务领域**：
- [ ] 客户管理领域
- [ ] 咨询师管理领域（基础）
- [ ] 咨询项目管理领域（基础）
- [ ] TODO: 根据实际分析补充

**暂不包含的业务领域**：
- [ ] 财务管理
- [ ] 报表分析
- [ ] TODO: 明确边界外的领域

### 1.2 建模方法和原则
**采用的建模方法**：
- Knowledge Crunching (知识萃取)
- Event Storming (事件风暴) - 如果适用
- 领域专家访谈和验证

**遵循的设计原则**：
- 业务驱动，技术服务
- 统一语言，避免翻译
- 高内聚，低耦合
- 不变性保护和业务规则封装

## 2. 核心领域概念建模

### 2.1 聚合设计

#### Customer 客户聚合
**TODO**: 设计客户聚合的完整结构

```
Customer (聚合根)
├── CustomerId (标识符)
├── CustomerName (值对象) 
├── Email (值对象)
├── CustomerStatus (枚举)
├── CustomerPriority (枚举)  
├── DigitalMaturityLevel (枚举)
└── TODO: 补充其他组成部分
```

**聚合边界说明**：
```
TODO: 解释为什么这些概念属于同一个聚合：
1. 数据一致性要求：...
2. 业务操作原子性：...
3. 变更频率相似性：...
```

**聚合根职责**：
- TODO: 列出Customer聚合根的核心业务职责
- TODO: 说明聚合根如何保护业务不变性

### 2.2 实体设计

#### Customer 客户实体 (聚合根)
**TODO**: 详细设计Customer实体

**核心属性**：
| 属性名 | 类型 | 业务含义 | 验证规则 | 默认值 |
|-------|------|---------|---------|--------|
| id | CustomerId | 客户唯一标识 | 不能为null | 自动生成 |
| name | CustomerName | 客户名称 | TODO: 填写规则 | 无 |
| email | Email | 邮箱地址 | TODO: 填写规则 | 无 |
| status | CustomerStatus | 客户状态 | TODO: 填写规则 | POTENTIAL |
| priority | CustomerPriority | 优先级 | TODO: 填写规则 | NORMAL |
| digitalMaturity | DigitalMaturityLevel | 数字化成熟度 | TODO: 填写规则 | UNKNOWN |
| TODO | TODO | TODO | TODO | TODO |

**核心业务行为**：
```java
// TODO: 设计Customer的核心业务方法
public class Customer {
    // 1. 激活客户
    public void activate() {
        // TODO: 设计业务逻辑
        // 前置条件：客户必须是潜在客户状态
        // 业务规则：激活时需要验证基本信息完整性
        // 后置条件：状态变为活跃，可以开始提供服务
    }
    
    // 2. 暂停客户服务
    public void suspend(String reason) {
        // TODO: 设计暂停逻辑
    }
    
    // 3. 评估数字化成熟度
    public void assessDigitalMaturity(DigitalMaturityLevel level, String assessment) {
        // TODO: 设计评估逻辑
        // 业务规则：成熟度提升可能影响优先级
    }
    
    // 4. 更新客户信息
    public void updateBasicInfo(CustomerName name, Email email) {
        // TODO: 设计更新逻辑
    }
    
    // TODO: 补充其他核心业务方法
}
```

### 2.3 值对象设计

#### CustomerId 客户标识符
**TODO**: 设计客户ID值对象

```java
public record CustomerId(String value) implements Identifier {
    public CustomerId {
        // TODO: 设计ID验证规则
        // 1. 不能为null或空
        // 2. 格式要求：CUST-YYYYMMDD-NNNN
        // 3. 长度限制和字符集要求
    }
    
    // TODO: 设计静态工厂方法
    public static CustomerId generate() {
        // 自动生成新的客户ID
    }
    
    public static CustomerId of(String value) {
        // 从已有字符串创建
    }
}
```

#### CustomerName 客户名称
**TODO**: 设计客户名称值对象

```java
public record CustomerName(String value) implements ValueObject {
    public CustomerName {
        // TODO: 设计名称验证和规范化规则
        // 1. 非空验证
        // 2. 长度限制（2-100字符）
        // 3. 自动去除前后空白
        // 4. 特殊字符处理规则
        // 5. 重复空格压缩
    }
    
    // TODO: 设计业务行为方法
    public String getDisplayName() {
        // 获取显示用的格式化名称
    }
    
    public boolean isInternational() {
        // 判断是否为国际公司名称
    }
    
    public int getLength() {
        // 获取实际字符长度（考虑中文字符）
    }
}
```

#### Email 邮箱地址
**TODO**: 设计邮箱值对象（共享内核）

```java
public record Email(String value) implements ValueObject {
    public Email {
        // TODO: 设计邮箱验证规则
        // 1. 格式验证（正则表达式）
        // 2. 长度限制
        // 3. 大小写规范化
        // 4. 域名白名单检查（可选）
    }
    
    // TODO: 设计业务查询方法
    public String getDomain() {
        // 提取域名部分
    }
    
    public String getLocalPart() {
        // 提取用户名部分  
    }
    
    public boolean isCorporate() {
        // 判断是否为企业邮箱
    }
    
    public boolean isInternal() {
        // 判断是否为公司内部邮箱
    }
}
```

### 2.4 枚举设计

#### CustomerStatus 客户状态
**TODO**: 设计客户状态枚举

```java
public enum CustomerStatus {
    // TODO: 设计状态枚举值和转换规则
    POTENTIAL("潜在客户", "刚注册，尚未激活服务"),
    ACTIVE("活跃客户", "正在接受咨询服务"),  
    SUSPENDED("暂停服务", "暂时停止服务，但保留关系"),
    TERMINATED("已终止", "合作关系结束"),
    // TODO: 根据业务需求补充其他状态
    
    private final String displayName;
    private final String description;
    
    // TODO: 实现状态转换验证方法
    public boolean canTransitionTo(CustomerStatus target) {
        // 验证状态转换是否合法
    }
}
```

#### CustomerPriority 客户优先级
**TODO**: 设计客户优先级枚举

```java
public enum CustomerPriority {
    // TODO: 设计优先级枚举和业务规则
    LOW("低优先级", 1, "基础客户"),
    NORMAL("普通优先级", 2, "标准客户"),
    HIGH("高优先级", 3, "重要客户"),  
    VIP("VIP客户", 4, "顶级客户"),
    
    private final String displayName;
    private final int level;
    private final String description;
    
    // TODO: 实现优先级比较和升级规则
    public boolean isHigherThan(CustomerPriority other) {
        return this.level > other.level;
    }
    
    public CustomerPriority upgrade() {
        // 根据业务规则计算升级后的优先级
    }
}
```

#### DigitalMaturityLevel 数字化成熟度
**TODO**: 设计数字化成熟度枚举

```java
public enum DigitalMaturityLevel {
    // TODO: 设计成熟度等级和评估标准
    UNKNOWN("未评估", 0, "尚未进行数字化成熟度评估"),
    INITIAL("初级", 1, "数字化程度较低，主要依赖传统流程"),
    DEVELOPING("发展中", 2, "开始数字化改造，部分流程已优化"),
    DEFINED("成熟", 3, "数字化体系基本建立，流程标准化"),
    MANAGED("优化", 4, "数字化运营成熟，持续优化改进"),  
    ADVANCED("先进", 5, "数字化领先，具备创新能力"),
    
    private final String displayName;
    private final int level;
    private final String description;
    
    // TODO: 实现成熟度评估相关方法
    public boolean isHigherThan(DigitalMaturityLevel other) {
        return this.level > other.level;
    }
    
    public boolean qualifiesForPriorityUpgrade() {
        // 判断当前成熟度是否符合优先级升级条件
        return this.level >= 3;
    }
}
```

## 3. 业务规则建模

### 3.1 不变性约束 (Invariants)
**TODO**: 定义聚合必须始终满足的业务不变性

**Customer聚合不变性**：
1. **基本信息完整性**：
   ```
   TODO: 客户激活状态下必须具备完整的基本信息
   - 客户名称不能为空
   - 邮箱地址必须有效
   - 状态必须为有效状态
   ```

2. **状态一致性**：
   ```
   TODO: 客户状态与其他属性必须保持一致
   - 已终止的客户不能进行任何业务操作
   - 暂停状态的客户不能升级优先级
   ```

3. **业务逻辑一致性**：
   ```
   TODO: 相关属性之间必须保持逻辑一致
   - 数字化成熟度高的客户应该具有较高优先级
   - 活跃客户必须有最近的活动记录
   ```

### 3.2 业务规则实现策略
**TODO**: 设计业务规则的实现和验证机制

**规则验证时机**：
- [ ] 对象创建时验证
- [ ] 状态变更时验证  
- [ ] 业务操作执行前验证
- [ ] TODO: 补充其他验证时机

**规则实现位置**：
- [ ] 值对象构造函数中的格式规则
- [ ] 实体业务方法中的状态规则  
- [ ] 聚合根中的一致性规则
- [ ] TODO: 补充其他实现位置

## 4. 领域事件设计

### 4.1 核心领域事件
**TODO**: 识别和设计重要的领域事件

```java
// 客户激活事件
public record CustomerActivatedEvent(
    CustomerId customerId,
    CustomerName customerName,
    LocalDateTime occurredAt
) implements DomainEvent {
    // TODO: 补充事件详细设计
}

// 数字化成熟度评估完成事件
public record DigitalMaturityAssessedEvent(
    CustomerId customerId,
    DigitalMaturityLevel previousLevel,
    DigitalMaturityLevel newLevel,
    String assessmentNotes,
    LocalDateTime occurredAt
) implements DomainEvent {
    // TODO: 补充事件详细设计
}

// TODO: 设计其他重要的领域事件
```

### 4.2 事件发布策略
**TODO**: 设计事件的发布时机和机制

**事件发布原则**：
- 聚合状态变更完成后发布事件
- 事件应该携带足够的业务上下文信息
- 事件名称使用业务术语，采用过去时态
- TODO: 补充其他发布原则

## 5. 聚合边界和关系设计

### 5.1 聚合边界分析
**TODO**: 分析和验证聚合边界的合理性

**边界划分原则验证**：

1. **事务一致性边界**：
   ```
   TODO: 验证哪些概念需要在同一个事务中保持一致
   - 客户基本信息和状态需要强一致性
   - 客户优先级和数字化成熟度需要关联更新
   ```

2. **业务不变性边界**：
   ```
   TODO: 验证业务规则的保护范围
   - 客户激活必须验证信息完整性
   - 状态转换必须遵循业务流程
   ```

3. **生命周期边界**：
   ```
   TODO: 验证概念的生命周期关联度
   - 客户信息随客户生命周期变化
   - 评估历史属于客户生命周期的一部分
   ```

### 5.2 聚合间关系
**TODO**: 设计聚合之间的关系和交互方式

**关系设计原则**：
- 聚合之间只通过ID进行引用
- 跨聚合的业务逻辑通过领域服务实现
- 使用领域事件进行异步通信
- TODO: 补充其他关系设计原则

**与其他聚合的关系**：
```
Customer聚合 --[ID引用]--> Consultant聚合
Customer聚合 --[领域事件]--> Project聚合  
Customer聚合 --[ID引用]--> Assessment聚合
```

## 6. 设计决策和权衡

### 6.1 重要设计决策
**TODO**: 记录关键的设计决策和理由

**决策1：Customer作为聚合根的选择**
- **决策**：将Customer设计为独立的聚合根
- **理由**：TODO - 说明选择理由
- **备选方案**：TODO - 列出考虑过的其他方案
- **权衡分析**：TODO - 分析优缺点

**决策2：值对象的设计粒度**
- **决策**：为CustomerName和Email创建独立的值对象
- **理由**：TODO - 说明业务价值和技术优势
- **权衡分析**：TODO - 复杂度vs收益分析

### 6.2 技术约束和限制
**TODO**: 记录影响设计的技术约束

**约束条件**：
- 必须支持JPA持久化
- 需要支持JSON序列化
- 性能要求：客户查询 < 100ms
- TODO: 补充其他约束条件

**设计适配**：
- 值对象设计考虑JPA嵌入式映射
- 枚举设计支持数据库存储
- TODO: 说明如何适配技术约束

## 7. 测试策略设计

### 7.1 业务规则测试策略
**TODO**: 设计业务规则的测试方法

**测试层次**：
- **值对象测试**：验证格式规则和不变性
- **实体测试**：验证业务行为和状态转换
- **聚合测试**：验证复合业务规则和一致性

**测试场景设计**：
```java
// 示例：客户激活业务规则测试
@Test
void should_activate_customer_when_basic_info_complete() {
    // Given: 具备完整基本信息的潜在客户
    // When: 执行激活操作
    // Then: 客户状态变为活跃，发布激活事件
}

@Test  
void should_throw_exception_when_activate_customer_with_incomplete_info() {
    // Given: 基本信息不完整的客户
    // When: 尝试激活
    // Then: 抛出业务异常，状态不变
}
```

### 7.2 领域事件测试策略
**TODO**: 设计领域事件的测试方法

**事件测试重点**：
- 事件发布时机正确性
- 事件内容完整性和准确性
- 事件处理的幂等性
- 事件顺序的正确性

## 8. 实现指导

### 8.1 代码组织结构
**TODO**: 设计代码的组织结构

```
src/main/java/com/wiseconsult/domain/
├── customer/                    # 客户聚合
│   ├── Customer.java           # 聚合根
│   ├── CustomerId.java         # 标识符值对象  
│   ├── CustomerName.java       # 值对象
│   ├── CustomerStatus.java     # 枚举
│   ├── CustomerPriority.java   # 枚举
│   └── DigitalMaturityLevel.java # 枚举
├── shared/                     # 共享内核
│   ├── Email.java              # 邮箱值对象
│   ├── Entity.java             # 实体基类
│   ├── ValueObject.java        # 值对象标记接口
│   ├── Identifier.java         # 标识符接口
│   └── DomainEvent.java        # 领域事件接口
└── TODO: 补充其他组织结构
```

### 8.2 实现优先级
**TODO**: 制定实现的优先级顺序

**第一优先级（核心价值对象）**：
1. CustomerId - 客户标识符
2. CustomerName - 客户名称  
3. Email - 邮箱地址
4. 枚举类型 - 状态、优先级、成熟度

**第二优先级（核心实体）**：
1. Customer聚合根基础结构
2. 核心业务行为方法
3. 业务规则验证逻辑

**第三优先级（完善和优化）**：
1. 领域事件机制
2. 复杂业务规则
3. 性能优化和测试完善

### 8.3 重构和演进计划
**TODO**: 规划模型的演进方向

**近期优化**：
- 完善业务规则的细节实现
- 增强异常处理和错误信息
- 优化测试覆盖率和质量

**中期扩展**：
- 集成其他聚合的协作关系
- 增加更丰富的业务行为
- 支持更复杂的业务场景

## 9. 模型验证和评审

### 9.1 业务专家验证
**TODO**: 与业务专家验证模型的正确性

**验证检查点**：
- [ ] 统一语言的一致性
- [ ] 业务流程的完整性  
- [ ] 业务规则的准确性
- [ ] 异常场景的覆盖度

**验证方法**：
- 模型演示和讲解
- 业务场景走查
- 规则验证和确认
- TODO: 补充其他验证方法

### 9.2 技术团队评审
**TODO**: 技术实现可行性评审

**评审要点**：
- [ ] 模型复杂度合理性
- [ ] 技术实现可行性
- [ ] 性能影响分析
- [ ] 可维护性评估

## 10. 总结和反思

### 10.1 设计亮点
**TODO**: 总结设计中的优秀实践

**主要亮点**：
1. **业务驱动设计**：TODO
2. **合理的抽象层次**：TODO  
3. **完整的业务规则封装**：TODO
4. **清晰的边界划分**：TODO

### 10.2 待改进点
**TODO**: 识别设计中的不足和改进机会

**改进机会**：
1. **复杂度管理**：TODO
2. **扩展性考虑**：TODO
3. **性能优化空间**：TODO

### 10.3 经验总结
**TODO**: 总结领域建模的经验教训

**经验教训**：
- 深入的业务理解是成功建模的基础
- 与业务专家的持续沟通非常重要
- 模型需要在实现过程中不断迭代和完善
- TODO: 补充个人体会和感悟

---

## 📝 完成检查清单

**设计完成度检查**：
- [ ] 完成了所有TODO标记的设计内容
- [ ] 建立了清晰的聚合边界和实体关系
- [ ] 设计了合理的值对象和业务规则
- [ ] 定义了重要的领域事件
- [ ] 制定了详细的实现指导方案

**质量检查**：
- [ ] 设计符合DDD基本原则
- [ ] 业务概念映射准确无歧义
- [ ] 技术实现具有可行性
- [ ] 为测试驱动开发提供了清晰指导

---

*这份领域模型设计文档将指导后续的代码实现。请确保每个设计决策都有明确的业务驱动和技术理由！*

**完成时间估计**：5-7天  
**建议篇幅**：4000-6000字  
**最后更新**：[填写完成日期]