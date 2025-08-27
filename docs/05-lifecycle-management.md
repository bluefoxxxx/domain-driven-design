# 生命周期管理：工厂与仓储模式

## 📖 本章概览

在前两章中，我们学会了如何设计实体、值对象和聚合。但在实际开发中，我们还面临着两个关键问题：
1. **如何优雅地创建复杂的聚合？** 特别是当创建逻辑很复杂时
2. **如何让领域模型与持久化技术解耦？** 让业务逻辑不依赖于具体的数据库实现

DDD为这两个问题提供了经典的解决方案：**工厂模式**用于管理对象的创建，**仓储模式**用于管理对象的持久化。这两个模式共同构成了聚合生命周期管理的完整解决方案。

## 🎯 学习目标

- 理解工厂模式在领域建模中的作用和价值
- 掌握不同类型工厂的设计和使用场景
- 理解仓储模式的核心思想和设计原则
- 学会设计领域友好的仓储接口
- 掌握依赖倒置原则在DDD中的具体应用

---

## 1. 工厂模式：复杂创建的艺术

### 1.1 为什么需要工厂

在面向对象设计中，我们经常遇到对象创建过程复杂的情况。简单的构造函数已经无法满足需求。

**考虑这样的场景：创建一个电商订单**

一个订单的创建可能需要：
- 验证客户的有效性和信用额度
- 检查商品的库存和价格
- 计算各种折扣和税费
- 验证配送地址的可达性
- 生成唯一的订单号
- 设置初始状态和时间戳

如果把这些逻辑都放在Order的构造函数中：

```java
// 复杂的构造函数（不推荐）
public Order(CustomerId customerId, List<OrderItemDto> items, 
             Address shippingAddress, PaymentMethod paymentMethod) {
    
    // 验证客户
    Customer customer = customerService.findById(customerId);
    if (!customer.isActive()) {
        throw new InactiveCustomerException();
    }
    
    // 检查库存和计算金额
    this.items = new ArrayList<>();
    Money total = Money.ZERO;
    for (OrderItemDto itemDto : items) {
        Product product = productService.findById(itemDto.getProductId());
        if (product.getStock() < itemDto.getQuantity()) {
            throw new InsufficientStockException();
        }
        total = total.add(product.getPrice().multiply(itemDto.getQuantity()));
        this.items.add(new OrderItem(itemDto.getProductId(), itemDto.getQuantity(), product.getPrice()));
    }
    
    // 更多复杂逻辑...
    this.id = OrderId.generate();
    this.total = total;
    this.status = OrderStatus.PENDING;
    this.createdAt = Instant.now();
}
```

### 1.2 这种做法的问题

#### 问题1：构造函数职责过重
构造函数应该只负责基本的对象初始化，而不应该包含复杂的业务逻辑。

#### 问题2：依赖关系混乱
领域对象（Order）直接依赖了基础设施层的服务（customerService、productService），违背了依赖倒置原则。

#### 问题3：测试困难
要测试Order的创建，必须准备所有相关的外部依赖，增加了测试的复杂性。

#### 问题4：扩展困难
当创建逻辑需要变更时，必须修改领域对象本身。

### 1.3 工厂模式的解决方案

**工厂的职责**：
- 封装复杂的创建逻辑
- 确保创建出的对象始终处于有效状态
- 将创建逻辑与领域对象解耦

**重新设计后的Order**：
```java
// 简化的Order构造函数
public class Order {
    // 只包含必要的字段和简单的构造函数
    private Order(OrderId id, CustomerId customerId, List<OrderItem> items, 
                  Address shippingAddress, Money totalAmount) {
        this.id = requireNonNull(id);
        this.customerId = requireNonNull(customerId);
        this.items = new ArrayList<>(requireNonNull(items));
        this.shippingAddress = requireNonNull(shippingAddress);
        this.totalAmount = requireNonNull(totalAmount);
        this.status = OrderStatus.PENDING;
        this.createdAt = Instant.now();
    }
    
    // 工厂方法（简单场景）
    public static Order create(CustomerId customerId, List<OrderItem> items, 
                              Address shippingAddress) {
        OrderId id = OrderId.generate();
        Money total = calculateTotal(items);
        return new Order(id, customerId, items, shippingAddress, total);
    }
}
```

---

## 2. 工厂的类型与应用场景

### 2.1 工厂方法（Factory Method）

**适用场景**：创建逻辑相对简单，不需要外部依赖的情况。

**实现方式**：在聚合根中提供静态工厂方法。

**实际案例：用户注册**
```java
public class User {
    private UserId id;
    private Email email;
    private HashedPassword password;
    private UserProfile profile;
    private UserStatus status;
    
    // 私有构造函数
    private User(UserId id, Email email, HashedPassword password, UserProfile profile) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.profile = profile;
        this.status = UserStatus.ACTIVE;
    }
    
    // 工厂方法：注册新用户
    public static User register(String emailAddress, String plainPassword, 
                               String firstName, String lastName) {
        // 验证和处理输入
        Email email = Email.of(emailAddress);
        HashedPassword password = HashedPassword.fromPlain(plainPassword);
        UserProfile profile = UserProfile.of(firstName, lastName);
        
        // 生成ID并创建用户
        UserId id = UserId.generate();
        return new User(id, email, password, profile);
    }
    
    // 工厂方法：导入已有用户
    public static User importExisting(UserId id, Email email, HashedPassword hashedPassword, 
                                     UserProfile profile, UserStatus status) {
        User user = new User(id, email, hashedPassword, profile);
        user.status = status;
        return user;
    }
}
```

**优势**：
- 简单直观，不需要额外的类
- 方法名可以清楚表达创建意图
- 可以根据参数不同创建不同状态的对象

### 2.2 专用工厂类（Dedicated Factory）

**适用场景**：创建逻辑复杂，需要外部依赖，或者需要复用创建逻辑的情况。

**设计原则**：
- 工厂类属于领域层，但可以依赖领域服务
- 工厂负责确保创建对象的有效性
- 工厂方法应该具有表达力，反映业务意图

**实际案例：复杂订单创建**
```java
// 订单工厂
public class OrderFactory {
    private final CustomerRepository customerRepository;
    private final ProductCatalogService productCatalogService;
    private final PricingService pricingService;
    private final ShippingService shippingService;
    
    public OrderFactory(CustomerRepository customerRepository,
                       ProductCatalogService productCatalogService,
                       PricingService pricingService,
                       ShippingService shippingService) {
        this.customerRepository = customerRepository;
        this.productCatalogService = productCatalogService;
        this.pricingService = pricingService;
        this.shippingService = shippingService;
    }
    
    public Order createOrder(CreateOrderRequest request) {
        // 1. 验证客户
        Customer customer = validateCustomer(request.getCustomerId());
        
        // 2. 验证和准备商品项
        List<OrderItem> items = prepareOrderItems(request.getItems());
        
        // 3. 验证配送地址
        Address shippingAddress = validateShippingAddress(request.getShippingAddress());
        
        // 4. 计算价格（包括折扣、税费等）
        OrderPricing pricing = pricingService.calculatePricing(customer, items, shippingAddress);
        
        // 5. 创建订单
        return Order.create(
            OrderId.generate(),
            customer.getId(),
            items,
            shippingAddress,
            pricing.getTotalAmount(),
            pricing.getDiscounts(),
            pricing.getTaxes()
        );
    }
    
    private Customer validateCustomer(CustomerId customerId) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new CustomerNotFoundException(customerId));
            
        if (!customer.canPlaceOrder()) {
            throw new CustomerNotEligibleException(customerId);
        }
        
        return customer;
    }
    
    private List<OrderItem> prepareOrderItems(List<OrderItemRequest> itemRequests) {
        List<OrderItem> items = new ArrayList<>();
        
        for (OrderItemRequest itemRequest : itemRequests) {
            ProductInfo product = productCatalogService.getProductInfo(itemRequest.getProductId());
            
            // 验证库存
            if (!product.hasAvailableStock(itemRequest.getQuantity())) {
                throw new InsufficientStockException(itemRequest.getProductId());
            }
            
            // 创建订单项
            OrderItem item = OrderItem.create(
                itemRequest.getProductId(),
                product.getName(),
                itemRequest.getQuantity(),
                product.getCurrentPrice()
            );
            
            items.add(item);
        }
        
        return items;
    }
    
    // ... 其他私有辅助方法
}
```

**使用方式**：
```java
// 在应用服务中使用工厂
@Service
public class OrderApplicationService {
    private final OrderFactory orderFactory;
    private final OrderRepository orderRepository;
    
    @Transactional
    public OrderId placeOrder(CreateOrderRequest request) {
        // 使用工厂创建订单
        Order order = orderFactory.createOrder(request);
        
        // 保存订单
        orderRepository.save(order);
        
        return order.getId();
    }
}
```

### 2.3 构建器模式（Builder）与工厂的结合

**适用场景**：对象有很多可选属性，或者需要分步骤构建的情况。

**实际案例：复杂的产品配置**
```java
public class Product {
    private ProductId id;
    private String name;
    private String description;
    private Money price;
    private ProductCategory category;
    private List<ProductAttribute> attributes;
    private ProductSettings settings;
    
    // 私有构造函数
    private Product(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.description = builder.description;
        this.price = builder.price;
        this.category = builder.category;
        this.attributes = new ArrayList<>(builder.attributes);
        this.settings = builder.settings;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private ProductId id;
        private String name;
        private String description;
        private Money price;
        private ProductCategory category;
        private List<ProductAttribute> attributes = new ArrayList<>();
        private ProductSettings settings = ProductSettings.defaultSettings();
        
        public Builder id(ProductId id) {
            this.id = id;
            return this;
        }
        
        public Builder name(String name) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Product name cannot be empty");
            }
            this.name = name;
            return this;
        }
        
        public Builder description(String description) {
            this.description = description;
            return this;
        }
        
        public Builder price(Money price) {
            if (price == null || price.isNegativeOrZero()) {
                throw new IllegalArgumentException("Product price must be positive");
            }
            this.price = price;
            return this;
        }
        
        public Builder category(ProductCategory category) {
            this.category = requireNonNull(category);
            return this;
        }
        
        public Builder addAttribute(ProductAttribute attribute) {
            this.attributes.add(requireNonNull(attribute));
            return this;
        }
        
        public Builder settings(ProductSettings settings) {
            this.settings = requireNonNull(settings);
            return this;
        }
        
        public Product build() {
            validate();
            return new Product(this);
        }
        
        private void validate() {
            if (id == null) throw new IllegalStateException("Product ID is required");
            if (name == null) throw new IllegalStateException("Product name is required");
            if (price == null) throw new IllegalStateException("Product price is required");
            if (category == null) throw new IllegalStateException("Product category is required");
        }
    }
}
```

**使用方式**：
```java
// 在工厂或应用服务中使用构建器
Product product = Product.builder()
    .id(ProductId.generate())
    .name("MacBook Pro")
    .description("High-performance laptop for professionals")
    .price(Money.of(2999, "USD"))
    .category(ProductCategory.ELECTRONICS)
    .addAttribute(ProductAttribute.of("Color", "Space Gray"))
    .addAttribute(ProductAttribute.of("Storage", "512GB"))
    .settings(ProductSettings.builder()
        .returnable(true)
        .shippable(true)
        .build())
    .build();
```

---

## 3. 仓储模式：持久化的抽象

### 3.1 仓储模式的核心思想

**什么是仓储模式？**
仓储模式为领域层提供了一个类似"内存集合"的接口，用于访问和持久化聚合根。它隐藏了底层的持久化细节，让领域层可以专注于业务逻辑。

**核心理念**：
> 让领域层感觉像是在操作内存中的对象集合，而不需要关心这些对象实际上是存储在数据库、文件系统还是其他地方。

### 3.2 仓储模式的架构位置

```
应用层 (Application Layer)
    ↓ 调用
领域层 (Domain Layer)
├── 聚合根 (Aggregate Root)
├── 领域服务 (Domain Service)
└── 仓储接口 (Repository Interface) ← 在领域层定义
    ↓ 实现
基础设施层 (Infrastructure Layer)
└── 仓储实现 (Repository Implementation) ← 在基础设施层实现
    ↓ 操作
数据存储 (Database/File/etc.)
```

**关键点**：
- **接口在领域层**：仓储接口是领域层的一部分，使用领域语言定义
- **实现在基础设施层**：具体的持久化实现位于基础设施层
- **依赖倒置**：领域层定义接口，基础设施层实现接口

### 3.3 设计领域友好的仓储接口

#### 原则1：使用领域语言
仓储接口的方法名应该反映业务意图，而不是技术操作。

**❌ 技术导向的设计**：
```java
public interface OrderRepository {
    void insert(Order order);
    void update(Order order);
    void delete(Order order);
    List<Order> selectByCustomerId(Long customerId);
    List<Order> selectByStatusAndDateRange(String status, Date from, Date to);
}
```

**✅ 业务导向的设计**：
```java
public interface OrderRepository {
    // 基础操作：使用业务语言
    void save(Order order);
    Optional<Order> findById(OrderId orderId);
    void remove(Order order);
    
    // 业务查询：反映真实的业务需求
    List<Order> findByCustomer(CustomerId customerId);
    List<Order> findPendingOrdersOlderThan(Duration duration);
    List<Order> findOrdersAwaitingPayment();
    
    // 业务统计
    int countActiveOrdersForCustomer(CustomerId customerId);
    Money calculateTotalRevenueForPeriod(LocalDate from, LocalDate to);
}
```

#### 原则2：只针对聚合根
仓储只应该为聚合根提供，不应该为聚合内的实体或值对象提供独立的仓储。

**❌ 为每个实体都提供仓储**：
```java
public interface OrderRepository { }
public interface OrderItemRepository { }  // 不应该存在
public interface ShippingAddressRepository { }  // 不应该存在
```

**✅ 只为聚合根提供仓储**：
```java
public interface OrderRepository { 
    // OrderItem和ShippingAddress通过Order聚合根来操作
}
```

#### 原则3：返回领域对象
仓储应该返回完整的、有效的领域对象，而不是数据传输对象。

**实际案例：完整的订单仓储接口**
```java
public interface OrderRepository {
    
    // 基础的CRUD操作
    void save(Order order);
    Optional<Order> findById(OrderId orderId);
    void remove(Order order);
    
    // 基于业务查询条件的查找
    List<Order> findByCustomer(CustomerId customerId);
    List<Order> findByStatus(OrderStatus status);
    
    // 基于时间的业务查询
    List<Order> findOrdersPlacedBetween(LocalDate startDate, LocalDate endDate);
    List<Order> findOrdersAwaitingShipment();
    
    // 业务统计查询
    int countOrdersForCustomer(CustomerId customerId);
    Money getTotalAmountForCustomerInPeriod(CustomerId customerId, 
                                           LocalDate from, LocalDate to);
    
    // 分页查询（当需要处理大量数据时）
    Page<Order> findByCustomer(CustomerId customerId, Pageable pageable);
    
    // 特定业务场景的查询
    List<Order> findLargeOrdersRequiringApproval(Money threshold);
    List<Order> findOrdersWithPendingPayments();
}
```

---

## 4. 仓储模式的实现策略

### 4.1 简单的内存实现（测试和原型）

对于测试或者原型开发，可以先提供简单的内存实现：

```java
@Component
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<OrderId, Order> orders = new ConcurrentHashMap<>();
    
    @Override
    public void save(Order order) {
        orders.put(order.getId(), order);
    }
    
    @Override
    public Optional<Order> findById(OrderId orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }
    
    @Override
    public void remove(Order order) {
        orders.remove(order.getId());
    }
    
    @Override
    public List<Order> findByCustomer(CustomerId customerId) {
        return orders.values().stream()
            .filter(order -> order.getCustomerId().equals(customerId))
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Order> findByStatus(OrderStatus status) {
        return orders.values().stream()
            .filter(order -> order.getStatus().equals(status))
            .collect(Collectors.toList());
    }
    
    // 其他方法的实现...
}
```

### 4.2 基于JPA的实现

生产环境中，通常会基于JPA或其他ORM框架实现：

```java
@Repository
public class JpaOrderRepository implements OrderRepository {
    
    private final EntityManager entityManager;
    
    public JpaOrderRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }
    
    @Override
    public void save(Order order) {
        if (order.getId() == null) {
            entityManager.persist(order);
        } else {
            entityManager.merge(order);
        }
    }
    
    @Override
    public Optional<Order> findById(OrderId orderId) {
        Order order = entityManager.find(Order.class, orderId);
        return Optional.ofNullable(order);
    }
    
    @Override
    public void remove(Order order) {
        if (entityManager.contains(order)) {
            entityManager.remove(order);
        } else {
            Order managedOrder = entityManager.find(Order.class, order.getId());
            if (managedOrder != null) {
                entityManager.remove(managedOrder);
            }
        }
    }
    
    @Override
    public List<Order> findByCustomer(CustomerId customerId) {
        String jpql = "SELECT o FROM Order o WHERE o.customerId = :customerId";
        return entityManager.createQuery(jpql, Order.class)
            .setParameter("customerId", customerId)
            .getResultList();
    }
    
    @Override
    public List<Order> findOrdersAwaitingShipment() {
        String jpql = """
            SELECT o FROM Order o 
            WHERE o.status = :paidStatus 
            AND o.shippingInfo.shippedDate IS NULL
            """;
        return entityManager.createQuery(jpql, Order.class)
            .setParameter("paidStatus", OrderStatus.PAID)
            .getResultList();
    }
    
    @Override
    public Money getTotalAmountForCustomerInPeriod(CustomerId customerId, 
                                                  LocalDate from, LocalDate to) {
        String jpql = """
            SELECT SUM(o.totalAmount.amount) FROM Order o 
            WHERE o.customerId = :customerId 
            AND o.orderDate BETWEEN :from AND :to
            AND o.status NOT IN (:excludedStatuses)
            """;
        
        BigDecimal total = entityManager.createQuery(jpql, BigDecimal.class)
            .setParameter("customerId", customerId)
            .setParameter("from", from.atStartOfDay())
            .setParameter("to", to.plusDays(1).atStartOfDay())
            .setParameter("excludedStatuses", List.of(OrderStatus.CANCELLED, OrderStatus.REFUNDED))
            .getSingleResult();
            
        return total != null ? Money.of(total, "USD") : Money.ZERO;
    }
}
```

### 4.3 处理复杂查询：规约模式（Specification Pattern）

当查询条件变得复杂时，可以结合规约模式来增强仓储的表达力：

```java
// 订单查询规约
public class OrderSpecifications {
    
    public static Specification<Order> belongsToCustomer(CustomerId customerId) {
        return (root, query, cb) -> 
            cb.equal(root.get("customerId"), customerId);
    }
    
    public static Specification<Order> hasStatus(OrderStatus status) {
        return (root, query, cb) -> 
            cb.equal(root.get("status"), status);
    }
    
    public static Specification<Order> placedBetween(LocalDate from, LocalDate to) {
        return (root, query, cb) -> 
            cb.between(root.get("orderDate"), 
                      from.atStartOfDay(), 
                      to.plusDays(1).atStartOfDay());
    }
    
    public static Specification<Order> amountGreaterThan(Money amount) {
        return (root, query, cb) -> 
            cb.greaterThan(root.get("totalAmount").get("amount"), amount.getAmount());
    }
    
    public static Specification<Order> requiresApproval() {
        return hasStatus(OrderStatus.PENDING)
            .and(amountGreaterThan(Money.of(1000, "USD")));
    }
}

// 在仓储实现中使用规约
@Override
public List<Order> findOrdersRequiringApproval() {
    return orderJpaRepository.findAll(OrderSpecifications.requiresApproval());
}
```

---

## 5. 工厂与仓储的协作

### 5.1 完整的生命周期管理

工厂和仓储协作，提供完整的聚合生命周期管理：

```java
@Service
public class OrderManagementService {
    
    private final OrderFactory orderFactory;
    private final OrderRepository orderRepository;
    private final DomainEventPublisher eventPublisher;
    
    // 创建新订单
    @Transactional
    public OrderId createOrder(CreateOrderRequest request) {
        // 使用工厂创建订单
        Order order = orderFactory.createOrder(request);
        
        // 使用仓储保存订单
        orderRepository.save(order);
        
        // 发布领域事件
        eventPublisher.publish(new OrderCreated(order.getId(), order.getCustomerId()));
        
        return order.getId();
    }
    
    // 修改现有订单
    @Transactional
    public void updateOrderShippingAddress(OrderId orderId, Address newAddress) {
        // 通过仓储加载订单
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException(orderId));
        
        // 执行业务操作
        order.updateShippingAddress(newAddress);
        
        // 保存变更
        orderRepository.save(order);
        
        // 发布事件
        eventPublisher.publish(new OrderShippingAddressUpdated(orderId, newAddress));
    }
    
    // 取消订单
    @Transactional
    public void cancelOrder(OrderId orderId, String reason) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException(orderId));
        
        order.cancel(reason);
        orderRepository.save(order);
        
        eventPublisher.publish(new OrderCancelled(orderId, reason));
    }
}
```

### 5.2 处理聚合重建

有时候，我们需要从仓储加载的数据重建完整的聚合。这时候工厂也能发挥作用：

```java
public class OrderFactory {
    
    // 从持久化数据重建订单聚合
    public Order reconstructOrder(OrderData orderData, 
                                 List<OrderItemData> itemsData,
                                 CustomerData customerData) {
        
        // 重建订单项
        List<OrderItem> items = itemsData.stream()
            .map(this::reconstructOrderItem)
            .collect(Collectors.toList());
        
        // 重建订单
        Order order = Order.reconstruct(
            OrderId.of(orderData.getId()),
            CustomerId.of(customerData.getId()),
            items,
            Address.of(orderData.getShippingAddress()),
            Money.of(orderData.getTotalAmount(), orderData.getCurrency()),
            OrderStatus.valueOf(orderData.getStatus()),
            orderData.getCreatedAt()
        );
        
        return order;
    }
    
    private OrderItem reconstructOrderItem(OrderItemData itemData) {
        return OrderItem.reconstruct(
            ProductId.of(itemData.getProductId()),
            itemData.getProductName(),
            itemData.getQuantity(),
            Money.of(itemData.getUnitPrice(), itemData.getCurrency())
        );
    }
}
```

---

## 6. 常见模式与最佳实践

### 6.1 延迟加载与聚合边界

**原则**：仓储应该加载完整的聚合，而不是部分数据。

**错误做法**：
```java
// 不要这样做：只加载部分聚合
public Order findOrderBasicInfo(OrderId orderId) {
    // 只加载订单基本信息，不包含订单项
}
```

**正确做法**：
```java
// 加载完整聚合
public Optional<Order> findById(OrderId orderId) {
    // 加载包括所有订单项在内的完整订单聚合
}
```

### 6.2 查询分离：读模型 vs 写模型

对于复杂的查询需求，可以考虑将读操作和写操作分离：

```java
// 写模型：标准的聚合仓储
public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(OrderId orderId);
    void remove(Order order);
}

// 读模型：专门用于查询的服务
public interface OrderQueryService {
    List<OrderSummary> findOrderSummariesByCustomer(CustomerId customerId);
    OrderStatistics getOrderStatisticsForPeriod(LocalDate from, LocalDate to);
    List<OrderReportItem> generateOrderReport(OrderReportCriteria criteria);
}
```

### 6.3 批量操作的处理

当需要处理大量聚合时，要注意性能优化：

```java
public interface OrderRepository {
    
    // 标准的单个聚合操作
    void save(Order order);
    
    // 批量操作
    void saveAll(Collection<Order> orders);
    
    // 流式处理大量数据
    Stream<Order> findOrdersForProcessing(LocalDate date);
    
    // 分页处理
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}
```

---

## 7. 测试策略

### 7.1 工厂的测试

```java
public class OrderFactoryTest {
    
    private OrderFactory orderFactory;
    private CustomerRepository mockCustomerRepository;
    private ProductCatalogService mockCatalogService;
    
    @BeforeEach
    void setUp() {
        mockCustomerRepository = mock(CustomerRepository.class);
        mockCatalogService = mock(ProductCatalogService.class);
        orderFactory = new OrderFactory(mockCustomerRepository, mockCatalogService);
    }
    
    @Test
    void shouldCreateValidOrderWithValidInputs() {
        // Given
        CustomerId customerId = CustomerId.generate();
        Customer customer = createValidCustomer(customerId);
        List<OrderItemRequest> itemRequests = createValidItemRequests();
        
        when(mockCustomerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(mockCatalogService.getProductInfo(any())).thenReturn(createValidProductInfo());
        
        CreateOrderRequest request = CreateOrderRequest.builder()
            .customerId(customerId)
            .items(itemRequests)
            .shippingAddress(createValidAddress())
            .build();
        
        // When
        Order order = orderFactory.createOrder(request);
        
        // Then
        assertThat(order).isNotNull();
        assertThat(order.getCustomerId()).isEqualTo(customerId);
        assertThat(order.getItems()).hasSize(itemRequests.size());
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
    }
    
    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        // Given
        CustomerId nonExistentCustomerId = CustomerId.generate();
        when(mockCustomerRepository.findById(nonExistentCustomerId))
            .thenReturn(Optional.empty());
        
        CreateOrderRequest request = CreateOrderRequest.builder()
            .customerId(nonExistentCustomerId)
            .items(createValidItemRequests())
            .shippingAddress(createValidAddress())
            .build();
        
        // When & Then
        assertThrows(CustomerNotFoundException.class, 
                    () -> orderFactory.createOrder(request));
    }
}
```

### 7.2 仓储的测试

```java
public class JpaOrderRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private JpaOrderRepository orderRepository;
    
    @Test
    void shouldSaveAndFindOrder() {
        // Given
        Order order = createTestOrder();
        
        // When
        orderRepository.save(order);
        entityManager.flush();
        entityManager.clear();
        
        Optional<Order> foundOrder = orderRepository.findById(order.getId());
        
        // Then
        assertThat(foundOrder).isPresent();
        assertThat(foundOrder.get().getCustomerId()).isEqualTo(order.getCustomerId());
        assertThat(foundOrder.get().getItems()).hasSize(order.getItems().size());
    }
    
    @Test
    void shouldFindOrdersByCustomer() {
        // Given
        CustomerId customerId = CustomerId.generate();
        Order order1 = createTestOrderForCustomer(customerId);
        Order order2 = createTestOrderForCustomer(customerId);
        Order orderForDifferentCustomer = createTestOrderForCustomer(CustomerId.generate());
        
        orderRepository.save(order1);
        orderRepository.save(order2);
        orderRepository.save(orderForDifferentCustomer);
        entityManager.flush();
        
        // When
        List<Order> orders = orderRepository.findByCustomer(customerId);
        
        // Then
        assertThat(orders).hasSize(2);
        assertThat(orders).extracting(Order::getId)
            .containsExactlyInAnyOrder(order1.getId(), order2.getId());
    }
}
```

---

## 📝 自我检测

### 检测题1：工厂设计选择
对于以下场景，应该选择哪种工厂实现方式？

**场景A**：创建一个简单的用户账户，只需要验证邮箱格式和密码强度。
**场景B**：创建一个复杂的保险单，需要调用多个外部服务进行风险评估、价格计算等。

### 检测题2：仓储接口设计
为一个图书馆管理系统的Book聚合设计仓储接口，考虑以下业务需求：
- 按ISBN查找图书
- 查找某作者的所有图书
- 查找可借阅的图书
- 查找超期未还的图书

### 检测题3：依赖倒置理解
以下哪种设计更符合DDD的依赖倒置原则？

**选项A**：
```java
// 在领域层
public class OrderService {
    private JpaOrderRepository repository; // 直接依赖具体实现
}
```

**选项B**：
```java
// 在领域层
public interface OrderRepository { }
public class OrderService {
    private OrderRepository repository; // 依赖抽象接口
}

// 在基础设施层
public class JpaOrderRepository implements OrderRepository { }
```

### 答案与解析

**检测题1答案**：
- **场景A**：使用工厂方法，在User类中提供静态方法
- **场景B**：使用专用工厂类，封装复杂的创建逻辑和外部依赖

**检测题2答案**：
```java
public interface BookRepository {
    void save(Book book);
    Optional<Book> findByIsbn(ISBN isbn);
    List<Book> findByAuthor(String author);
    List<Book> findAvailableBooks();
    List<Book> findOverdueBooks();
}
```

**检测题3答案**：选项B更符合DDD原则
- 领域层定义接口，不依赖具体实现
- 基础设施层实现接口，依赖关系被倒置

---

## 🎯 章节总结

**工厂模式的核心价值**：
- 封装复杂的创建逻辑
- 确保对象的有效性
- 提供清晰的创建意图表达

**仓储模式的核心价值**：
- 为领域提供集合式的访问接口
- 隐藏持久化技术细节
- 支持依赖倒置原则

**设计原则总结**：
1. **工厂负责创建，仓储负责持久化** - 职责分离
2. **使用领域语言** - 接口设计要反映业务意图
3. **只为聚合根提供仓储** - 维护聚合边界
4. **依赖倒置** - 领域层定义接口，基础设施层实现

**实践建议**：
- 简单创建用工厂方法，复杂创建用专用工厂
- 先用内存实现验证设计，再提供生产实现
- 测试时mock仓储接口而非具体实现
- 保持仓储接口简洁，复杂查询考虑分离

通过工厂和仓储模式，你已经掌握了聚合完整生命周期的管理艺术。下一章，我们将学习如何通过领域服务和领域事件来处理更复杂的业务场景，让你的领域模型变得更加强大和灵活。