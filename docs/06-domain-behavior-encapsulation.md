# 领域行为封装：领域服务与领域事件

## 📖 本章概览

在前面的章节中，我们学会了用实体、值对象和聚合来构建充血的领域模型。但在实际业务中，总有一些行为不属于任何单一的对象，或者涉及多个聚合的协作。同时，当一个业务操作完成后，系统的其他部分可能需要对此做出响应。

这就引出了DDD战术设计的两个重要概念：**领域服务**用于处理那些"无家可归"的业务逻辑，**领域事件**用于在聚合间进行解耦的通信。它们共同构成了领域行为封装的完整解决方案。

## 🎯 学习目标

- 理解领域服务存在的必要性和应用场景
- 掌握如何识别和设计领域服务
- 理解领域事件的本质和价值
- 学会使用领域事件实现聚合间的解耦
- 掌握事件驱动架构的基本设计模式

---

## 1. 领域服务：为无家可归的逻辑安家

### 1.1 什么时候需要领域服务

在理想情况下，所有的业务逻辑都应该放在实体或值对象中。但现实中，总有一些业务逻辑不适合放在任何单一的对象里：

#### 场景1：涉及多个聚合的操作
**银行转账**：
- 这个操作涉及两个Account聚合
- 不应该把转账逻辑放在其中任何一个Account中
- 需要一个中立的服务来协调

#### 场景2：复杂的业务计算
**保险费率计算**：
- 需要考虑客户年龄、健康状况、保险历史等多个因素
- 计算逻辑复杂，不属于任何单一实体
- 计算规则可能需要独立变化

#### 场景3：外部系统集成
**信用评估**：
- 需要调用外部征信系统
- 整合多个数据源进行综合评估
- 不应该污染核心实体的纯净性

### 1.2 领域服务 vs 应用服务

这是一个容易混淆的概念，让我们明确区分：

| 方面 | 领域服务 | 应用服务 |
|------|----------|----------|
| **位置** | 领域层 | 应用层 |
| **职责** | 核心业务逻辑 | 用例协调 |
| **依赖** | 只依赖领域对象 | 协调多个领域服务 |
| **变化原因** | 业务规则变化 | 用例流程变化 |
| **示例** | 风险评估算法 | 订单处理流程 |

**生活化理解**：
- **领域服务**：像专业的医生，专注于诊断和治疗（核心业务逻辑）
- **应用服务**：像医院的导诊台，协调患者看不同的科室（用例流程）

### 1.3 设计领域服务的原则

#### 原则1：无状态
领域服务本身不应该保存状态，所有的状态都应该存在于领域对象中。

**错误示例**：
```java
// 错误：服务有状态
public class TransferService {
    private Account fromAccount; // 不应该在服务中保存状态
    private Account toAccount;
    
    public void setAccounts(Account from, Account to) {
        this.fromAccount = from;
        this.toAccount = to;
    }
    
    public void execute(Money amount) {
        // 使用实例变量...
    }
}
```

**正确示例**：
```java
// 正确：服务无状态，接收参数并操作
public class TransferService {
    
    public TransferResult transfer(Account fromAccount, Account toAccount, Money amount) {
        // 验证转账条件
        validateTransfer(fromAccount, toAccount, amount);
        
        // 执行转账
        fromAccount.debit(amount);
        toAccount.credit(amount);
        
        // 返回结果
        return TransferResult.success(generateTransactionId());
    }
    
    private void validateTransfer(Account from, Account to, Money amount) {
        if (from.equals(to)) {
            throw new SameAccountTransferException();
        }
        
        if (!from.canDebit(amount)) {
            throw new InsufficientBalanceException();
        }
        
        if (!to.canCredit(amount)) {
            throw new AccountLimitExceededException();
        }
    }
}
```

#### 原则2：使用通用语言
服务和方法的命名应该直接来自业务专家的语言。

**实际案例：保险领域**
```java
public class RiskAssessmentService {
    
    // 使用业务语言命名
    public RiskLevel assessApplicantRisk(InsuranceApplication application) {
        RiskFactor ageFactor = calculateAgeFactor(application.getApplicant().getAge());
        RiskFactor healthFactor = calculateHealthFactor(application.getHealthDeclaration());
        RiskFactor occupationFactor = calculateOccupationFactor(application.getApplicant().getOccupation());
        
        return combineRiskFactors(ageFactor, healthFactor, occupationFactor);
    }
    
    // 子方法也使用业务概念
    private RiskFactor calculateAgeFactor(Age age) {
        if (age.isUnder(25)) {
            return RiskFactor.HIGH; // 年轻司机风险高
        } else if (age.isBetween(25, 60)) {
            return RiskFactor.MEDIUM;
        } else {
            return RiskFactor.HIGH; // 老年司机风险高
        }
    }
    
    private RiskLevel combineRiskFactors(RiskFactor... factors) {
        // 业务规则：任何一个因子是高风险，整体就是高风险
        boolean hasHighRisk = Arrays.stream(factors)
            .anyMatch(factor -> factor == RiskFactor.HIGH);
            
        if (hasHighRisk) {
            return RiskLevel.HIGH;
        }
        
        // 其他组合逻辑...
        return RiskLevel.MEDIUM;
    }
}
```

#### 原则3：依赖抽象而非具体实现
领域服务可以依赖其他领域服务或仓储，但应该通过接口依赖。

```java
public class LoanApprovalService {
    
    private final CreditScoreService creditScoreService;
    private final RiskAssessmentService riskAssessmentService;
    private final ApplicantRepository applicantRepository;
    
    // 构造函数注入依赖
    public LoanApprovalService(CreditScoreService creditScoreService,
                              RiskAssessmentService riskAssessmentService,
                              ApplicantRepository applicantRepository) {
        this.creditScoreService = creditScoreService;
        this.riskAssessmentService = riskAssessmentService;
        this.applicantRepository = applicantRepository;
    }
    
    public LoanDecision evaluateLoanApplication(LoanApplication application) {
        // 加载申请人信息
        Applicant applicant = applicantRepository.findById(application.getApplicantId())
            .orElseThrow(() -> new ApplicantNotFoundException());
        
        // 获取信用评分
        CreditScore creditScore = creditScoreService.calculateCreditScore(applicant);
        
        // 评估风险
        RiskLevel riskLevel = riskAssessmentService.assessRisk(application, applicant);
        
        // 做出决策
        return decideLoanApproval(application, creditScore, riskLevel);
    }
    
    private LoanDecision decideLoanApproval(LoanApplication application, 
                                          CreditScore creditScore, 
                                          RiskLevel riskLevel) {
        // 业务决策逻辑
        if (creditScore.isBelow(600)) {
            return LoanDecision.reject("信用分数过低");
        }
        
        if (riskLevel == RiskLevel.HIGH) {
            return LoanDecision.reject("风险过高");
        }
        
        // 根据风险调整利率
        InterestRate adjustedRate = calculateAdjustedRate(application.getRequestedRate(), riskLevel);
        
        return LoanDecision.approve(adjustedRate);
    }
}
```

---

## 2. 领域事件：聚合间的优雅通信

### 2.1 什么是领域事件

**领域事件（Domain Event）**是领域中发生的重要业务事实的记录。它描述了过去已经发生的事情，通常用过去时命名。

**特征**：
- **过去发生的事实**：事件描述已经完成的状态变更
- **业务相关**：事件反映重要的业务概念，而不是技术操作
- **不可变**：事件一旦发生就不能修改
- **可以被多方关注**：不同的聚合可以对同一事件做出不同的响应

**生活中的类比**：
领域事件就像新闻播报：
- **新闻事实**："某某公司股价上涨10%"（OrderPlaced）
- **多方关注**：投资者可能买入，分析师可能研究，媒体可能报道
- **各自响应**：不同的人基于同一条新闻做出不同的行动

### 2.2 领域事件的价值

#### 价值1：聚合间解耦
不使用事件时的紧耦合：
```java
// 紧耦合的设计
public class OrderService {
    private InventoryService inventoryService;
    private CustomerService customerService;
    private NotificationService notificationService;
    private RecommendationService recommendationService;
    
    public void createOrder(CreateOrderRequest request) {
        // 1. 创建订单
        Order order = Order.create(request);
        orderRepository.save(order);
        
        // 2. 同步调用所有相关服务
        inventoryService.reduceStock(order.getItems());
        customerService.updatePurchaseHistory(order.getCustomerId());
        notificationService.sendOrderConfirmation(order);
        recommendationService.updateRecommendations(order.getCustomerId());
        
        // 如果任何一个服务失败，整个操作都会失败
        // 如果需要新增处理逻辑，必须修改这个方法
    }
}
```

使用事件后的松耦合：
```java
// 使用事件的松耦合设计
public class OrderService {
    private DomainEventPublisher eventPublisher;
    
    public void createOrder(CreateOrderRequest request) {
        // 1. 创建订单
        Order order = Order.create(request);
        orderRepository.save(order);
        
        // 2. 发布事件，让关心的人自己处理
        eventPublisher.publish(new OrderPlaced(
            order.getId(), 
            order.getCustomerId(), 
            order.getItems(),
            order.getTotalAmount()
        ));
        
        // 订单创建逻辑完全独立，无需知道后续处理
    }
}
```

#### 价值2：支持最终一致性
在分布式系统中，不可能所有操作都在同一个事务中完成。事件驱动支持最终一致性：

```java
// 事件处理器们独立处理
@EventHandler
public class InventoryEventHandler {
    public void handle(OrderPlaced event) {
        // 减少库存，如果失败可以重试
        inventoryService.reduceStock(event.getOrderItems());
    }
}

@EventHandler
public class CustomerEventHandler {
    public void handle(OrderPlaced event) {
        // 更新客户信息，独立的事务
        customerService.recordPurchase(event.getCustomerId(), event.getTotalAmount());
    }
}

@EventHandler
public class NotificationEventHandler {
    public void handle(OrderPlaced event) {
        // 发送通知，可以异步处理
        notificationService.sendOrderConfirmation(event.getOrderId());
    }
}
```

#### 价值3：业务可扩展性
新的业务需求可以通过新增事件处理器来实现，无需修改现有代码：

```java
// 新增需求：订单完成后增加积分
@EventHandler
public class LoyaltyPointsEventHandler {
    public void handle(OrderPlaced event) {
        // 新的业务逻辑，不影响现有代码
        loyaltyService.addPoints(event.getCustomerId(), calculatePoints(event.getTotalAmount()));
    }
}
```

### 2.3 设计领域事件

#### 设计原则1：事件是事实，不是命令
**错误**：使用命令式命名
- `ReduceInventory`（减少库存） - 这是命令
- `SendNotification`（发送通知） - 这是命令

**正确**：使用过去时命名
- `OrderPlaced`（订单已下达） - 这是事实
- `PaymentProcessed`（支付已处理） - 这是事实
- `CustomerRegistered`（客户已注册） - 这是事实

#### 设计原则2：包含足够的业务信息
事件应该包含处理器需要的所有关键信息，避免额外的数据库查询：

```java
// 设计良好的事件
public record OrderPlaced(
    OrderId orderId,
    CustomerId customerId,
    List<OrderItem> items,
    Money totalAmount,
    Address shippingAddress,
    Instant placedAt
) implements DomainEvent {
    
    // 事件包含了处理器可能需要的所有关键信息
    // 处理器无需再次查询数据库获取订单详情
}
```

#### 设计原则3：版本化考虑
事件结构可能会随着业务演进而变化，需要考虑版本兼容性：

```java
public sealed interface OrderEvent permits OrderPlacedV1, OrderPlacedV2 {
    OrderId orderId();
    Instant occurredAt();
}

// 原始版本
public record OrderPlacedV1(
    OrderId orderId,
    CustomerId customerId,
    Money totalAmount,
    Instant occurredAt
) implements OrderEvent { }

// 演进版本：增加了配送信息
public record OrderPlacedV2(
    OrderId orderId,
    CustomerId customerId,
    Money totalAmount,
    Address shippingAddress,
    DeliveryPreference deliveryPreference,
    Instant occurredAt
) implements OrderEvent { }
```

---

## 3. 事件驱动架构模式

### 3.1 事件的生命周期

```mermaid
graph LR
    A[聚合状态变更] --> B[产生事件]
    B --> C[发布事件]
    C --> D[事件处理器]
    D --> E[业务响应]
    E --> F[可能产生新事件]
```

### 3.2 事件发布策略

#### 策略1：同步发布
事件在同一个事务中立即发布：

```java
@Service
public class OrderService {
    
    @Transactional
    public void createOrder(CreateOrderRequest request) {
        // 1. 业务操作
        Order order = Order.create(request);
        orderRepository.save(order);
        
        // 2. 在同一个事务中发布事件
        eventPublisher.publish(new OrderPlaced(order.getId(), order.getCustomerId()));
        
        // 如果事件处理失败，整个事务回滚
    }
}
```

**优点**：强一致性保证
**缺点**：性能影响，失败时影响主流程

#### 策略2：异步发布
事件在事务提交后异步发布：

```java
@Service
public class OrderService {
    
    @Transactional
    public void createOrder(CreateOrderRequest request) {
        // 1. 业务操作
        Order order = Order.create(request);
        orderRepository.save(order);
        
        // 2. 事务提交后异步发布
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    eventPublisher.publishAsync(new OrderPlaced(order.getId(), order.getCustomerId()));
                }
            }
        );
    }
}
```

**优点**：不影响主流程性能
**缺点**：可能丢失事件（如果发布失败）

#### 策略3：事件存储模式
先将事件持久化，再异步发布：

```java
@Service
public class OrderService {
    
    @Transactional
    public void createOrder(CreateOrderRequest request) {
        // 1. 业务操作
        Order order = Order.create(request);
        orderRepository.save(order);
        
        // 2. 将事件保存到数据库
        DomainEvent event = new OrderPlaced(order.getId(), order.getCustomerId());
        eventStore.store(event);
        
        // 3. 事务提交后，由后台任务发布事件
    }
}

// 后台事件发布器
@Component
public class EventPublisher {
    
    @Scheduled(fixedDelay = 1000)
    public void publishPendingEvents() {
        List<StoredEvent> pendingEvents = eventStore.findUnpublishedEvents();
        
        for (StoredEvent storedEvent : pendingEvents) {
            try {
                messagePublisher.publish(storedEvent.getEvent());
                eventStore.markAsPublished(storedEvent.getId());
            } catch (Exception e) {
                // 记录错误，下次重试
                log.error("Failed to publish event: " + storedEvent.getId(), e);
            }
        }
    }
}
```

**优点**：确保事件不丢失，支持重试
**缺点**：实现复杂，事件发布有延迟

### 3.3 事件处理模式

#### 模式1：简单事件处理
```java
@EventHandler
public class OrderNotificationHandler {
    
    private final EmailService emailService;
    private final CustomerRepository customerRepository;
    
    @Async
    public void handle(OrderPlaced event) {
        try {
            Customer customer = customerRepository.findById(event.customerId())
                .orElseThrow(() -> new CustomerNotFoundException());
            
            emailService.sendOrderConfirmation(customer.getEmail(), event.orderId());
            
        } catch (Exception e) {
            log.error("Failed to send order confirmation for order: " + event.orderId(), e);
            // 可以考虑重试或死信队列
        }
    }
}
```

#### 模式2：Saga模式处理复杂流程
当一个业务流程涉及多个聚合和多个步骤时，可以使用Saga模式：

```java
// 订单处理Saga
@Component
public class OrderProcessingSaga {
    
    private final PaymentService paymentService;
    private final InventoryService inventoryService;
    private final ShippingService shippingService;
    
    @EventHandler
    public void handle(OrderPlaced event) {
        // 启动支付流程
        paymentService.processPayment(event.orderId(), event.totalAmount());
    }
    
    @EventHandler
    public void handle(PaymentProcessed event) {
        // 支付成功后，预留库存
        inventoryService.reserveItems(event.orderId());
    }
    
    @EventHandler
    public void handle(ItemsReserved event) {
        // 库存预留成功后，安排发货
        shippingService.arrangeShipping(event.orderId());
    }
    
    @EventHandler
    public void handle(PaymentFailed event) {
        // 支付失败，取消订单
        orderService.cancelOrder(event.orderId(), "Payment failed");
    }
    
    @EventHandler
    public void handle(InventoryReservationFailed event) {
        // 库存预留失败，退款并取消订单
        paymentService.refund(event.orderId());
        orderService.cancelOrder(event.orderId(), "Insufficient inventory");
    }
}
```

---

## 4. 实际应用案例

### 4.1 电商订单处理系统

让我们看一个完整的电商订单处理系统如何使用领域服务和领域事件：

**领域服务设计**：
```java
// 价格计算服务
@Service
public class PricingService {
    
    private final PromotionRepository promotionRepository;
    private final TaxCalculationService taxCalculationService;
    
    public OrderPricing calculateOrderPricing(Customer customer, 
                                            List<OrderItem> items, 
                                            Address shippingAddress) {
        
        // 1. 计算商品总价
        Money itemsTotal = calculateItemsTotal(items);
        
        // 2. 应用促销优惠
        List<Discount> discounts = applyPromotions(customer, items);
        Money discountTotal = calculateDiscountTotal(discounts);
        
        // 3. 计算税费
        Money taxAmount = taxCalculationService.calculateTax(itemsTotal.subtract(discountTotal), shippingAddress);
        
        // 4. 计算运费
        Money shippingCost = calculateShippingCost(items, shippingAddress);
        
        return new OrderPricing(itemsTotal, discounts, taxAmount, shippingCost);
    }
    
    private List<Discount> applyPromotions(Customer customer, List<OrderItem> items) {
        List<Promotion> applicablePromotions = promotionRepository.findApplicablePromotions(
            customer.getId(), 
            items.stream().map(OrderItem::getProductId).collect(Collectors.toList())
        );
        
        return applicablePromotions.stream()
            .map(promotion -> promotion.calculateDiscount(items))
            .filter(discount -> discount.getAmount().isPositive())
            .collect(Collectors.toList());
    }
}

// 库存验证服务
@Service
public class InventoryValidationService {
    
    private final InventoryRepository inventoryRepository;
    
    public ValidationResult validateAvailability(List<OrderItem> items) {
        List<String> unavailableItems = new ArrayList<>();
        
        for (OrderItem item : items) {
            Inventory inventory = inventoryRepository.findByProductId(item.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(item.getProductId()));
            
            if (!inventory.hasAvailableStock(item.getQuantity())) {
                unavailableItems.add(item.getProductId().toString());
            }
        }
        
        return unavailableItems.isEmpty() 
            ? ValidationResult.success()
            : ValidationResult.failure("库存不足的商品: " + String.join(", ", unavailableItems));
    }
}
```

**事件定义**：
```java
public sealed interface OrderEvent permits OrderPlaced, OrderPaid, OrderShipped, OrderCancelled {
    OrderId orderId();
    Instant occurredAt();
}

public record OrderPlaced(
    OrderId orderId,
    CustomerId customerId,
    List<OrderItem> items,
    Money totalAmount,
    Address shippingAddress,
    Instant occurredAt
) implements OrderEvent { }

public record OrderPaid(
    OrderId orderId,
    PaymentId paymentId,
    Money paidAmount,
    PaymentMethod paymentMethod,
    Instant occurredAt
) implements OrderEvent { }

public record OrderShipped(
    OrderId orderId,
    TrackingNumber trackingNumber,
    ShippingCarrier carrier,
    Instant occurredAt
) implements OrderEvent { }
```

**事件处理器**：
```java
@Component
public class InventoryEventHandler {
    
    private final InventoryService inventoryService;
    
    @EventHandler
    @Transactional
    public void handle(OrderPlaced event) {
        // 预留库存
        inventoryService.reserveItems(event.orderId(), event.items());
    }
    
    @EventHandler
    @Transactional
    public void handle(OrderCancelled event) {
        // 释放预留的库存
        inventoryService.releaseReservation(event.orderId());
    }
    
    @EventHandler
    @Transactional
    public void handle(OrderShipped event) {
        // 从预留转为实际出库
        inventoryService.confirmReservation(event.orderId());
    }
}

@Component
public class CustomerAnalyticsHandler {
    
    private final CustomerAnalyticsService analyticsService;
    
    @EventHandler
    @Async
    public void handle(OrderPlaced event) {
        // 更新客户购买行为分析
        analyticsService.recordPurchaseBehavior(
            event.customerId(), 
            event.items(), 
            event.totalAmount()
        );
    }
    
    @EventHandler
    @Async
    public void handle(OrderPaid event) {
        // 更新客户支付偏好分析
        analyticsService.recordPaymentPreference(
            event.orderId(), 
            event.paymentMethod()
        );
    }
}
```

---

## 5. 测试策略

### 5.1 测试领域服务

```java
public class PricingServiceTest {
    
    private PricingService pricingService;
    private PromotionRepository mockPromotionRepository;
    private TaxCalculationService mockTaxService;
    
    @BeforeEach
    void setUp() {
        mockPromotionRepository = mock(PromotionRepository.class);
        mockTaxService = mock(TaxCalculationService.class);
        pricingService = new PricingService(mockPromotionRepository, mockTaxService);
    }
    
    @Test
    void shouldCalculateOrderPricingWithDiscounts() {
        // Given
        Customer customer = createTestCustomer();
        List<OrderItem> items = createTestItems();
        Address address = createTestAddress();
        
        Promotion promotion = createTestPromotion("10% off", 0.1);
        when(mockPromotionRepository.findApplicablePromotions(any(), any()))
            .thenReturn(List.of(promotion));
        
        when(mockTaxService.calculateTax(any(), any()))
            .thenReturn(Money.of(10, "USD"));
        
        // When
        OrderPricing pricing = pricingService.calculateOrderPricing(customer, items, address);
        
        // Then
        assertThat(pricing.getItemsTotal()).isEqualTo(Money.of(100, "USD"));
        assertThat(pricing.getDiscountTotal()).isEqualTo(Money.of(10, "USD"));
        assertThat(pricing.getTaxAmount()).isEqualTo(Money.of(10, "USD"));
        assertThat(pricing.getFinalTotal()).isEqualTo(Money.of(100, "USD")); // 100 - 10 + 10
    }
    
    @Test
    void shouldCalculateCorrectPricingWhenNoPromotionsApply() {
        // Given
        Customer customer = createTestCustomer();
        List<OrderItem> items = createTestItems();
        Address address = createTestAddress();
        
        when(mockPromotionRepository.findApplicablePromotions(any(), any()))
            .thenReturn(Collections.emptyList());
        
        when(mockTaxService.calculateTax(any(), any()))
            .thenReturn(Money.of(10, "USD"));
        
        // When
        OrderPricing pricing = pricingService.calculateOrderPricing(customer, items, address);
        
        // Then
        assertThat(pricing.getDiscounts()).isEmpty();
        assertThat(pricing.getFinalTotal()).isEqualTo(Money.of(110, "USD")); // 100 + 10
    }
}
```

### 5.2 测试事件处理

```java
public class InventoryEventHandlerTest {
    
    private InventoryEventHandler handler;
    private InventoryService mockInventoryService;
    
    @BeforeEach
    void setUp() {
        mockInventoryService = mock(InventoryService.class);
        handler = new InventoryEventHandler(mockInventoryService);
    }
    
    @Test
    void shouldReserveItemsWhenOrderPlaced() {
        // Given
        OrderId orderId = OrderId.generate();
        List<OrderItem> items = createTestItems();
        OrderPlaced event = new OrderPlaced(
            orderId,
            CustomerId.generate(),
            items,
            Money.of(100, "USD"),
            createTestAddress(),
            Instant.now()
        );
        
        // When
        handler.handle(event);
        
        // Then
        verify(mockInventoryService).reserveItems(orderId, items);
    }
    
    @Test
    void shouldReleaseReservationWhenOrderCancelled() {
        // Given
        OrderId orderId = OrderId.generate();
        OrderCancelled event = new OrderCancelled(orderId, "Customer request", Instant.now());
        
        // When
        handler.handle(event);
        
        // Then
        verify(mockInventoryService).releaseReservation(orderId);
    }
}
```

### 5.3 集成测试：端到端事件流

```java
@SpringBootTest
@Transactional
public class OrderProcessingIntegrationTest {
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private TestEventListener testEventListener;
    
    @Test
    void shouldPublishEventsInCorrectOrderWhenProcessingOrder() {
        // Given
        CreateOrderRequest request = createTestOrderRequest();
        
        // When
        OrderId orderId = orderService.createOrder(request);
        
        // Wait for async event processing
        await().atMost(5, SECONDS).untilAsserted(() -> {
            // Then
            List<DomainEvent> publishedEvents = testEventListener.getPublishedEvents();
            
            assertThat(publishedEvents).hasSize(1);
            assertThat(publishedEvents.get(0)).isInstanceOf(OrderPlaced.class);
            
            OrderPlaced orderPlaced = (OrderPlaced) publishedEvents.get(0);
            assertThat(orderPlaced.orderId()).isEqualTo(orderId);
        });
    }
}

@TestComponent
public class TestEventListener {
    
    private final List<DomainEvent> publishedEvents = new ArrayList<>();
    
    @EventHandler
    public void handle(DomainEvent event) {
        publishedEvents.add(event);
    }
    
    public List<DomainEvent> getPublishedEvents() {
        return new ArrayList<>(publishedEvents);
    }
    
    public void clear() {
        publishedEvents.clear();
    }
}
```

---

## 📝 自我检测

### 检测题1：领域服务识别
以下业务逻辑应该放在哪里？

**A. 计算订单总金额**
- a) Order实体内部
- b) OrderService领域服务
- c) OrderApplicationService应用服务

**B. 验证用户密码强度**
- a) User实体内部
- b) PasswordValidationService领域服务
- c) UserRegistrationService应用服务

**C. 银行转账操作**
- a) Account实体内部
- b) TransferService领域服务
- c) BankingApplicationService应用服务

### 检测题2：事件设计
为一个在线图书馆系统设计领域事件，涉及以下业务场景：
- 用户借阅图书
- 图书到期提醒
- 用户还书
- 图书损坏报告

请设计相应的领域事件。

### 检测题3：事件处理设计
对于"用户下单购买课程"这个场景，可能需要以下后续处理：
- 发送确认邮件
- 更新用户学习历史
- 推荐相关课程
- 更新销售统计

请设计事件和对应的事件处理器。

### 答案与解析

**检测题1答案**：
- **A**: a) Order实体内部 - 订单总金额是订单的内在属性，应该由订单自己计算
- **B**: b) PasswordValidationService领域服务 - 密码验证逻辑复杂且可能独立变化
- **C**: b) TransferService领域服务 - 转账涉及两个Account聚合，需要中立的服务协调

**检测题2答案**：
```java
public record BookBorrowed(UserId userId, BookId bookId, LocalDate dueDate, Instant occurredAt) implements DomainEvent { }
public record BookDueDateApproaching(UserId userId, BookId bookId, LocalDate dueDate, Instant occurredAt) implements DomainEvent { }
public record BookReturned(UserId userId, BookId bookId, LocalDate returnDate, Instant occurredAt) implements DomainEvent { }
public record BookDamageReported(BookId bookId, UserId reporterId, String damageDescription, Instant occurredAt) implements DomainEvent { }
```

**检测题3答案**：
事件：`CoursePurchased(UserId, CourseId, Money, Instant)`

事件处理器：
- `EmailNotificationHandler` - 发送确认邮件
- `LearningHistoryHandler` - 更新学习历史  
- `RecommendationHandler` - 推荐相关课程
- `SalesAnalyticsHandler` - 更新销售统计

---

## 🎯 章节总结

**领域服务的核心价值**：
- 为那些不属于单一聚合的业务逻辑提供安身之处
- 保持聚合的内聚性和单一职责
- 提供复杂业务计算和验证的专门场所

**领域事件的核心价值**：
- 实现聚合间的松耦合通信
- 支持最终一致性和异步处理
- 提供业务扩展的自然切入点

**设计原则总结**：
1. **领域服务无状态** - 所有状态在领域对象中
2. **事件描述事实** - 使用过去时，描述已发生的事情
3. **使用通用语言** - 服务和事件的命名来自业务领域
4. **关注点分离** - 各自处理各自的职责

**架构影响**：
通过领域服务和领域事件，你的系统获得了：
- **更好的可测试性** - 逻辑单元更小更专注
- **更高的可扩展性** - 新功能通过事件处理器添加
- **更强的韧性** - 组件间松耦合，故障不会级联
- **更清晰的边界** - 聚合职责更明确

恭喜你完成了第二阶段的学习！你现在已经掌握了DDD战术设计的完整工具箱。下一章开始，我们将进入第三阶段的战略设计，学习如何在更大的系统范围内应用DDD的思想。