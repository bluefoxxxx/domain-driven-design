# 六边形架构与现代Java：DDD友好的架构模式

## 📖 本章概览

完成了DDD战略设计和战术设计的理论学习后，我们面临一个关键问题：如何将这些理论在现代Java项目中具体落地？传统的三层架构虽然简单易懂，但在实施DDD时存在一些天然的局限性。

**六边形架构（Hexagonal Architecture）**，又称**端口与适配器（Ports and Adapters）**，为DDD的实施提供了理想的架构基础。它不仅能够很好地保护领域模型的纯净性，还能提供出色的可测试性和技术演进的灵活性。

## 🎯 学习目标

- 理解传统分层架构在DDD实施中的局限性
- 掌握六边形架构的核心理念和设计原则
- 学会在现代Java项目中构建六边形架构
- 理解端口与适配器的设计模式
- 掌握依赖倒置在架构设计中的应用

---

## 1. 传统分层架构的局限性

### 1.1 经典三层架构回顾

传统的三层架构是我们最熟悉的设计模式：

```
┌─────────────────────┐
│   表示层 (Web)       │  ← Controllers, Views
├─────────────────────┤
│   业务层 (Service)   │  ← Services, Business Logic  
├─────────────────────┤
│   数据层 (DAO)      │  ← Repositories, Database
└─────────────────────┘
```

**依赖关系**：上层依赖下层，数据层是整个系统的基础。

### 1.2 在DDD实施中的问题

虽然三层架构简单清晰，但在DDD实践中暴露出一些问题：

#### 问题1：业务逻辑泄露

**现象描述**：
业务逻辑分散在多个层次中，特别是Service层和DAO层都可能包含业务规则。

**实际案例**：
```java
// Controller层包含业务逻辑
@RestController
public class OrderController {
    @PostMapping("/orders")
    public ResponseEntity<String> createOrder(@RequestBody CreateOrderRequest request) {
        // 业务验证逻辑出现在Controller中
        if (request.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body("订单不能为空");
        }
        
        // 业务计算逻辑也在Controller中
        BigDecimal total = request.getItems().stream()
            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        orderService.createOrder(request, total);
        return ResponseEntity.ok("订单创建成功");
    }
}

// Service层的业务逻辑
@Service
public class OrderService {
    @Transactional
    public void createOrder(CreateOrderRequest request, BigDecimal total) {
        // 更多业务逻辑
        if (total.compareTo(new BigDecimal("1000")) > 0) {
            // 大额订单需要审批
            orderDao.save(createPendingOrder(request, total));
            notificationService.notifyApprover(request);
        } else {
            orderDao.save(createConfirmedOrder(request, total));
        }
    }
}

// DAO层也有业务逻辑
@Repository
public class OrderDao {
    public void save(Order order) {
        // 数据库层面的业务规则
        if (order.getStatus().equals("CONFIRMED")) {
            // 自动扣减库存
            inventoryDao.deductInventory(order.getItems());
        }
        
        entityManager.persist(order);
    }
}
```

**问题分析**：
- 订单总金额计算逻辑在Controller中
- 大额订单审批逻辑在Service中
- 库存扣减逻辑在DAO中
- 业务规则分散，难以理解和维护

#### 问题2：技术耦合严重

**现象描述**：
业务逻辑与技术实现高度耦合，更换技术方案成本高。

**实际案例**：
```java
@Service
public class OrderService {
    @Autowired
    private OrderDao orderDao;  // 直接依赖JPA技术
    @Autowired
    private RedisTemplate redisTemplate;  // 直接依赖Redis
    @Autowired
    private RabbitTemplate rabbitTemplate;  // 直接依赖RabbitMQ
    
    @Transactional  // 直接依赖Spring事务
    public void processOrder(Long orderId) {
        // 业务逻辑与JPA Query混合
        Order order = orderDao.findById(orderId);
        
        // 业务逻辑与Redis操作混合
        String lockKey = "order_lock_" + orderId;
        if (!redisTemplate.opsForValue().setIfAbsent(lockKey, "1")) {
            throw new OrderProcessingException("订单正在处理中");
        }
        
        try {
            // 核心业务逻辑
            order.setStatus("PROCESSING");
            validateOrderItems(order);
            
            // 业务逻辑与消息队列混合
            OrderProcessedEvent event = new OrderProcessedEvent(order);
            rabbitTemplate.convertAndSend("order.exchange", "order.processed", event);
            
        } finally {
            redisTemplate.delete(lockKey);
        }
    }
}
```

**问题分析**：
- Service直接依赖具体的技术框架
- 更换Redis为其他缓存方案需要修改业务代码
- 更换消息队列需要修改核心业务逻辑
- 单元测试需要大量的Mock

#### 问题3：测试复杂度高

**现象描述**：
由于层次间的紧耦合，单元测试需要启动大量的基础设施。

**测试困难的例子**：
```java
@SpringBootTest  // 需要启动完整的Spring上下文
@TestPropertySource(locations = "classpath:application-test.properties")
public class OrderServiceTest {
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private TestEntityManager entityManager;
    
    @MockBean
    private RedisTemplate redisTemplate;  // 需要Mock Redis
    
    @MockBean
    private RabbitTemplate rabbitTemplate;  // 需要Mock MQ
    
    @Test
    public void testProcessOrder() {
        // 测试准备工作复杂
        Order order = new Order();
        // ... 设置order属性
        entityManager.persistAndFlush(order);
        
        // 配置Mock行为
        when(redisTemplate.opsForValue().setIfAbsent(anyString(), anyString()))
            .thenReturn(true);
        
        // 执行测试
        orderService.processOrder(order.getId());
        
        // 验证结果 - 需要查询数据库
        Order result = entityManager.find(Order.class, order.getId());
        assertEquals("PROCESSING", result.getStatus());
        
        // 验证外部调用
        verify(rabbitTemplate).convertAndSend(anyString(), anyString(), any());
    }
}
```

**问题分析**：
- 测试需要完整的Spring容器
- 需要真实的数据库连接
- 需要Mock大量的外部依赖
- 测试运行缓慢，反馈周期长

### 1.3 DDD需要什么样的架构

基于前面的问题分析，我们可以总结出DDD理想架构的需求：

#### 需求1：领域核心保护
- **领域逻辑集中**：所有业务规则都应该在领域层
- **技术无关性**：领域层不应该依赖任何技术框架
- **纯粹性**：领域对象应该是纯Java对象（POJO）

#### 需求2：依赖关系清晰
- **依赖倒置**：高层模块不应该依赖低层模块
- **接口隔离**：通过接口定义依赖关系
- **单一职责**：每个层次有明确的职责边界

#### 需求3：高可测试性
- **独立测试**：领域逻辑可以脱离基础设施测试
- **快速反馈**：单元测试应该快速运行
- **简单Mock**：最小化Mock的复杂度

---

## 2. 六边形架构的核心理念

### 2.1 架构概念

**六边形架构**由Alistair Cockburn于2005年提出，核心思想是：
> 将应用程序的业务核心与外部世界隔离，通过端口和适配器进行交互。

#### 核心组成部分

```
            外部世界
         ┌─────────────┐
    Web  │     UI      │  Database
适配器   │             │    适配器
    ┌────┼─────────────┼────┐
    │    │             │    │
    │ ┌──▼───────────▼──┐   │
    │ │                 │   │
    │ │   应用程序核心    │   │  ← 领域层 + 应用层
    │ │  (业务逻辑)      │   │
    │ │                 │   │
    │ └──▲───────────▲──┘   │
    │    │             │    │
    └────┼─────────────┼────┘
消息队列  │             │  邮件服务
 适配器   │             │   适配器
         └─────────────┘
            外部世界
```

#### 六边形的寓意

**为什么是"六边形"？**
- 不是因为一定要有6个边
- 而是强调**多个方向**的外部交互
- 可以从任意方向访问应用核心
- 避免了传统"上下层"的思维局限

### 2.2 端口（Ports）

**端口**是应用核心定义的接口，代表业务功能的访问点。

#### 输入端口（Input Ports）
定义外部如何使用应用程序的功能：

```java
// 订单处理的输入端口
public interface OrderProcessingUseCase {
    OrderResult processOrder(ProcessOrderCommand command);
    OrderResult cancelOrder(CancelOrderCommand command);
    OrderInfo getOrderInfo(OrderId orderId);
}

// 用户管理的输入端口  
public interface UserManagementUseCase {
    UserResult registerUser(RegisterUserCommand command);
    UserResult updateUser(UpdateUserCommand command);
    boolean authenticateUser(String email, String password);
}
```

**特点**：
- 定义在应用层
- 使用领域语言命名
- 不包含技术实现细节
- 代表用例（Use Case）

#### 输出端口（Output Ports）
定义应用程序如何与外部世界交互：

```java
// 数据持久化的输出端口
public interface OrderRepository {
    Optional<Order> findById(OrderId id);
    void save(Order order);
    List<Order> findByCustomerId(CustomerId customerId);
}

// 外部通知的输出端口
public interface NotificationService {
    void sendOrderConfirmation(OrderId orderId, Email customerEmail);
    void sendOrderStatusUpdate(OrderId orderId, OrderStatus status);
}

// 外部服务集成的输出端口
public interface PaymentGateway {
    PaymentResult processPayment(PaymentRequest request);
    void refundPayment(PaymentId paymentId, Money amount);
}
```

**特点**：
- 定义在领域层或应用层
- 抽象外部依赖
- 实现依赖倒置原则
- 便于测试和替换实现

### 2.3 适配器（Adapters）

**适配器**是端口接口的具体实现，位于六边形的外部。

#### 输入适配器（Input Adapters）
将外部请求适配到应用程序的端口：

```java
// REST API适配器
@RestController
@RequestMapping("/api/orders")
public class OrderRestController {
    
    private final OrderProcessingUseCase orderProcessingUseCase;
    
    public OrderRestController(OrderProcessingUseCase orderProcessingUseCase) {
        this.orderProcessingUseCase = orderProcessingUseCase;
    }
    
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        // 将HTTP请求转换为领域命令
        ProcessOrderCommand command = ProcessOrderCommand.builder()
            .customerId(CustomerId.of(request.getCustomerId()))
            .items(convertToOrderItems(request.getItems()))
            .shippingAddress(convertToAddress(request.getAddress()))
            .build();
        
        // 调用应用核心
        OrderResult result = orderProcessingUseCase.processOrder(command);
        
        // 将领域结果转换为HTTP响应
        return ResponseEntity.ok(OrderResponse.from(result));
    }
}

// 消息队列适配器
@Component
public class OrderEventListener {
    
    private final OrderProcessingUseCase orderProcessingUseCase;
    
    @EventListener
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        ProcessOrderCommand command = ProcessOrderCommand.builder()
            .orderId(OrderId.of(event.getOrderId()))
            .build();
        
        orderProcessingUseCase.processOrder(command);
    }
}
```

#### 输出适配器（Output Adapters）
实现输出端口，连接外部系统：

```java
// JPA数据库适配器
@Repository
public class JpaOrderRepository implements OrderRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    public Optional<Order> findById(OrderId id) {
        OrderJpaEntity entity = entityManager.find(OrderJpaEntity.class, id.getValue());
        return Optional.ofNullable(entity).map(this::toDomain);
    }
    
    @Override
    public void save(Order order) {
        OrderJpaEntity entity = toJpaEntity(order);
        entityManager.merge(entity);
    }
    
    // 领域对象与JPA实体的转换
    private Order toDomain(OrderJpaEntity entity) {
        return Order.builder()
            .id(OrderId.of(entity.getId()))
            .customerId(CustomerId.of(entity.getCustomerId()))
            .items(convertItems(entity.getItems()))
            .total(Money.of(entity.getTotalAmount(), entity.getCurrency()))
            .status(OrderStatus.valueOf(entity.getStatus()))
            .build();
    }
}

// 邮件服务适配器
@Component
public class EmailNotificationAdapter implements NotificationService {
    
    private final JavaMailSender mailSender;
    
    @Override
    public void sendOrderConfirmation(OrderId orderId, Email customerEmail) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(customerEmail.getValue());
        message.setSubject("订单确认");
        message.setText("您的订单 " + orderId.getValue() + " 已确认");
        
        mailSender.send(message);
    }
}
```

---

## 3. 现代Java项目结构设计

### 3.1 模块化项目结构

基于六边形架构的现代Java项目应该采用清晰的模块化结构：

```
project-root/
├── pom.xml                          # 父POM文件
│
├── domain/                          # 领域层模块
│   ├── pom.xml                      # 无任何外部依赖
│   └── src/main/java/
│       ├── model/                   # 聚合、实体、值对象
│       │   ├── Order.java
│       │   ├── OrderItem.java
│       │   ├── Money.java
│       │   └── CustomerId.java
│       ├── repository/              # 仓储接口（输出端口）
│       │   ├── OrderRepository.java
│       │   └── CustomerRepository.java
│       ├── service/                 # 领域服务
│       │   └── OrderDomainService.java
│       └── event/                   # 领域事件
│           ├── OrderPlaced.java
│           └── OrderCancelled.java
│
├── application/                     # 应用层模块
│   ├── pom.xml                      # 只依赖domain模块
│   └── src/main/java/
│       ├── usecase/                 # 用例接口（输入端口）
│       │   ├── OrderProcessingUseCase.java
│       │   └── OrderQueryUseCase.java
│       ├── service/                 # 应用服务（实现用例）
│       │   ├── OrderApplicationService.java
│       │   └── OrderQueryService.java
│       ├── command/                 # 命令对象
│       │   ├── ProcessOrderCommand.java
│       │   └── CancelOrderCommand.java
│       └── dto/                     # 数据传输对象
│           ├── OrderDto.java
│           └── CustomerDto.java
│
├── infrastructure/                  # 基础设施层模块
│   ├── pom.xml                      # 依赖application和domain模块
│   └── src/main/java/
│       ├── web/                     # Web适配器
│       │   ├── OrderController.java
│       │   ├── CustomerController.java
│       │   └── dto/                 # Web层的DTO
│       │       ├── CreateOrderRequest.java
│       │       └── OrderResponse.java
│       ├── persistence/             # 持久化适配器
│       │   ├── JpaOrderRepository.java
│       │   ├── entity/              # JPA实体
│       │   │   ├── OrderEntity.java
│       │   │   └── CustomerEntity.java
│       │   └── mapper/              # 实体映射器
│       │       └── OrderEntityMapper.java
│       ├── messaging/               # 消息队列适配器
│       │   ├── OrderEventPublisher.java
│       │   └── PaymentEventListener.java
│       └── external/                # 外部服务适配器
│           ├── EmailService.java
│           └── PaymentGatewayClient.java
│
└── bootstrap/                       # 启动模块
    ├── pom.xml                      # 依赖所有模块
    └── src/main/java/
        ├── Application.java         # Spring Boot启动类
        └── config/                  # 配置类
            ├── DatabaseConfig.java
            └── WebConfig.java
```

### 3.2 依赖关系管理

#### Maven父POM配置
```xml
<project>
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.company</groupId>
    <artifactId>order-management</artifactId>
    <version>1.0.0</version>
    <packaging>pom</packaging>
    
    <modules>
        <module>domain</module>
        <module>application</module>
        <module>infrastructure</module>
        <module>bootstrap</module>
    </modules>
    
    <properties>
        <java.version>21</java.version>
        <spring-boot.version>3.1.0</spring-boot.version>
        <junit.version>5.9.2</junit.version>
    </properties>
    
    <dependencyManagement>
        <dependencies>
            <!-- Spring Boot BOM -->
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
```

#### 领域层POM（最纯净）
```xml
<project>
    <parent>
        <groupId>com.company</groupId>
        <artifactId>order-management</artifactId>
        <version>1.0.0</version>
    </parent>
    
    <artifactId>domain</artifactId>
    <name>Domain Layer</name>
    
    <dependencies>
        <!-- 只允许JDK标准库和必要的工具库 -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.assertj</groupId>
            <artifactId>assertj-core</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <!-- 强制检查：不允许Spring等框架依赖 -->
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-enforcer-plugin</artifactId>
                <executions>
                    <execution>
                        <id>ban-bad-dependencies</id>
                        <goals>
                            <goal>enforce</goal>
                        </goals>
                        <configuration>
                            <rules>
                                <bannedDependencies>
                                    <excludes>
                                        <exclude>org.springframework:*</exclude>
                                        <exclude>org.hibernate:*</exclude>
                                        <exclude>javax.persistence:*</exclude>
                                    </excludes>
                                </bannedDependencies>
                            </rules>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

#### 应用层POM
```xml
<project>
    <parent>
        <groupId>com.company</groupId>
        <artifactId>order-management</artifactId>
        <version>1.0.0</version>
    </parent>
    
    <artifactId>application</artifactId>
    <name>Application Layer</name>
    
    <dependencies>
        <!-- 依赖领域层 -->
        <dependency>
            <groupId>com.company</groupId>
            <artifactId>domain</artifactId>
            <version>${project.version}</version>
        </dependency>
        
        <!-- 允许少量框架依赖，用于依赖注入和事务管理 -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-tx</artifactId>
        </dependency>
    </dependencies>
</project>
```

### 3.3 依赖注入配置

#### 使用构造函数注入
```java
// 应用服务 - 清晰的依赖关系
@Service
public class OrderApplicationService implements OrderProcessingUseCase {
    
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final NotificationService notificationService;
    private final DomainEventPublisher eventPublisher;
    
    // 构造函数注入 - 依赖关系一目了然
    public OrderApplicationService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            NotificationService notificationService,
            DomainEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.notificationService = notificationService;
        this.eventPublisher = eventPublisher;
    }
    
    @Override
    @Transactional
    public OrderResult processOrder(ProcessOrderCommand command) {
        // 1. 从仓储加载聚合
        Customer customer = customerRepository.findById(command.getCustomerId())
            .orElseThrow(() -> new CustomerNotFoundException(command.getCustomerId()));
        
        // 2. 创建订单聚合
        Order order = Order.create(
            command.getCustomerId(),
            command.getItems(),
            command.getShippingAddress()
        );
        
        // 3. 执行业务逻辑
        order.process();
        
        // 4. 保存聚合
        orderRepository.save(order);
        
        // 5. 发布事件
        eventPublisher.publish(new OrderPlaced(order.getId()));
        
        // 6. 发送通知
        notificationService.sendOrderConfirmation(order.getId(), customer.getEmail());
        
        return OrderResult.success(order.getId());
    }
}
```

#### 配置类组装依赖
```java
@Configuration
public class ApplicationConfiguration {
    
    // 输入端口实现
    @Bean
    public OrderProcessingUseCase orderProcessingUseCase(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            NotificationService notificationService,
            DomainEventPublisher eventPublisher) {
        return new OrderApplicationService(
            orderRepository, 
            customerRepository, 
            notificationService, 
            eventPublisher
        );
    }
    
    @Bean
    public OrderQueryUseCase orderQueryUseCase(OrderRepository orderRepository) {
        return new OrderQueryService(orderRepository);
    }
}

@Configuration
public class InfrastructureConfiguration {
    
    // 输出端口实现
    @Bean
    public OrderRepository orderRepository(EntityManager entityManager) {
        return new JpaOrderRepository(entityManager);
    }
    
    @Bean
    public NotificationService notificationService(JavaMailSender mailSender) {
        return new EmailNotificationService(mailSender);
    }
    
    @Bean
    public DomainEventPublisher eventPublisher(ApplicationEventPublisher publisher) {
        return new SpringEventPublisher(publisher);
    }
}
```

---

## 4. 实际实现示例

### 4.1 领域层实现

```java
// 订单聚合根
public class Order {
    private final OrderId id;
    private final CustomerId customerId;
    private final List<OrderItem> items;
    private Money totalAmount;
    private OrderStatus status;
    private final Instant createdAt;
    
    // 私有构造函数，防止无效状态
    private Order(OrderId id, CustomerId customerId, List<OrderItem> items) {
        this.id = requireNonNull(id, "Order ID cannot be null");
        this.customerId = requireNonNull(customerId, "Customer ID cannot be null");
        this.items = new ArrayList<>(requireNonNull(items, "Order items cannot be null"));
        this.createdAt = Instant.now();
        this.status = OrderStatus.DRAFT;
        
        calculateTotal();
        validateOrder();
    }
    
    // 工厂方法
    public static Order create(CustomerId customerId, List<OrderItem> items, Address shippingAddress) {
        OrderId orderId = OrderId.generate();
        Order order = new Order(orderId, customerId, items);
        return order;
    }
    
    // 业务行为
    public void process() {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("只能处理草稿状态的订单");
        }
        
        validateForProcessing();
        this.status = OrderStatus.CONFIRMED;
    }
    
    public void cancel(String reason) {
        if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("已发货的订单无法取消");
        }
        
        this.status = OrderStatus.CANCELLED;
    }
    
    public void addItem(OrderItem item) {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("只能向草稿订单添加商品");
        }
        
        items.add(item);
        calculateTotal();
    }
    
    private void calculateTotal() {
        this.totalAmount = items.stream()
            .map(OrderItem::getSubtotal)
            .reduce(Money.ZERO, Money::add);
    }
    
    private void validateOrder() {
        if (items.isEmpty()) {
            throw new InvalidOrderException("订单必须包含至少一个商品");
        }
        
        if (totalAmount.isNegative()) {
            throw new InvalidOrderException("订单总金额不能为负数");
        }
    }
    
    private void validateForProcessing() {
        // 额外的处理前验证逻辑
        if (totalAmount.isZero()) {
            throw new InvalidOrderException("订单金额不能为零");
        }
    }
    
    // Getters (防御性拷贝)
    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }
    
    public OrderId getId() { return id; }
    public CustomerId getCustomerId() { return customerId; }
    public Money getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
```

### 4.2 应用层实现

```java
// 用例接口
public interface OrderProcessingUseCase {
    OrderResult processOrder(ProcessOrderCommand command);
    OrderResult cancelOrder(CancelOrderCommand command);
    void addItemToOrder(AddItemCommand command);
}

// 命令对象
public record ProcessOrderCommand(
    CustomerId customerId,
    List<OrderItemDto> items,
    Address shippingAddress
) {
    public ProcessOrderCommand {
        requireNonNull(customerId, "Customer ID is required");
        requireNonNull(items, "Items are required");
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        requireNonNull(shippingAddress, "Shipping address is required");
    }
}

// 应用服务实现
@Service
@Transactional
public class OrderApplicationService implements OrderProcessingUseCase {
    
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final NotificationService notificationService;
    private final DomainEventPublisher eventPublisher;
    
    public OrderApplicationService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            NotificationService notificationService,
            DomainEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.notificationService = notificationService;
        this.eventPublisher = eventPublisher;
    }
    
    @Override
    public OrderResult processOrder(ProcessOrderCommand command) {
        try {
            // 1. 验证客户存在
            Customer customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(command.customerId()));
            
            // 2. 验证商品信息并创建订单项
            List<OrderItem> orderItems = createOrderItems(command.items());
            
            // 3. 创建订单聚合
            Order order = Order.create(
                command.customerId(),
                orderItems,
                command.shippingAddress()
            );
            
            // 4. 处理订单
            order.process();
            
            // 5. 保存订单
            orderRepository.save(order);
            
            // 6. 发布领域事件
            eventPublisher.publish(new OrderPlaced(
                order.getId(),
                order.getCustomerId(),
                order.getTotalAmount()
            ));
            
            // 7. 发送确认通知
            notificationService.sendOrderConfirmation(
                order.getId(),
                customer.getEmail()
            );
            
            return OrderResult.success(order.getId());
            
        } catch (Exception e) {
            return OrderResult.failure(e.getMessage());
        }
    }
    
    private List<OrderItem> createOrderItems(List<OrderItemDto> itemDtos) {
        return itemDtos.stream()
            .map(dto -> {
                Product product = productRepository.findById(dto.productId())
                    .orElseThrow(() -> new ProductNotFoundException(dto.productId()));
                
                return OrderItem.create(
                    dto.productId(),
                    product.getName(),
                    dto.quantity(),
                    product.getPrice()
                );
            })
            .collect(Collectors.toList());
    }
}
```

### 4.3 基础设施层实现

```java
// Web适配器
@RestController
@RequestMapping("/api/v1/orders")
public class OrderRestController {
    
    private final OrderProcessingUseCase orderProcessingUseCase;
    private final OrderQueryUseCase orderQueryUseCase;
    
    public OrderRestController(
            OrderProcessingUseCase orderProcessingUseCase,
            OrderQueryUseCase orderQueryUseCase) {
        this.orderProcessingUseCase = orderProcessingUseCase;
        this.orderQueryUseCase = orderQueryUseCase;
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @RequestBody @Valid CreateOrderRequest request) {
        
        // 转换HTTP请求到应用命令
        ProcessOrderCommand command = ProcessOrderCommand.builder()
            .customerId(CustomerId.of(request.getCustomerId()))
            .items(convertToOrderItems(request.getItems()))
            .shippingAddress(convertToAddress(request.getShippingAddress()))
            .build();
        
        // 调用应用用例
        OrderResult result = orderProcessingUseCase.processOrder(command);
        
        // 转换结果到HTTP响应
        if (result.isSuccess()) {
            OrderResponse response = OrderResponse.builder()
                .orderId(result.getOrderId().getValue())
                .status("CONFIRMED")
                .message("订单创建成功")
                .build();
            
            return ResponseEntity.ok(ApiResponse.success(response));
        } else {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(result.getErrorMessage()));
        }
    }
    
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> getOrder(@PathVariable String orderId) {
        OrderInfo orderInfo = orderQueryUseCase.getOrderInfo(OrderId.of(orderId));
        
        OrderDetailResponse response = OrderDetailResponse.from(orderInfo);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    private List<OrderItemDto> convertToOrderItems(List<CreateOrderItemRequest> items) {
        return items.stream()
            .map(item -> OrderItemDto.builder()
                .productId(ProductId.of(item.getProductId()))
                .quantity(item.getQuantity())
                .build())
            .collect(Collectors.toList());
    }
}

// JPA仓储适配器
@Repository
public class JpaOrderRepository implements OrderRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    public Optional<Order> findById(OrderId orderId) {
        OrderJpaEntity entity = entityManager.find(OrderJpaEntity.class, orderId.getValue());
        return Optional.ofNullable(entity)
            .map(this::toDomainObject);
    }
    
    @Override
    public void save(Order order) {
        OrderJpaEntity entity = fromDomainObject(order);
        
        if (entity.getId() == null) {
            entityManager.persist(entity);
        } else {
            entityManager.merge(entity);
        }
    }
    
    @Override
    public List<Order> findByCustomerId(CustomerId customerId) {
        TypedQuery<OrderJpaEntity> query = entityManager.createQuery(
            "SELECT o FROM OrderJpaEntity o WHERE o.customerId = :customerId",
            OrderJpaEntity.class
        );
        query.setParameter("customerId", customerId.getValue());
        
        return query.getResultList().stream()
            .map(this::toDomainObject)
            .collect(Collectors.toList());
    }
    
    // 领域对象与JPA实体的相互转换
    private Order toDomainObject(OrderJpaEntity entity) {
        List<OrderItem> items = entity.getItems().stream()
            .map(itemEntity -> OrderItem.create(
                ProductId.of(itemEntity.getProductId()),
                itemEntity.getProductName(),
                itemEntity.getQuantity(),
                Money.of(itemEntity.getUnitPrice(), itemEntity.getCurrency())
            ))
            .collect(Collectors.toList());
        
        return Order.reconstitute(
            OrderId.of(entity.getId()),
            CustomerId.of(entity.getCustomerId()),
            items,
            Money.of(entity.getTotalAmount(), entity.getCurrency()),
            OrderStatus.valueOf(entity.getStatus()),
            entity.getCreatedAt()
        );
    }
    
    private OrderJpaEntity fromDomainObject(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setId(order.getId().getValue());
        entity.setCustomerId(order.getCustomerId().getValue());
        entity.setTotalAmount(order.getTotalAmount().getAmount());
        entity.setCurrency(order.getTotalAmount().getCurrency().getCurrencyCode());
        entity.setStatus(order.getStatus().name());
        entity.setCreatedAt(order.getCreatedAt());
        
        List<OrderItemJpaEntity> itemEntities = order.getItems().stream()
            .map(item -> {
                OrderItemJpaEntity itemEntity = new OrderItemJpaEntity();
                itemEntity.setProductId(item.getProductId().getValue());
                itemEntity.setProductName(item.getProductName());
                itemEntity.setQuantity(item.getQuantity());
                itemEntity.setUnitPrice(item.getUnitPrice().getAmount());
                itemEntity.setCurrency(item.getUnitPrice().getCurrency().getCurrencyCode());
                itemEntity.setOrder(entity);
                return itemEntity;
            })
            .collect(Collectors.toList());
        
        entity.setItems(itemEntities);
        return entity;
    }
}
```

---

## 📝 自我检测

### 检测题1：架构理解
以下哪个说法正确描述了六边形架构？

A. 应用程序必须有6个外部接口
B. 业务逻辑位于架构的中心，外部技术通过适配器访问
C. 数据库是架构的核心，所有层都依赖数据库
D. Web层直接调用数据库层，跳过业务层

### 检测题2：依赖关系设计
在六边形架构中，以下哪种依赖关系是正确的？

A. Domain层 → Application层 → Infrastructure层
B. Infrastructure层 → Application层 → Domain层  
C. Application层 → Domain层，Infrastructure层 → Application层
D. 所有层相互依赖

### 检测题3：端口与适配器识别
以下代码片段中，哪些属于端口，哪些属于适配器？

```java
// 片段1
public interface OrderRepository {
    Optional<Order> findById(OrderId id);
    void save(Order order);
}

// 片段2
@Repository
public class JpaOrderRepository implements OrderRepository {
    // JPA实现
}

// 片段3
public interface OrderProcessingUseCase {
    OrderResult processOrder(ProcessOrderCommand command);
}

// 片段4
@RestController
public class OrderController {
    // REST API实现
}
```

### 答案与解析

**检测题1答案**：B
- 六边形架构的核心是业务逻辑位于中心
- "六边形"只是比喻，不一定要有6个接口
- 外部技术通过适配器与核心交互

**检测题2答案**：C
- Application层依赖Domain层（使用领域对象）
- Infrastructure层依赖Application层（实现用例接口）
- Domain层不依赖任何其他层

**检测题3答案**：
- 端口：片段1（OrderRepository）、片段3（OrderProcessingUseCase）
- 适配器：片段2（JpaOrderRepository）、片段4（OrderController）

---

## 🎯 章节总结

**六边形架构的核心价值**：
- **业务核心保护**：领域逻辑不受外部技术影响
- **高度可测试**：可以独立测试业务逻辑
- **技术演进灵活**：可以轻松更换外部技术
- **清晰的职责分离**：每个组件职责明确

**实施关键点**：
- **依赖倒置**：高层模块定义接口，低层模块实现接口
- **构造函数注入**：明确显示依赖关系
- **模块化设计**：通过Maven模块强制依赖约束
- **端口与适配器**：分离业务逻辑与技术实现

**现代Java优势**：
- Record类简化值对象实现
- 构造函数注入的依赖管理
- 模块化的项目结构
- 强类型的接口设计

掌握了六边形架构，你就拥有了在现代Java项目中成功实施DDD的架构基础。下一章，我们将深入探讨如何利用Java 21的新特性来构建更富表达力的领域模型。