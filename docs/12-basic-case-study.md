# 第十二章：基础案例研究 - 订单管理系统的DDD实现

> **章节目标**：通过一个完整的订单管理系统案例，演示DDD的全流程实现，从需求分析到代码落地

## 12.1 案例背景与需求分析

### 业务场景
我们要构建一个电商平台的核心订单管理系统，处理从下单到发货的完整流程。这个系统需要支持：
- 在线下单与库存检查
- 多种支付方式处理
- 订单状态跟踪
- 库存管理与预留
- 发货安排与物流跟踪

### 核心业务规则
1. **订单一致性**：订单一旦生成，其基本信息不可随意修改
2. **库存约束**：下单时必须检查并预留足够库存
3. **支付时效**：订单创建后30分钟内必须完成支付，否则自动取消
4. **状态约束**：订单状态变更必须符合预定义的状态流转规则
5. **金额核对**：订单总金额必须等于各项目金额之和

## 12.2 限界上下文识别

### 通过事件风暴识别上下文

通过与业务专家的事件风暴会话，我们识别出以下核心业务流程：

1. **客户下单** → 订单创建事件
2. **库存检查** → 库存预留事件 
3. **发起支付** → 支付开始事件
4. **支付完成** → 支付成功事件
5. **准备发货** → 发货准备事件
6. **商品出库** → 出库完成事件

### 上下文边界划分

基于业务职责和数据内聚性，我们划分出三个核心限界上下文：

```
订单管理上下文 (Order Management)
├── 职责：订单生命周期管理、状态跟踪
├── 核心概念：订单、订单项、订单状态
└── 边界：从订单创建到订单完成

库存管理上下文 (Inventory Management)  
├── 职责：商品库存管理、库存预留
├── 核心概念：商品、库存、预留记录
└── 边界：库存数量管理和分配

支付管理上下文 (Payment Management)
├── 职责：支付处理、支付状态跟踪
├── 核心概念：支付、支付方式、交易记录
└── 边界：支付流程处理
```

## 12.3 领域模型设计

### 订单聚合设计

订单是我们的核心聚合，它封装了订单的完整业务逻辑：

```java
public class Order {
    private OrderId id;
    private CustomerId customerId;
    private List<OrderItem> items;
    private OrderStatus status;
    private Money totalAmount;
    private Instant createdAt;
    private Instant paymentDeadline;
    
    // 构造函数 - 创建新订单
    public static Order create(CustomerId customerId, List<OrderItem> items) {
        validateOrderItems(items);
        
        Order order = new Order();
        order.id = OrderId.generate();
        order.customerId = customerId;
        order.items = new ArrayList<>(items);
        order.status = OrderStatus.PENDING_PAYMENT;
        order.totalAmount = calculateTotal(items);
        order.createdAt = Instant.now();
        order.paymentDeadline = order.createdAt.plus(Duration.ofMinutes(30));
        
        // 发布订单创建事件
        order.addDomainEvent(new OrderCreated(order.id, customerId, items, order.totalAmount));
        
        return order;
    }
    
    // 业务方法 - 确认支付
    public void confirmPayment(PaymentId paymentId, Money amount) {
        // 业务规则检查
        if (status != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("只有待支付订单才能确认支付");
        }
        
        if (!totalAmount.equals(amount)) {
            throw new IllegalArgumentException("支付金额与订单金额不符");
        }
        
        if (Instant.now().isAfter(paymentDeadline)) {
            throw new IllegalStateException("支付已超时");
        }
        
        // 状态变更
        this.status = OrderStatus.PAID;
        
        // 发布支付确认事件
        addDomainEvent(new OrderPaymentConfirmed(id, paymentId, amount));
    }
    
    // 业务方法 - 准备发货
    public void prepareForShipping() {
        if (status != OrderStatus.PAID) {
            throw new IllegalStateException("只有已付款订单才能准备发货");
        }
        
        this.status = OrderStatus.PREPARING_SHIPMENT;
        addDomainEvent(new OrderPreparingForShipment(id));
    }
    
    // 私有验证方法
    private static void validateOrderItems(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("订单必须包含至少一个商品");
        }
        
        for (OrderItem item : items) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("商品数量必须大于0");
            }
        }
    }
    
    private static Money calculateTotal(List<OrderItem> items) {
        return items.stream()
            .map(item -> item.getPrice().multiply(item.getQuantity()))
            .reduce(Money.ZERO, Money::add);
    }
}
```

### 值对象设计

我们使用值对象来表示那些没有身份但有重要业务含义的概念：

```java
// 订单项值对象
public record OrderItem(
    ProductId productId,
    String productName,
    Money price,
    int quantity
) {
    public OrderItem {
        if (quantity <= 0) {
            throw new IllegalArgumentException("商品数量必须大于0");
        }
        if (price.isNegative()) {
            throw new IllegalArgumentException("商品价格不能为负");
        }
    }
    
    public Money getTotalPrice() {
        return price.multiply(quantity);
    }
}

// 金额值对象
public record Money(BigDecimal amount, Currency currency) {
    public static final Money ZERO = new Money(BigDecimal.ZERO, Currency.CNY);
    
    public Money {
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("金额精度不能超过2位小数");
        }
    }
    
    public Money add(Money other) {
        ensureSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }
    
    public Money multiply(int factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)), currency);
    }
    
    public boolean isNegative() {
        return amount.compareTo(BigDecimal.ZERO) < 0;
    }
    
    private void ensureSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("货币类型不匹配");
        }
    }
}
```

## 12.4 应用服务与用例实现

### 下单用例实现

应用服务协调各个领域对象完成复杂的业务用例：

```java
@Service
public class PlaceOrderUseCase {
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    private final DomainEventPublisher eventPublisher;
    
    @Transactional
    public OrderId execute(PlaceOrderCommand command) {
        // 1. 验证库存
        validateInventoryAvailability(command.getItems());
        
        // 2. 创建订单
        Order order = Order.create(
            command.getCustomerId(),
            command.getItems()
        );
        
        // 3. 预留库存
        reserveInventory(order.getItems());
        
        // 4. 保存订单
        orderRepository.save(order);
        
        // 5. 发布领域事件
        order.getDomainEvents().forEach(eventPublisher::publish);
        order.clearDomainEvents();
        
        return order.getId();
    }
    
    private void validateInventoryAvailability(List<OrderItem> items) {
        for (OrderItem item : items) {
            boolean available = inventoryService.isAvailable(
                item.getProductId(), 
                item.getQuantity()
            );
            
            if (!available) {
                throw new InsufficientInventoryException(
                    "商品 " + item.getProductName() + " 库存不足"
                );
            }
        }
    }
    
    private void reserveInventory(List<OrderItem> items) {
        for (OrderItem item : items) {
            inventoryService.reserve(
                item.getProductId(),
                item.getQuantity()
            );
        }
    }
}
```

### 支付处理用例

```java
@Service
public class ProcessPaymentUseCase {
    private final OrderRepository orderRepository;
    private final PaymentService paymentService;
    private final DomainEventPublisher eventPublisher;
    
    @Transactional
    public void execute(ProcessPaymentCommand command) {
        // 1. 加载订单
        Order order = orderRepository.findById(command.getOrderId())
            .orElseThrow(() -> new OrderNotFoundException("订单不存在"));
        
        // 2. 处理支付
        PaymentResult paymentResult = paymentService.processPayment(
            command.getOrderId(),
            order.getTotalAmount(),
            command.getPaymentMethod()
        );
        
        if (paymentResult.isSuccessful()) {
            // 3. 确认订单支付
            order.confirmPayment(
                paymentResult.getPaymentId(),
                paymentResult.getAmount()
            );
            
            // 4. 保存订单
            orderRepository.save(order);
            
            // 5. 发布事件
            order.getDomainEvents().forEach(eventPublisher::publish);
            order.clearDomainEvents();
        } else {
            throw new PaymentProcessingException("支付处理失败: " + paymentResult.getErrorMessage());
        }
    }
}
```

## 12.5 基础设施层实现

### 订单仓储实现

```java
@Repository
public class JpaOrderRepository implements OrderRepository {
    private final OrderJpaRepository jpaRepository;
    private final OrderMapper orderMapper;
    
    @Override
    public Optional<Order> findById(OrderId orderId) {
        return jpaRepository.findById(orderId.getValue())
            .map(orderMapper::toDomain);
    }
    
    @Override
    public void save(Order order) {
        OrderEntity entity = orderMapper.toEntity(order);
        jpaRepository.save(entity);
    }
    
    @Override
    public List<Order> findByCustomerId(CustomerId customerId) {
        return jpaRepository.findByCustomerId(customerId.getValue())
            .stream()
            .map(orderMapper::toDomain)
            .collect(toList());
    }
}
```

### 事件发布实现

```java
@Component
public class SpringDomainEventPublisher implements DomainEventPublisher {
    private final ApplicationEventPublisher applicationEventPublisher;
    
    @Override
    public void publish(DomainEvent domainEvent) {
        // 包装为Spring事件
        SpringDomainEventWrapper wrapper = new SpringDomainEventWrapper(domainEvent);
        applicationEventPublisher.publishEvent(wrapper);
    }
}

// 事件处理器
@Component
public class OrderEventHandler {
    
    @EventListener
    @Async
    public void handle(OrderCreated event) {
        // 发送订单确认邮件
        emailService.sendOrderConfirmation(
            event.getCustomerId(),
            event.getOrderId()
        );
    }
    
    @EventListener  
    @Async
    public void handle(OrderPaymentConfirmed event) {
        // 通知仓库准备发货
        warehouseService.notifyShipmentPreparation(event.getOrderId());
    }
}
```

## 12.6 测试策略

### 单元测试 - 领域逻辑测试

```java
class OrderTest {
    
    @Test
    void should_create_order_successfully_when_items_are_valid() {
        // Given
        CustomerId customerId = new CustomerId("customer-123");
        List<OrderItem> items = Arrays.asList(
            new OrderItem(
                new ProductId("product-1"),
                "商品1",
                new Money(new BigDecimal("99.99"), Currency.CNY),
                2
            )
        );
        
        // When
        Order order = Order.create(customerId, items);
        
        // Then
        assertThat(order.getId()).isNotNull();
        assertThat(order.getCustomerId()).isEqualTo(customerId);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
        assertThat(order.getTotalAmount()).isEqualTo(new Money(new BigDecimal("199.98"), Currency.CNY));
        
        // 验证事件发布
        List<DomainEvent> events = order.getDomainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(OrderCreated.class);
    }
    
    @Test
    void should_throw_exception_when_confirming_payment_for_wrong_status() {
        // Given
        Order order = createPaidOrder();
        
        // When & Then
        assertThatThrownBy(() -> 
            order.confirmPayment(
                new PaymentId("payment-123"),
                new Money(new BigDecimal("100.00"), Currency.CNY)
            )
        ).isInstanceOf(IllegalStateException.class)
         .hasMessage("只有待支付订单才能确认支付");
    }
}
```

### 集成测试 - 用例测试

```java
@SpringBootTest
@Transactional
class PlaceOrderUseCaseTest {
    
    @Test
    void should_place_order_successfully_when_inventory_is_available() {
        // Given
        PlaceOrderCommand command = new PlaceOrderCommand(
            new CustomerId("customer-123"),
            Arrays.asList(
                new OrderItem(
                    new ProductId("product-1"),
                    "测试商品",
                    new Money(new BigDecimal("50.00"), Currency.CNY),
                    1
                )
            )
        );
        
        // 模拟库存充足
        when(inventoryService.isAvailable(any(), anyInt())).thenReturn(true);
        
        // When
        OrderId orderId = placeOrderUseCase.execute(command);
        
        // Then
        assertThat(orderId).isNotNull();
        
        // 验证订单已保存
        Optional<Order> savedOrder = orderRepository.findById(orderId);
        assertThat(savedOrder).isPresent();
        assertThat(savedOrder.get().getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
        
        // 验证库存预留被调用
        verify(inventoryService).reserve(eq(new ProductId("product-1")), eq(1));
    }
}
```

## 12.7 性能考虑与优化

### 聚合加载优化

对于复杂订单（包含大量订单项），我们可以采用延迟加载策略：

```java
public class Order {
    // 延迟加载订单项
    private Supplier<List<OrderItem>> itemsSupplier;
    
    public List<OrderItem> getItems() {
        return itemsSupplier.get();
    }
    
    // 工厂方法支持延迟加载
    public static Order createWithLazyItems(
        OrderId id,
        CustomerId customerId,
        OrderStatus status,
        Money totalAmount,
        Supplier<List<OrderItem>> itemsSupplier
    ) {
        Order order = new Order();
        order.id = id;
        order.customerId = customerId;
        order.status = status;
        order.totalAmount = totalAmount;
        order.itemsSupplier = itemsSupplier;
        return order;
    }
}
```

### 查询性能优化

为高频查询场景构建专门的读模型：

```java
// 订单列表查询专用读模型
@Entity
@Table(name = "order_list_view")
public class OrderListView {
    private String orderId;
    private String customerId;
    private String status;
    private BigDecimal totalAmount;
    private Instant createdAt;
    private int itemCount;
    
    // 通过事件处理器维护
    @EventListener
    public void on(OrderCreated event) {
        OrderListView view = new OrderListView();
        view.orderId = event.getOrderId().getValue();
        view.customerId = event.getCustomerId().getValue();
        view.status = "PENDING_PAYMENT";
        view.totalAmount = event.getTotalAmount().getAmount();
        view.createdAt = Instant.now();
        view.itemCount = event.getItems().size();
        
        orderListViewRepository.save(view);
    }
}
```

## 12.8 案例总结

### 学到的关键实践

1. **聚合边界明确**：订单聚合包含了完整的订单业务逻辑，边界清晰
2. **业务规则集中**：所有订单相关的业务规则都封装在订单聚合内
3. **事件驱动集成**：通过领域事件实现不同上下文间的松耦合
4. **值对象的威力**：Money和OrderItem等值对象让代码更安全、更表达性
5. **测试友好设计**：清晰的层次结构使单元测试和集成测试都很容易编写

### 常见陷阱与避免方式

1. **聚合过大**：避免把所有相关数据都放入一个聚合
2. **跨聚合事务**：使用最终一致性而非强一致性
3. **贫血模型**：确保业务逻辑在领域对象中，而非服务中
4. **忽视性能**：在必要时引入读模型和缓存策略

## 自我检测

1. **设计题**：基于本章的订单系统，如何处理订单取消的场景？需要考虑哪些业务规则？

2. **扩展题**：如果要支持订单拆分发货（一个订单分多次发货），应该如何调整领域模型？

3. **性能题**：对于一个日订单量100万的系统，应该如何优化订单查询性能？

4. **集成题**：如果要集成第三方物流系统，应该在哪一层进行集成？如何保持领域模型的纯粹性？

通过这个完整的案例，我们看到了DDD是如何将复杂的业务逻辑组织成清晰、可维护的代码结构的。在下一阶段，我们将学习如何将这些实践应用到遗留系统的改造中。