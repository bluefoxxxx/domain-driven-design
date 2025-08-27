# 第十三章：现有系统重构策略

> **章节目标**：掌握从现有MVC系统向DDD架构重构的实用策略和最佳实践

## 13.1 重构前的现状评估

### 重构可行性评估

在投入大量时间和资源进行重构之前，我们必须客观评估现有系统的状态和重构的必要性。

**典型需要重构的MVC项目症状：**

1. **臃肿的Service层**
   - 单个Service类动辄上千行代码
   - 承载了大量不相关的业务逻辑
   - 方法职责不清晰，相互交叉调用

2. **贫血的领域模型**
   - Entity类只有getter/setter方法
   - 业务逻辑完全散落在Service中
   - 数据结构与业务行为分离

3. **复杂的数据库依赖**
   - 业务逻辑与SQL语句紧密耦合
   - 跨表操作随处可见
   - 数据库成为了业务逻辑的载体

4. **测试困难**
   - 单元测试需要大量Mock
   - 集成测试运行缓慢且不稳定
   - 业务逻辑难以独立验证

### 重构价值评估矩阵

| **评估维度** | **高价值（适合重构）** | **中等价值（需规划）** | **低价值（需慎重）** |
|------------|---------------------|---------------------|------------------|
| **业务复杂度** | 规则丰富，逻辑复杂，频繁变更 | 中等复杂，有明确边界 | 简单CRUD，逻辑单一 |
| **维护成本** | Bug频繁，修改困难，影响面大 | 偶有问题，修改需要小心 | 运行稳定，很少需要修改 |
| **团队能力** | 有OOP基础，愿意学习 | 部分有经验，需培训 | 缺乏OOP经验，学习意愿低 |
| **项目资源** | 有时间投入，管理层支持 | 中等时间压力 | 高压交付，无重构窗口 |

## 13.2 绞杀者模式重构策略

**绞杀者模式（Strangler Fig Pattern）** 是重构大型遗留系统的最佳实践，它的核心思想是逐步替代，而非一次性重写。

### 重构路线图

**第一阶段：建立新的基础设施（2-4周）**

首先建立新旧系统并存的项目结构：

```
project-root/
├── legacy/                    # 现有MVC代码（保持不变）  
│   ├── controller/
│   ├── service/
│   └── dao/
├── domain/                   # 新的领域层
├── application/             # 新的应用层
├── infrastructure/          # 新的基础设施层
└── adapter/                # 新旧系统适配器
```

**第二阶段：选择合适的切入点（4-6周）**

最佳的重构切入点应该具备：
- **业务价值高**：对核心业务流程有重要影响
- **相对独立**：与其他模块耦合度较低  
- **变更频繁**：经常需要修改的功能点
- **逻辑复杂**：包含丰富的业务规则

### 实际案例：订单处理模块重构

**重构前的MVC实现：**

```java
// 原有的臃肿Service（需要重构）
@Service
public class OrderService {
    @Autowired private OrderDao orderDao;
    @Autowired private ProductDao productDao; 
    @Autowired private UserDao userDao;
    
    // 一个方法处理了太多职责
    public Long createOrder(CreateOrderRequest request) {
        // 验证用户
        UserEntity user = userDao.findById(request.getUserId());
        if (user == null || !user.getStatus().equals("ACTIVE")) {
            throw new RuntimeException("用户状态异常");
        }
        
        // 验证商品和计算价格
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (OrderItemRequest item : request.getItems()) {
            ProductEntity product = productDao.findById(item.getProductId());
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("库存不足");
            }
            totalPrice = totalPrice.add(
                product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }
        
        // 应用折扣逻辑
        if (user.getVipLevel() >= 3) {
            totalPrice = totalPrice.multiply(BigDecimal.valueOf(0.9));
        }
        
        // 扣减库存
        for (OrderItemRequest item : request.getItems()) {
            ProductEntity product = productDao.findById(item.getProductId());
            product.setStock(product.getStock() - item.getQuantity());
            productDao.update(product);
        }
        
        // 创建订单
        OrderEntity order = new OrderEntity();
        order.setUserId(request.getUserId());
        order.setTotalPrice(totalPrice);
        order.setStatus("PENDING");
        // ... 设置其他属性
        
        return orderDao.save(order).getId();
    }
}
```

**重构后的DDD实现：**

```java
// 新的领域模型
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
        validateOrderItems(items);
        
        Money originalAmount = calculateTotalAmount(items);
        Money finalAmount = applyCustomerDiscount(originalAmount, customerLevel);
        
        Order order = new Order();
        order.id = OrderId.generate();
        order.customerId = customerId;
        order.items = new ArrayList<>(items);
        order.totalAmount = finalAmount;
        order.status = OrderStatus.PENDING;
        
        return order;
    }
    
    // 业务逻辑封装在领域对象中
    private static Money applyCustomerDiscount(Money originalAmount, CustomerLevel level) {
        return switch (level) {
            case VIP -> originalAmount.multiply(0.9);
            case GOLD -> originalAmount.multiply(0.95);
            default -> originalAmount;
        };
    }
    
    // 业务不变量保护
    private static void validateOrderItems(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("订单必须包含至少一个商品");
        }
    }
}

// 应用服务协调领域对象
@Service
public class OrderApplicationService {
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final OrderRepository orderRepository;
    
    @Transactional
    public OrderId createOrder(CreateOrderCommand command) {
        // 1. 加载必要的领域对象
        Customer customer = customerRepository.findById(command.getCustomerId())
            .orElseThrow(() -> new CustomerNotFoundException("客户不存在"));
            
        List<OrderItem> items = buildOrderItems(command.getItems());
        
        // 2. 验证库存（通过领域服务）
        inventoryService.validateAndReserve(items);
        
        // 3. 使用领域对象创建订单
        Order order = Order.create(
            customer.getId(),
            items, 
            customer.getLevel()
        );
        
        // 4. 持久化
        orderRepository.save(order);
        
        return order.getId();
    }
}
```

## 13.3 新旧系统数据一致性策略

### 双写策略

在过渡期间，新旧系统需要同时工作，确保数据一致性是关键挑战：

```java
@Service
public class DualWriteOrderService {
    private final LegacyOrderService legacyService;
    private final OrderApplicationService newService;
    
    @Transactional
    public Long createOrder(CreateOrderRequest request) {
        try {
            // 1. 先写入新系统
            OrderId newOrderId = newService.createOrder(
                convertToCommand(request)
            );
            
            // 2. 再写入旧系统（保持兼容性）
            Long legacyOrderId = legacyService.createOrder(request);
            
            // 3. 建立ID映射关系
            orderIdMappingService.addMapping(newOrderId, legacyOrderId);
            
            return legacyOrderId; // 暂时返回旧系统ID保持兼容
            
        } catch (Exception e) {
            // 回滚处理
            log.error("双写操作失败", e);
            throw e;
        }
    }
}
```

### 数据同步策略

**策略一：数据库视图抽象层**

通过数据库视图统一新旧数据格式：

```sql
-- 创建统一的订单视图
CREATE VIEW unified_order_view AS
SELECT 
    CASE 
        WHEN new_orders.id IS NOT NULL THEN CONCAT('NEW_', new_orders.id)
        ELSE CONCAT('LEGACY_', legacy_orders.id)
    END as unified_id,
    COALESCE(new_orders.customer_id, legacy_orders.user_id) as customer_id,
    COALESCE(new_orders.total_amount, legacy_orders.total_price) as amount,
    CASE 
        WHEN new_orders.status = 'PENDING' THEN 'PENDING'
        WHEN legacy_orders.status = 'PAID' THEN 'CONFIRMED'
        ELSE 'CANCELLED'
    END as order_status
FROM new_orders 
FULL OUTER JOIN legacy_orders ON false; -- 避免重复数据
```

**策略二：事件驱动的数据同步**

```java
@Component
public class DataSynchronizer {
    
    @EventListener
    public void syncOrderCreation(OrderCreated event) {
        // 新系统创建订单时，同步到旧系统
        try {
            legacyOrderService.createLegacyOrder(
                convertToLegacyFormat(event)
            );
        } catch (Exception e) {
            // 记录失败，可以后续补偿
            log.error("订单同步失败: {}", event.getOrderId(), e);
            syncFailureHandler.handleFailure(event);
        }
    }
}
```

## 13.4 团队并行开发策略

### 团队分工模式

**建议的团队分工：**
- **DDD专家组（20%人力）**：设计领域模型，制定重构标准
- **重构实施组（50%人力）**：按照设计实施具体重构
- **维护保障组（30%人力）**：维护现有系统，处理紧急问题

### 并行开发的协调机制

**通过配置切换实现渐进式发布：**

```java
@Configuration
public class OrderServiceConfiguration {
    
    @Bean
    @ConditionalOnProperty(name = "order.service.impl", havingValue = "legacy")
    public OrderService legacyOrderService() {
        return new LegacyOrderServiceImpl();
    }
    
    @Bean  
    @ConditionalOnProperty(name = "order.service.impl", havingValue = "ddd")
    public OrderService dddOrderService() {
        return new DDDOrderServiceImpl();
    }
    
    @Bean
    @ConditionalOnProperty(name = "order.service.impl", havingValue = "dual")
    public OrderService dualWriteOrderService() {
        return new DualWriteOrderService();
    }
}
```

### 接口兼容性保证

**建立适配器层保持接口兼容：**

```java
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderServiceFacade orderServiceFacade;
    
    @PostMapping
    public ResponseEntity<CreateOrderResponse> createOrder(
        @RequestBody CreateOrderRequest request
    ) {
        // 通过门面模式屏蔽内部实现变化
        OrderId orderId = orderServiceFacade.createOrder(request);
        return ResponseEntity.ok(new CreateOrderResponse(orderId.getValue()));
    }
}

@Service
public class OrderServiceFacade {
    @Value("${order.service.impl:legacy}")
    private String serviceImpl;
    
    public OrderId createOrder(CreateOrderRequest request) {
        return switch (serviceImpl) {
            case "ddd" -> dddOrderService.createOrder(convertToCommand(request));
            case "dual" -> dualWriteService.createOrder(request);
            default -> OrderId.of(legacyOrderService.createOrder(request));
        };
    }
}
```

## 13.5 风险控制与进度追踪

### 关键指标监控

**建立量化的重构进度指标：**

```java
@Component
public class RefactoringMetrics {
    
    public RefactoringReport generateReport() {
        return RefactoringReport.builder()
            .legacyCodeLines(calculateLegacyLines())
            .dddCodeLines(calculateDddLines()) 
            .migrationPercentage(calculateMigrationProgress())
            .testCoverage(calculateTestCoverage())
            .businessFunctionCoverage(calculateBusinessCoverage())
            .performanceComparison(comparePerformance())
            .build();
    }
    
    private double calculateMigrationProgress() {
        long totalBusinessFunctions = getTotalBusinessFunctions();
        long migratedFunctions = getMigratedBusinessFunctions();
        return (double) migratedFunctions / totalBusinessFunctions * 100;
    }
}
```

### 回滚预案

**制定完整的回滚策略：**

1. **配置回滚**：通过配置快速切换到旧系统
2. **数据回滚**：保持旧系统数据的完整性
3. **功能回滚**：确保关键业务功能的连续性
4. **监控报警**：及时发现问题并触发回滚

```java
@Component
public class RollbackManager {
    
    @EventListener
    public void handleSystemFailure(SystemFailureEvent event) {
        if (shouldTriggerRollback(event)) {
            log.warn("系统异常，开始回滚: {}", event.getError());
            
            // 1. 切换服务实现
            configurationManager.setProperty("order.service.impl", "legacy");
            
            // 2. 通知相关系统
            notifySystemRollback();
            
            // 3. 记录回滚事件
            rollbackEventRepository.save(new RollbackEvent(event));
        }
    }
}
```

## 自我检测

1. **评估题**：给定一个电商系统，包含用户管理、商品管理、订单处理、支付处理四个模块，其中订单处理Service有2000行代码，如何评估重构的价值和可行性？

2. **设计题**：设计一个防腐层（Anti-Corruption Layer），将遗留系统的用户数据结构转换为新的DDD用户聚合，需要处理字段命名不一致和数据完整性问题。

3. **策略题**：制定一个6个月的重构计划，包括里程碑设置、风险控制点和成功标准，要求在重构期间业务功能不能中断。

通过系统性的重构策略，我们可以在保证业务连续性的前提下，逐步将遗留系统改造为清晰的DDD架构。下一章将探讨如何在这个过程中进行渐进式的DDD改造。