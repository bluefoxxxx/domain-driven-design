# DDD渐进式重构考核指南

## 1. 考核概述

### 1.1 考核目标

本考核旨在验证学员对以下DDD核心概念的理解和实践能力：

1. **聚合根设计**：能够正确设计和实现充血模型的聚合根
2. **值对象应用**：掌握值对象的设计原则和实现技巧
3. **业务逻辑内聚**：将分散在Service层的逻辑迁移到领域对象
4. **领域事件机制**：实现事件驱动的架构模式
5. **应用服务编排**：正确使用应用服务进行用例编排
6. **依赖倒置原则**：建立清晰的架构分层和依赖关系

### 1.2 考核形式

- **代码实现**：补充TODO标记的代码片段
- **理论解释**：在代码注释中解释设计决策
- **测试驱动**：编写单元测试验证实现正确性
- **重构对比**：分析重构前后的差异和改进

### 1.3 评分标准

**总分：100分**

| 评分维度 | 分值 | 说明 |
|---------|------|------|
| 聚合根设计 | 30分 | Order聚合根的完整实现 |
| 值对象实现 | 20分 | OrderId, OrderStatus, OrderAmount等值对象 |
| 应用服务层 | 20分 | OrderApplicationService用例编排 |
| 基础设施层 | 15分 | Repository和事件发布实现 |
| 接口层 | 15分 | REST控制器和DTO转换 |

## 2. 聚合根设计考核（30分）

### 2.1 Order聚合根核心要求

**实现文件：** `src/main/java/com/wiseconsult/refactored/domain/model/Order.java`

**考核重点：**

1. **充血模型设计（10分）**
   ```java
   // 要求：实现丰富的业务行为方法
   public void confirmPayment(PaymentConfirmation confirmation) {
       // 状态转换验证
       // 支付金额验证  
       // 状态更新
       // 事件发布
   }
   ```

2. **聚合边界管理（8分）**
   - 正确定义聚合根的边界和职责
   - 管理OrderItems集合的生命周期
   - 维护聚合内部的不变性约束

3. **业务规则内聚（7分）**
   - 封装订单状态转换规则
   - 实现金额计算和验证逻辑
   - 提供业务查询方法

4. **领域事件发布（5分）**
   - 在业务状态变化时发布事件
   - 正确管理事件的生命周期
   - 实现事件的添加、获取、清除机制

### 2.2 具体实现任务

**任务1：实现工厂方法（10分）**
```java
public static Order create(CreateOrderCommand command, 
                          OrderPolicy orderPolicy, 
                          PricingService pricingService) {
    // TODO: 学员需要实现
    // 1. 验证创建命令
    // 2. 应用业务策略
    // 3. 计算价格
    // 4. 创建聚合
    // 5. 发布事件
}
```

**评分细则：**
- 参数验证完整性（2分）
- 业务策略应用（3分）
- 聚合创建逻辑（3分）
- 事件发布机制（2分）

**任务2：实现业务行为方法（20分）**

每个方法评分标准：
- `confirmPayment()` - 8分
- `ship()` - 6分  
- `cancel()` - 6分

每个方法的评分维度：
- 前置条件验证（30%）
- 业务逻辑处理（40%）
- 状态更新维护（20%）
- 事件发布处理（10%）

### 2.3 常见错误和扣分点

**设计错误（每项扣5分）**
- 聚合根包含过多职责，边界不清晰
- 直接暴露内部集合，破坏封装性
- 缺少业务规则验证，允许非法状态转换
- 遗漏领域事件发布，影响系统集成

**实现错误（每项扣2分）**
- 构造函数为公共访问，违反工厂方法原则
- equals/hashCode基于全部字段而非ID
- toString方法信息不完整或格式混乱
- 异常处理不当，抛出技术异常而非业务异常

## 3. 值对象实现考核（20分）

### 3.1 考核的值对象类型

**核心值对象（每个4分，共16分）**
1. `OrderId` - 订单标识符值对象
2. `OrderStatus` - 订单状态枚举
3. `OrderAmount` - 金额值对象  
4. `OrderItems` - 订单项集合值对象

**辅助值对象（每个2分，共4分）**
1. `UserId` - 用户标识符
2. `OrderItem` - 订单项实体

### 3.2 值对象评分标准

**以OrderAmount为例：**

```java
// 1. 不变性设计（1分）
private final BigDecimal value;

// 2. 验证逻辑（1分）  
private OrderAmount(BigDecimal value) {
    if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("金额不能为null或负数");
    }
    // ...
}

// 3. 业务操作（1分）
public OrderAmount add(OrderAmount other) {
    return new OrderAmount(this.value.add(other.value));
}

// 4. 标准方法（1分）
@Override
public boolean equals(Object obj) { /* 基于value字段 */ }
```

### 3.3 OrderStatus状态转换考核

**重点考查：**
```java
public boolean canTransitionTo(OrderStatus targetStatus) {
    // 学员需要实现完整的状态转换矩阵
    switch (this) {
        case PENDING:
            return targetStatus == PAID || targetStatus == CANCELLED;
        case PAID:
            return targetStatus == SHIPPED || targetStatus == CANCELLED || targetStatus == REFUNDED;
        // ...
    }
}
```

**评分要点：**
- 转换规则完整性（2分）
- 业务语义正确性（1分）
- 终态处理逻辑（1分）

## 4. 应用服务层考核（20分）

### 4.1 OrderApplicationService核心职责

**实现文件：** `src/main/java/com/wiseconsult/refactored/application/service/OrderApplicationService.java`

**考核重点：**

1. **用例编排能力（8分）**
   - 协调多个领域对象协作
   - 管理事务边界
   - 处理异常转换

2. **依赖注入管理（5分）**  
   - 正确注入Repository和领域服务
   - 管理组件生命周期
   - 避免循环依赖

3. **DTO转换处理（4分）**
   - 领域对象到DTO转换
   - 复杂对象映射处理
   - 数据完整性保证

4. **事件发布机制（3分）**
   - 领域事件获取和发布
   - 事件与事务协调
   - 异常情况处理

### 4.2 关键方法实现

**createOrder方法（10分）**
```java
@Transactional
public OrderDto createOrder(CreateOrderCommand command) {
    try {
        // 1. 验证命令（1分）
        validateCommand(command);
        
        // 2. 调用领域工厂（3分）
        Order order = Order.create(command, orderPolicy, pricingService);
        
        // 3. 持久化订单（2分）
        Order savedOrder = orderRepository.save(order);
        
        // 4. 发布事件（2分）
        publishDomainEvents(savedOrder);
        
        // 5. 转换返回（2分）
        return toDto(savedOrder);
        
    } catch (DomainException e) {
        // 异常转换和日志记录
        throw new ApplicationException("订单创建失败", e);
    }
}
```

**confirmPayment方法（6分）**
- 订单查询和存在性验证（2分）
- 调用聚合业务方法（2分）
- 事件发布和持久化（2分）

### 4.3 事务管理考核

**要求：**
- 写操作必须有@Transactional注解
- 查询操作使用@Transactional(readOnly = true)
- 异常回滚策略正确
- 避免事务嵌套问题

## 5. 基础设施层考核（15分）

### 5.1 Repository实现（10分）

**OrderRepository接口定义（3分）**
```java
public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(OrderId orderId);
    List<Order> findByUserId(UserId userId);
    void delete(OrderId orderId);
}
```

**JPA实现类（7分）**
```java
@Repository
public class JpaOrderRepository implements OrderRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    public Order save(Order order) {
        // 1. 聚合到JPA实体转换（2分）
        // 2. JPA保存操作（2分）  
        // 3. JPA实体到聚合转换（2分）
        // 4. 异常处理（1分）
    }
}
```

### 5.2 领域事件发布（5分）

**事件发布器实现：**
```java
@Component
public class SpringDomainEventPublisher implements DomainEventPublisher {
    
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    
    @Override
    public void publish(DomainEvent event) {
        // 1. 事件包装（1分）
        // 2. Spring事件发布（2分）
        // 3. 异常处理（1分）
        // 4. 日志记录（1分）
    }
}
```

## 6. 接口层考核（15分）

### 6.1 REST控制器实现（10分）

**OrderController关键方法：**

```java
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(
            @Valid @RequestBody CreateOrderRequestDto request) {
        
        // 1. 请求DTO到命令转换（2分）
        // 2. 调用应用服务（2分）
        // 3. 结果DTO转换（2分）  
        // 4. HTTP状态码设置（1分）
        // 5. 异常处理（3分）
    }
}
```

### 6.2 DTO设计和转换（5分）

**DTO设计要求：**
- 请求DTO包含验证注解
- 响应DTO结构清晰
- 复杂对象正确映射
- 时间格式统一处理

**转换方法实现：**
```java
private CreateOrderCommand toCommand(CreateOrderRequestDto dto) {
    // 1. 基本字段映射（2分）
    // 2. 集合对象转换（2分）
    // 3. 空值处理（1分）
}
```

## 7. 测试要求（加分项）

### 7.1 单元测试（最多加10分）

**领域对象测试：**
- Order聚合根业务逻辑测试
- 值对象验证和行为测试  
- 状态转换规则测试

**测试覆盖率要求：**
- 代码覆盖率 > 90%
- 分支覆盖率 > 85%
- 核心业务逻辑 = 100%

### 7.2 集成测试（最多加5分）

**应用服务集成测试：**
- Repository集成测试
- 事务边界测试
- 异常场景测试

## 8. 代码质量要求

### 8.1 代码规范

**命名规范：**
- 类名使用NameCase
- 方法名使用camelCase  
- 常量使用UPPER_SNAKE_CASE
- 包名使用小写字母

**注释规范：**
- 类级别JavaDoc说明
- 复杂方法的实现逻辑说明
- 业务规则的注释解释
- TODO标记的实现说明

### 8.2 设计质量

**SOLID原则遵循：**
- 单一职责原则（SRP）
- 开闭原则（OCP）
- 依赖倒置原则（DIP）

**DDD原则遵循：**
- 聚合边界清晰
- 值对象不变性
- 领域模型表达力
- 分层架构依赖关系

## 9. 提交要求

### 9.1 代码提交

**必须完成的文件：**
- [ ] Order.java（聚合根核心实现）
- [ ] OrderId.java, OrderStatus.java等值对象
- [ ] OrderApplicationService.java（应用服务）
- [ ] OrderRepository.java及其实现
- [ ] OrderController.java（REST接口）

**可选完成的文件：**
- [ ] 单元测试类
- [ ] 集成测试类
- [ ] 配置类和异常类

### 9.2 文档提交

**实现说明文档：**
- 重构思路和设计决策
- 遇到的技术难点和解决方案
- 与遗留系统的行为对比分析
- 代码改进建议和后续优化方向

### 9.3 演示要求

**代码走查：**
- 核心业务逻辑实现讲解
- 设计模式和原则应用说明
- 测试用例设计思路
- 代码质量和改进点

## 10. 常见问题FAQ

### 10.1 实现相关

**Q: 聚合根的构造函数应该是什么访问级别？**
A: 应该是private，强制使用静态工厂方法创建对象。

**Q: 值对象的equals方法应该基于什么字段？**
A: 基于所有的值字段，确保值语义的正确性。

**Q: 领域事件什么时候发布？**
A: 在聚合状态发生重要变化时立即添加事件，在应用服务中统一发布。

**Q: 异常处理应该在哪一层？**
A: 领域层抛出领域异常，应用层捕获并转换为应用异常，接口层处理HTTP相关异常。

### 10.2 设计相关

**Q: OrderItems应该设计为值对象还是实体？**
A: 值对象。它封装了订单项的集合，本身没有标识符，通过包含的值来定义相等性。

**Q: 如何保证聚合的不变性约束？**
A: 通过私有构造函数、不可变字段、业务方法中的验证逻辑来保证。

**Q: 应用服务可以包含业务逻辑吗？**
A: 不应该。应用服务只负责用例编排，具体的业务逻辑应该在领域对象中。

### 10.3 技术相关

**Q: JPA实体和聚合根是同一个类吗？**
A: 不是。JPA实体专注于持久化关注点，聚合根专注于业务逻辑。需要在Repository中进行转换。

**Q: 事务边界应该设置在哪里？**
A: 应用服务层。每个用例方法应该是一个事务边界。

**Q: 如何处理并发更新问题？**
A: 可以使用JPA的@Version注解实现乐观锁机制。

---

**评分说明：**
- 本考核采用累计扣分制，每个错误根据严重程度扣除相应分数
- 代码无法编译或运行的，该部分得分为0
- 抄袭或雷同代码将被判定为0分
- 鼓励创新和优化，优秀实现可以获得加分

**时间安排：**
- 建议完成时间：8-12小时
- 最长完成时间：3个工作日
- 提交截止时间：以具体通知为准