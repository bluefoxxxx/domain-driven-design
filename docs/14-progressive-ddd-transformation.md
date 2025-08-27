# 第十四章：渐进式DDD改造

> **章节目标**：学习在不同约束条件下的DDD改造策略，实现平滑的架构演进

## 14.1 改造策略选择框架

### 改造策略决策矩阵

不同的系统状况需要不同的改造路径。以下决策矩阵帮助选择最适合的改造策略：

| **系统特征** | **大爆炸重写** | **绞杀者模式** | **内部重构** | **混合策略** |
|------------|-------------|-------------|------------|-----------|
| **系统规模** | 小型（<10万行） | 中大型 | 任何规模 | 超大型 |
| **业务压力** | 低，充足时间 | 中等，持续交付 | 高，不能停止开发 | 极高，多产品线 |
| **团队技能** | DDD能力强 | 有专家指导 | 学习意愿强 | 技能差异大 |
| **技术债务** | 极重 | 严重 | 可控 | 部分严重 |
| **风险承受度** | 高 | 中等 | 低 | 根据模块而定 |

## 14.2 内部重构策略

### 核心思想

**内部重构策略**适用于高业务压力下的系统。核心思想是：保持现有Controller和Service的外部接口不变，逐步将内部业务逻辑抽取到DDD领域模型中。

### 实施步骤

**第一步：识别并抽取领域行为（2-3周）**

以订单折扣计算为例：

```java
// 原始的Service（外部接口保持不变）
@Service
public class OrderService {
    
    // 外部接口保持不变，确保兼容性
    public OrderDTO createOrder(CreateOrderRequest request) {
        // 1. 数据验证（逐步迁移到领域对象）
        validateOrderRequest(request);
        
        // 2. 创建领域对象（新增）
        Customer customer = customerRepository.findById(request.getCustomerId());
        List<OrderItem> orderItems = buildOrderItems(request.getItems());
        
        Order order = Order.create(
            customer.getId(),
            orderItems,
            customer.getLevel()
        );
        
        // 3. 业务逻辑执行（迁移到领域对象）
        order.applyPromotions(getActivePromotions());
        
        // 4. 持久化（保持现有方式）
        OrderEntity savedEntity = orderRepository.save(order.toEntity());
        
        // 5. 返回DTO（保持外部兼容性）
        return OrderDTO.fromEntity(savedEntity);
    }
    
    // 其他方法逐步重构...
}

// 新引入的领域对象
public class Order {
    private OrderId id;
    private CustomerId customerId;
    private List<OrderItem> items;
    private Money totalAmount;
    private OrderStatus status;
    
    // 工厂方法封装创建逻辑
    public static Order create(
        CustomerId customerId,
        List<OrderItem> items,
        CustomerLevel customerLevel
    ) {
        Order order = new Order();
        order.id = OrderId.generate();
        order.customerId = customerId;
        order.items = new ArrayList<>(items);
        order.calculateTotal(customerLevel);
        order.status = OrderStatus.PENDING;
        return order;
    }
    
    // 业务逻辑从Service迁移到领域对象
    public void applyPromotions(List<Promotion> promotions) {
        Money originalAmount = this.totalAmount;
        
        for (Promotion promotion : promotions) {
            if (promotion.isApplicable(this)) {
                this.totalAmount = promotion.apply(this.totalAmount);
            }
        }
        
        // 业务不变量检查
        if (totalAmount.isNegative()) {
            throw new IllegalStateException("订单总金额不能为负");
        }
    }
    
    // 领域对象与持久化对象的转换
    public OrderEntity toEntity() {
        OrderEntity entity = new OrderEntity();
        entity.setId(this.id.getValue());
        entity.setCustomerId(this.customerId.getValue());
        entity.setTotalAmount(this.totalAmount.getAmount());
        entity.setStatus(this.status.name());
        // 设置其他属性...
        return entity;
    }
}
```

**第二步：逐步引入值对象（2-4周）**

将原始类型包装为有意义的值对象：

```java
// 原始代码中的原始类型
public class OrderService {
    public void updateOrderAmount(Long orderId, BigDecimal amount, String currency) {
        // 大量的参数验证逻辑
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("金额必须大于0");
        }
        if (currency == null || currency.trim().isEmpty()) {
            throw new IllegalArgumentException("货币不能为空");
        }
        // 更多验证...
    }
}

// 引入值对象后
public class OrderService {
    public void updateOrderAmount(OrderId orderId, Money amount) {
        // 验证逻辑封装在值对象中，代码更清晰
        Order order = orderRepository.findById(orderId);
        order.updateAmount(amount);
        orderRepository.save(order);
    }
}

// Money值对象封装了金额的业务规则
public record Money(BigDecimal amount, Currency currency) {
    public Money {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("金额必须大于0");
        }
        if (currency == null) {
            throw new IllegalArgumentException("货币不能为空");
        }
        // 确保精度
        if (amount.scale() > 2) {
            amount = amount.setScale(2, RoundingMode.HALF_UP);
        }
    }
    
    public Money add(Money other) {
        ensureSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }
    
    public Money multiply(double factor) {
        return new Money(
            this.amount.multiply(BigDecimal.valueOf(factor)), 
            this.currency
        );
    }
    
    private void ensureSameCurrency(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("货币类型不匹配");
        }
    }
}
```

**第三步：提取领域服务（3-4周）**

将跨聚合的业务逻辑抽取为领域服务：

```java
// 原始Service中的复杂业务逻辑
@Service
public class OrderService {
    public void processOrderPayment(Long orderId, Long paymentId) {
        // 复杂的跨对象协调逻辑
        OrderEntity order = orderDao.findById(orderId);
        PaymentEntity payment = paymentDao.findById(paymentId);
        CustomerEntity customer = customerDao.findById(order.getCustomerId());
        
        // 复杂的业务规则判断
        if (payment.getAmount().compareTo(order.getTotalAmount()) != 0) {
            throw new BusinessException("支付金额与订单金额不匹配");
        }
        
        if (customer.getCreditLimit().compareTo(order.getTotalAmount()) < 0) {
            throw new BusinessException("客户信用额度不足");
        }
        
        // 更新状态的复杂逻辑
        order.setStatus("PAID");
        payment.setStatus("COMPLETED");
        customer.setCreditUsed(customer.getCreditUsed().add(order.getTotalAmount()));
        
        // 保存更改
        orderDao.save(order);
        paymentDao.save(payment);
        customerDao.save(customer);
    }
}

// 重构后：使用领域服务协调多个聚合
@Service
public class OrderService {
    private final OrderPaymentService orderPaymentService; // 领域服务
    
    public void processOrderPayment(Long orderId, Long paymentId) {
        OrderId orderIdVO = new OrderId(orderId);
        PaymentId paymentIdVO = new PaymentId(paymentId);
        
        // 业务逻辑委托给领域服务
        orderPaymentService.processPayment(orderIdVO, paymentIdVO);
    }
}

// 领域服务封装复杂的跨聚合业务规则
@DomainService
public class OrderPaymentService {
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    
    @Transactional
    public void processPayment(OrderId orderId, PaymentId paymentId) {
        // 1. 加载聚合
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException("订单不存在"));
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new PaymentNotFoundException("支付记录不存在"));
        Customer customer = customerRepository.findById(order.getCustomerId())
            .orElseThrow(() -> new CustomerNotFoundException("客户不存在"));
        
        // 2. 业务规则验证（封装在领域服务中）
        validatePaymentAmount(order, payment);
        validateCustomerCreditLimit(customer, order);
        
        // 3. 执行业务操作（调用聚合的业务方法）
        order.confirmPayment(payment);
        customer.consumeCredit(order.getTotalAmount());
        
        // 4. 持久化
        orderRepository.save(order);
        customerRepository.save(customer);
        
        // 5. 发布领域事件
        DomainEventPublisher.publish(
            new OrderPaymentConfirmed(orderId, paymentId, order.getTotalAmount())
        );
    }
    
    private void validatePaymentAmount(Order order, Payment payment) {
        if (!order.getTotalAmount().equals(payment.getAmount())) {
            throw new PaymentAmountMismatchException("支付金额与订单金额不匹配");
        }
    }
    
    private void validateCustomerCreditLimit(Customer customer, Order order) {
        if (!customer.canConsumeCredit(order.getTotalAmount())) {
            throw new InsufficientCreditException("客户信用额度不足");
        }
    }
}
```

## 14.3 混合策略：分模块改造

### 核心域优先策略

对于超大型系统，采用"混合策略"：核心域进行深度DDD改造，支撑域和通用域保持现有架构。

**核心域识别矩阵：**

| **业务模块** | **业务价值** | **变更频率** | **复杂度** | **DDD改造优先级** |
|------------|------------|------------|----------|----------------|
| 订单处理 | 高 | 高 | 高 | 🔴 最高优先级 |
| 商品目录 | 高 | 中 | 中 | 🟡 中等优先级 |
| 价格引擎 | 高 | 高 | 高 | 🔴 最高优先级 |
| 用户管理 | 中 | 低 | 低 | 🟢 保持MVC |
| 报表统计 | 低 | 低 | 中 | 🟢 保持MVC |

### 跨架构模块协作

**为MVC模块创建适配器：**

```java
// 适配器使MVC模块能与DDD模块协作
@Component
public class OrderInventoryAdapter {
    private final OrderDomainService orderDomainService; // DDD模块
    private final LegacyInventoryService legacyInventoryService; // MVC模块
    
    public void processOrderInventoryCheck(OrderId orderId) {
        // 1. 从DDD模块获取订单信息
        Order order = orderDomainService.getOrder(orderId);
        
        // 2. 转换为MVC模块能理解的格式
        List<InventoryCheckRequest> requests = order.getItems()
            .stream()
            .map(item -> new InventoryCheckRequest(
                item.getProductId().getValue(),
                item.getQuantity()
            ))
            .collect(toList());
        
        // 3. 调用MVC模块的库存服务
        InventoryCheckResult result = legacyInventoryService.checkInventory(requests);
        
        // 4. 将结果转换回DDD格式并更新领域对象
        if (result.isAllAvailable()) {
            order.confirmInventoryAvailable();
        } else {
            order.markInventoryInsufficient(result.getUnavailableItems());
        }
        
        // 5. 保存更新后的订单
        orderRepository.save(order);
    }
}
```

**通过事件实现解耦：**

```java
// MVC模块通过事件响应DDD模块
@Component
public class LegacyInventoryUpdater {
    
    @EventListener
    public void handleOrderPlaced(OrderPlaced event) {
        // MVC库存模块响应DDD订单事件
        for (OrderItem item : event.getItems()) {
            legacyInventoryDao.reduceStock(
                item.getProductId().getValue(),
                item.getQuantity()
            );
        }
    }
    
    @EventListener
    public void handleOrderCancelled(OrderCancelled event) {
        // 订单取消时恢复库存
        for (OrderItem item : event.getItems()) {
            legacyInventoryDao.restoreStock(
                item.getProductId().getValue(),
                item.getQuantity()
            );
        }
    }
}
```

## 14.4 团队能力建设

### 渐进式培训计划

**三阶段能力建设：**

1. **理论学习阶段（4-6周）**
   - DDD核心概念培训
   - 代码示例分析
   - 设计模式学习

2. **实践应用阶段（8-12周）**  
   - 结对编程实践
   - Code Review强化
   - 小型项目练习

3. **技能固化阶段（持续）**
   - 定期技术分享
   - 最佳实践总结
   - 跨团队知识传播

### 团队能力评估矩阵

| **团队成员** | **当前能力** | **目标能力** | **培养措施** | **时间计划** |
|------------|------------|------------|------------|------------|
| 架构师 | 全面掌握 | DDD专家 | 深度实践，指导他人 | 3-6个月 |
| 高级开发 | 部分了解 | DDD实践者 | 系统培训，项目实践 | 6-9个月 |
| 中级开发 | 基础扎实 | DDD理解者 | 理论学习，简单实践 | 6-12个月 |
| 初级开发 | 学习能力强 | MVC到DDD过渡 | 观摩学习，基础培训 | 12个月以上 |

### 实践技能评估标准

**技能评估检查清单：**

**基础理解（初级）：**
- [ ] 能区分实体和值对象
- [ ] 理解聚合的概念
- [ ] 掌握基本的领域建模

**实践应用（中级）：**
- [ ] 能设计简单的聚合
- [ ] 掌握领域事件的使用
- [ ] 能进行领域服务的抽取

**架构设计（高级）：**
- [ ] 能识别限界上下文
- [ ] 掌握上下文映射模式
- [ ] 能设计复杂的领域模型

## 14.5 渐进式改造的成功要素

### 管理层支持

**获得管理层支持的关键：**

1. **量化改造价值**
   - 开发效率提升预期
   - 维护成本降低估算
   - 系统稳定性改善指标

2. **风险控制承诺**
   - 业务功能零中断
   - 明确的回滚预案
   - 渐进式交付保证

3. **阶段性成果展示**
   - 定期进度汇报
   - 具体改进成果
   - 团队能力提升

### 技术债务管理

**建立技术债务追踪机制：**

```java
@Component
public class TechnicalDebtTracker {
    
    public TechnicalDebtReport generateReport() {
        return TechnicalDebtReport.builder()
            .codeSmellCount(countCodeSmells())
            .cycComplexity(calculateCyclomaticComplexity())
            .testCoverage(calculateTestCoverage())
            .duplicationRatio(calculateCodeDuplication())
            .refactoringProgress(calculateRefactoringProgress())
            .build();
    }
    
    public List<RefactoringRecommendation> getRefactoringRecommendations() {
        List<RefactoringRecommendation> recommendations = new ArrayList<>();
        
        // 基于代码分析提供重构建议
        if (hasLargeClasses()) {
            recommendations.add(new RefactoringRecommendation(
                "拆分大类",
                "发现多个超过500行的类，建议按职责拆分",
                Priority.HIGH
            ));
        }
        
        if (hasDeepInheritance()) {
            recommendations.add(new RefactoringRecommendation(
                "简化继承层次",
                "继承层次过深，考虑使用组合替代继承",
                Priority.MEDIUM
            ));
        }
        
        return recommendations;
    }
}
```

### 持续改进机制

**建立改进反馈循环：**

1. **定期回顾会议**：每两周回顾改造进展
2. **代码质量度量**：持续监控代码质量指标
3. **团队反馈收集**：收集开发过程中的问题和建议
4. **最佳实践积累**：总结和分享成功经验

## 自我检测

1. **策略选择题**：给定一个包含用户管理、订单处理、支付处理、报表系统四个模块的电商系统，业务压力中等，团队DDD了解有限，如何制定改造策略？

2. **设计题**：设计一个适配器，使传统的MVC库存模块能够与新的DDD订单模块协作，处理订单创建时的库存扣减。

3. **实施题**：制定一个6个月的团队DDD能力建设计划，包括培训内容、实践项目和能力评估标准。

渐进式改造需要平衡理想与现实，既要保持系统的稳定运行，又要持续推进架构的演进。通过合理的策略选择和有序的实施步骤，可以在最小化风险的前提下实现DDD的成功落地。