# 阶段3：限界上下文划分 - 实战案例示例

## 1. 案例概述

本文档通过具体的业务场景展示如何使用已实现的DDD限界上下文系统，帮助学习者理解各个上下文如何协作完成复杂的业务流程。

### 1.1 业务场景
以一个典型的电商订单处理流程为例：
1. 客户浏览产品目录，选择商品
2. 添加商品到购物车，创建订单
3. 系统检查库存并预留商品
4. 客户完成支付
5. 系统扣减库存并安排发货
6. 订单完成或异常处理

### 1.2 涉及的限界上下文
- **产品目录上下文**：产品信息管理和搜索
- **订单管理上下文**：订单生命周期管理
- **库存管理上下文**：库存数量控制
- **集成层**：上下文间协调和事务管理

## 2. 产品目录上下文实战

### 2.1 产品创建和管理场景

```java
/**
 * 场景：产品经理创建新产品并管理其生命周期
 */
@Component
public class ProductManagementService {
    
    @Autowired
    private ProductRepository productRepository;
    
    /**
     * 创建新产品
     */
    public String createProduct() {
        // 1. 创建产品基本信息
        ProductName name = new ProductName("iPhone 15 Pro");
        String description = "苹果公司2023年旗舰智能手机，配备A17 Pro芯片";
        Category category = new Category("电子产品", "智能手机");
        String createdBy = "product_manager_001";
        
        // 2. 使用工厂方法创建产品
        Product product = Product.create(name, description, category, createdBy);
        
        // 3. 添加产品规格（SKU）
        Map<String, String> attributes1 = Map.of(
            "颜色", "深空黑色",
            "存储", "256GB"
        );
        product.addSKU("iPhone15Pro-256GB-Black", "256GB 深空黑色", 
                     Money.cny(new BigDecimal("8999")), attributes1);
        
        Map<String, String> attributes2 = Map.of(
            "颜色", "原色钛金属",
            "存储", "512GB"
        );
        product.addSKU("iPhone15Pro-512GB-Titanium", "512GB 原色钛金属", 
                     Money.cny(new BigDecimal("10999")), attributes2);
        
        // 4. 添加产品图片
        product.addImageUrl("https://cdn.apple.com/iphone15pro-main.jpg");
        product.addImageUrl("https://cdn.apple.com/iphone15pro-back.jpg");
        
        // 5. 添加搜索标签优化搜索
        product.addSearchTag("iPhone");
        product.addSearchTag("苹果");
        product.addSearchTag("智能手机");
        product.addSearchTag("A17芯片");
        product.addSearchTag("钛金属");
        
        // 6. 保存产品（草稿状态）
        productRepository.save(product);
        
        System.out.println("产品创建成功，ID: " + product.getId().getValue());
        return product.getId().getValue();
    }
    
    /**
     * 产品上架流程
     */
    public void publishProduct(String productId) {
        // 1. 查找产品
        Product product = productRepository.findById(new ProductId(productId))
            .orElseThrow(() -> new BusinessException("产品不存在"));
        
        try {
            // 2. 发布产品（会自动验证发布条件）
            product.publish("publisher_001");
            
            // 3. 保存状态变更
            productRepository.save(product);
            
            System.out.println("产品发布成功: " + product.getName().getValue());
            
        } catch (BusinessException e) {
            System.err.println("产品发布失败: " + e.getMessage());
            // 这里可以记录日志，通知相关人员处理
        }
    }
    
    /**
     * 产品搜索场景
     */
    public List<Product> searchProducts(String keyword) {
        List<Product> allProducts = productRepository.findPublished();
        
        return allProducts.stream()
            .filter(product -> product.matchesSearchKeyword(keyword))
            .sorted((p1, p2) -> Integer.compare(p2.getViewCount(), p1.getViewCount())) // 按浏览量排序
            .collect(Collectors.toList());
    }
}
```

### 2.2 产品搜索和展示场景

```java
/**
 * 模拟前端控制器处理产品搜索请求
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    @Autowired
    private ProductManagementService productService;
    
    /**
     * 产品搜索API
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            // 1. 执行搜索
            List<Product> products = productService.searchProducts(keyword);
            
            // 2. 分页处理
            List<Product> paginatedProducts = products.stream()
                .skip(page * size)
                .limit(size)
                .collect(Collectors.toList());
            
            // 3. 转换为DTO
            List<ProductDTO> productDTOs = paginatedProducts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            
            // 4. 更新浏览量（异步处理）
            paginatedProducts.forEach(Product::incrementViewCount);
            
            return ResponseEntity.ok(productDTOs);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
    
    private ProductDTO convertToDTO(Product product) {
        return ProductDTO.builder()
            .id(product.getId().getValue())
            .name(product.getName().getValue())
            .description(product.getDescription())
            .price(product.getDefaultSKU()
                .map(sku -> sku.getPrice().getAmount())
                .orElse(BigDecimal.ZERO))
            .imageUrl(product.getPrimaryImageUrl().orElse(""))
            .viewCount(product.getViewCount())
            .build();
    }
}
```

## 3. 订单管理上下文实战

### 3.1 订单创建和处理场景

```java
/**
 * 场景：客户下单和订单处理流程
 */
@Service
public class OrderProcessingService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    /**
     * 创建订单场景
     */
    public String createOrder(CreateOrderRequest request) {
        // 1. 创建收货地址
        ShippingAddress address = new ShippingAddress(
            request.getRecipientName(),
            request.getRecipientPhone(),
            request.getProvince(),
            request.getCity(),
            request.getDetailAddress(),
            request.getPostalCode()
        );
        
        // 2. 创建订单
        Order order = Order.create(
            request.getCustomerId(),
            request.getCustomerName(),
            request.getCustomerEmail(),
            request.getCustomerPhone(),
            address
        );
        
        // 3. 添加订单商品
        for (OrderLineRequest lineRequest : request.getOrderLines()) {
            order.addOrderLine(
                lineRequest.getProductId(),
                lineRequest.getSkuCode(),
                lineRequest.getProductName(),
                Money.cny(lineRequest.getUnitPrice()),
                lineRequest.getQuantity()
            );
        }
        
        // 4. 保存订单
        orderRepository.save(order);
        
        System.out.println("订单创建成功: " + order.getOrderNumber());
        return order.getId().getValue();
    }
    
    /**
     * 订单确认场景
     */
    public void confirmOrder(String orderId) {
        Order order = findOrderById(orderId);
        
        try {
            // 1. 确认订单（会验证前置条件）
            order.confirm();
            
            // 2. 保存状态变更
            orderRepository.save(order);
            
            // 3. 发布订单确认事件（触发库存预留）
            publishOrderConfirmedEvent(order);
            
            System.out.println("订单确认成功: " + order.getOrderNumber());
            
        } catch (BusinessException e) {
            System.err.println("订单确认失败: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * 支付确认场景
     */
    public void confirmPayment(String orderId, String paymentId, BigDecimal paidAmount) {
        Order order = findOrderById(orderId);
        
        try {
            // 1. 确认支付
            order.confirmPayment(paymentId, Money.cny(paidAmount));
            
            // 2. 保存状态变更
            orderRepository.save(order);
            
            // 3. 发布支付完成事件（触发库存扣减和发货）
            publishPaymentCompletedEvent(order);
            
            System.out.println("支付确认成功: " + order.getOrderNumber());
            
        } catch (BusinessException e) {
            System.err.println("支付确认失败: " + e.getMessage());
            throw e;
        }
    }
    
    private Order findOrderById(String orderId) {
        return orderRepository.findById(new OrderId(orderId))
            .orElseThrow(() -> new BusinessException("订单不存在"));
    }
    
    private void publishOrderConfirmedEvent(Order order) {
        // 实现事件发布逻辑
    }
    
    private void publishPaymentCompletedEvent(Order order) {
        // 实现事件发布逻辑
    }
}
```

### 3.2 订单状态管理场景

```java
/**
 * 订单状态跟踪服务
 */
@Service
public class OrderTrackingService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    /**
     * 获取订单详细状态
     */
    public OrderStatusDetail getOrderStatus(String orderId) {
        Order order = orderRepository.findById(new OrderId(orderId))
            .orElseThrow(() -> new BusinessException("订单不存在"));
        
        return OrderStatusDetail.builder()
            .orderId(orderId)
            .orderNumber(order.getOrderNumber())
            .status(order.getStatus())
            .statusDescription(getStatusDescription(order.getStatus()))
            .createdAt(order.getCreatedAt())
            .confirmedAt(order.getConfirmedAt())
            .paidAt(order.getPaidAt())
            .shippedAt(order.getShippedAt())
            .deliveredAt(order.getDeliveredAt())
            .totalAmount(order.getTotalAmount())
            .timeline(buildOrderTimeline(order))
            .build();
    }
    
    private String getStatusDescription(OrderStatus status) {
        switch (status) {
            case PENDING: return "订单已创建，等待确认";
            case CONFIRMED: return "订单已确认，等待支付";
            case PAID: return "支付完成，准备发货";
            case SHIPPED: return "订单已发货，运输中";
            case DELIVERED: return "订单已送达";
            case CANCELLED: return "订单已取消";
            default: return "未知状态";
        }
    }
    
    private List<OrderTimelineEvent> buildOrderTimeline(Order order) {
        List<OrderTimelineEvent> timeline = new ArrayList<>();
        
        timeline.add(new OrderTimelineEvent("订单创建", order.getCreatedAt(), "订单已成功创建"));
        
        if (order.getConfirmedAt() != null) {
            timeline.add(new OrderTimelineEvent("订单确认", order.getConfirmedAt(), "订单已确认，库存已预留"));
        }
        
        if (order.getPaidAt() != null) {
            timeline.add(new OrderTimelineEvent("支付完成", order.getPaidAt(), "支付已完成"));
        }
        
        if (order.getShippedAt() != null) {
            timeline.add(new OrderTimelineEvent("订单发货", order.getShippedAt(), "订单已发货"));
        }
        
        if (order.getDeliveredAt() != null) {
            timeline.add(new OrderTimelineEvent("订单送达", order.getDeliveredAt(), "订单已送达"));
        }
        
        return timeline;
    }
}
```

## 4. 库存管理上下文实战

### 4.1 库存操作场景

```java
/**
 * 场景：库存管理和并发控制
 */
@Service
public class InventoryManagementService {
    
    @Autowired
    private InventoryRepository inventoryRepository;
    
    /**
     * 初始化库存
     */
    public void initializeInventory() {
        // 1. 创建iPhone 15 Pro 256GB的库存记录
        Inventory inventory1 = Inventory.create(
            "iPhone15Pro-256GB-Black",
            "iPhone 15 Pro 256GB 深空黑色", 
            "WH_001",
            "北京仓库",
            1000, // 初始库存
            50    // 安全库存
        );
        
        // 2. 创建iPhone 15 Pro 512GB的库存记录
        Inventory inventory2 = Inventory.create(
            "iPhone15Pro-512GB-Titanium",
            "iPhone 15 Pro 512GB 原色钛金属",
            "WH_001", 
            "北京仓库",
            500,  // 初始库存
            30    // 安全库存
        );
        
        inventoryRepository.save(inventory1);
        inventoryRepository.save(inventory2);
        
        System.out.println("库存初始化完成");
    }
    
    /**
     * 库存预留场景（高并发）
     */
    public InventoryReservationResult reserveInventory(String orderId, String skuCode, int quantity) {
        Inventory inventory = findInventoryBySkuCode(skuCode);
        
        try {
            // 执行库存预留（内部有并发控制）
            InventoryReservationResult result = inventory.reserve(orderId, quantity);
            
            if (result.isSuccess()) {
                // 保存库存变更
                inventoryRepository.save(inventory);
                
                // 检查是否需要库存告警
                checkStockAlert(inventory);
                
                System.out.println(String.format("库存预留成功: SKU=%s, 数量=%d, 订单=%s", 
                    skuCode, quantity, orderId));
            } else {
                System.err.println("库存预留失败: " + result.getErrorMessage());
            }
            
            return result;
            
        } catch (Exception e) {
            System.err.println("库存预留异常: " + e.getMessage());
            return InventoryReservationResult.failure("系统异常：" + e.getMessage());
        }
    }
    
    /**
     * 库存释放场景
     */
    public void releaseInventory(String orderId) {
        // 1. 查找所有相关的库存记录
        List<Inventory> inventories = inventoryRepository.findByReservationOrderId(orderId);
        
        for (Inventory inventory : inventories) {
            try {
                // 2. 释放预留库存
                InventoryReleaseResult result = inventory.release(orderId);
                
                if (result.isSuccess()) {
                    inventoryRepository.save(inventory);
                    System.out.println("库存释放成功: SKU=" + inventory.getSkuCode());
                } else {
                    System.err.println("库存释放失败: " + result.getErrorMessage());
                }
                
            } catch (Exception e) {
                System.err.println("库存释放异常: " + e.getMessage());
            }
        }
    }
    
    /**
     * 库存扣减场景
     */
    public void deductInventory(String orderId) {
        List<Inventory> inventories = inventoryRepository.findByReservationOrderId(orderId);
        
        for (Inventory inventory : inventories) {
            Optional<InventoryReservation> reservation = inventory.getReservation(orderId);
            
            if (reservation.isPresent()) {
                try {
                    // 执行库存扣减
                    InventoryDeductionResult result = inventory.deduct(orderId, reservation.get().getQuantity());
                    
                    if (result.isSuccess()) {
                        inventoryRepository.save(inventory);
                        System.out.println("库存扣减成功: SKU=" + inventory.getSkuCode());
                    } else {
                        System.err.println("库存扣减失败: " + result.getErrorMessage());
                    }
                    
                } catch (Exception e) {
                    System.err.println("库存扣减异常: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * 库存补充场景
     */
    public void replenishInventory(String skuCode, int quantity, String reason) {
        Inventory inventory = findInventoryBySkuCode(skuCode);
        
        try {
            inventory.replenish(quantity, reason, "system_auto");
            inventoryRepository.save(inventory);
            
            System.out.println(String.format("库存补充成功: SKU=%s, 数量=%d, 原因=%s", 
                skuCode, quantity, reason));
                
        } catch (Exception e) {
            System.err.println("库存补充失败: " + e.getMessage());
        }
    }
    
    private Inventory findInventoryBySkuCode(String skuCode) {
        return inventoryRepository.findBySkuCode(skuCode)
            .orElseThrow(() -> new BusinessException("库存记录不存在: " + skuCode));
    }
    
    private void checkStockAlert(Inventory inventory) {
        if (inventory.isBelowSafetyLevel()) {
            // 发送库存告警
            System.out.println("⚠️ 库存告警: " + inventory.getSkuCode() + 
                " 当前库存(" + inventory.getAvailableStock() + 
                ")低于安全库存(" + inventory.getSafetyStock() + ")");
        }
    }
}
```

## 5. 集成层实战

### 5.1 完整订单处理Saga场景

```java
/**
 * 场景：完整的订单处理流程演示
 */
@Service
public class OrderProcessingDemo {
    
    @Autowired
    private ProductManagementService productService;
    @Autowired
    private OrderProcessingService orderService;
    @Autowired
    private InventoryManagementService inventoryService;
    @Autowired
    private OrderProcessingSagaFactory sagaFactory;
    
    /**
     * 演示完整的订单处理流程
     */
    public void demonstrateCompleteOrderFlow() {
        System.out.println("=== 开始演示完整订单处理流程 ===");
        
        // 第1步：准备测试数据
        setupTestData();
        
        // 第2步：客户浏览和搜索产品
        demonstrateProductBrowsing();
        
        // 第3步：客户下单
        String orderId = demonstrateOrderCreation();
        
        // 第4步：使用Saga处理订单
        demonstrateSagaOrderProcessing(orderId);
        
        System.out.println("=== 订单处理流程演示完成 ===");
    }
    
    private void setupTestData() {
        System.out.println("\n--- 第1步：准备测试数据 ---");
        
        // 创建产品
        String productId = productService.createProduct();
        productService.publishProduct(productId);
        
        // 初始化库存
        inventoryService.initializeInventory();
        
        System.out.println("✅ 测试数据准备完成");
    }
    
    private void demonstrateProductBrowsing() {
        System.out.println("\n--- 第2步：客户浏览产品 ---");
        
        // 客户搜索产品
        List<Product> searchResults = productService.searchProducts("iPhone");
        System.out.println("🔍 搜索结果数量: " + searchResults.size());
        
        // 展示搜索结果
        searchResults.forEach(product -> {
            System.out.println("📱 " + product.getName().getValue() + 
                " - 浏览量: " + product.getViewCount());
        });
    }
    
    private String demonstrateOrderCreation() {
        System.out.println("\n--- 第3步：客户下单 ---");
        
        // 构建下单请求
        CreateOrderRequest request = CreateOrderRequest.builder()
            .customerId("CUST_001")
            .customerName("张三")
            .customerEmail("zhangsan@example.com")
            .customerPhone("13800138000")
            .recipientName("张三")
            .recipientPhone("13800138000")
            .province("北京市")
            .city("朝阳区")
            .detailAddress("三里屯街道1号")
            .postalCode("100020")
            .orderLines(Arrays.asList(
                OrderLineRequest.builder()
                    .productId("PROD_001")
                    .skuCode("iPhone15Pro-256GB-Black")
                    .productName("iPhone 15 Pro 256GB 深空黑色")
                    .unitPrice(new BigDecimal("8999"))
                    .quantity(1)
                    .build()
            ))
            .build();
        
        // 创建订单
        String orderId = orderService.createOrder(request);
        System.out.println("🛒 订单创建成功，ID: " + orderId);
        
        return orderId;
    }
    
    private void demonstrateSagaOrderProcessing(String orderId) {
        System.out.println("\n--- 第4步：Saga订单处理流程 ---");
        
        try {
            // 创建Saga实例
            OrderProcessingSaga saga = sagaFactory.createSaga(orderId);
            
            // 执行Saga流程
            System.out.println("🚀 开始执行订单处理Saga...");
            SagaExecutionResult result = saga.execute();
            
            if (result.isSuccess()) {
                System.out.println("✅ Saga执行成功，订单处理完成");
                printSagaExecutionHistory(saga);
            } else {
                System.err.println("❌ Saga执行失败: " + result.getErrorMessage());
                printSagaCompensationHistory(saga);
            }
            
        } catch (Exception e) {
            System.err.println("💥 Saga执行异常: " + e.getMessage());
        }
    }
    
    private void printSagaExecutionHistory(OrderProcessingSaga saga) {
        System.out.println("\n📊 Saga执行历史:");
        List<SagaStepInfo> history = saga.getExecutionHistory();
        
        for (int i = 0; i < history.size(); i++) {
            SagaStepInfo step = history.get(i);
            System.out.println(String.format("%d. %s - %s (%s)", 
                i + 1, 
                step.getStepName(), 
                step.isSuccess() ? "成功" : "失败",
                step.getExecutedAt().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            ));
        }
    }
    
    private void printSagaCompensationHistory(OrderProcessingSaga saga) {
        System.out.println("\n🔄 Saga补偿历史:");
        // 实现补偿历史的展示逻辑
    }
}
```

### 5.2 异常场景处理演示

```java
/**
 * 演示各种异常场景的处理
 */
@Service
public class ExceptionScenarioDemo {
    
    /**
     * 演示库存不足场景
     */
    public void demonstrateInsufficientInventory() {
        System.out.println("\n=== 演示库存不足场景 ===");
        
        // 假设库存只有5个，但订单要求10个
        InventoryReservationResult result = inventoryService.reserveInventory(
            "ORDER_002", "iPhone15Pro-256GB-Black", 10000); // 超大数量
        
        if (!result.isSuccess()) {
            System.out.println("❌ 库存预留失败（符合预期）: " + result.getErrorMessage());
        }
    }
    
    /**
     * 演示支付失败后的补偿
     */
    public void demonstratePaymentFailureCompensation() {
        System.out.println("\n=== 演示支付失败补偿场景 ===");
        
        // 模拟支付失败的Saga
        // 这里应该展示如何释放已预留的库存
    }
    
    /**
     * 演示并发库存操作
     */
    public void demonstrateConcurrentInventoryOperations() {
        System.out.println("\n=== 演示并发库存操作 ===");
        
        // 启动多个线程同时预留库存
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(10);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        
        for (int i = 0; i < 10; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    InventoryReservationResult result = inventoryService.reserveInventory(
                        "ORDER_" + threadId, "iPhone15Pro-256GB-Black", 1);
                    
                    if (result.isSuccess()) {
                        successCount.incrementAndGet();
                        System.out.println("✅ 线程" + threadId + "预留成功");
                    } else {
                        failureCount.incrementAndGet();
                        System.out.println("❌ 线程" + threadId + "预留失败");
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        try {
            latch.await(10, TimeUnit.SECONDS);
            System.out.println(String.format("并发测试结果: 成功%d次, 失败%d次", 
                successCount.get(), failureCount.get()));
        } catch (InterruptedException e) {
            System.err.println("并发测试被中断");
        }
        
        executor.shutdown();
    }
}
```

## 6. 系统集成测试

### 6.1 端到端测试场景

```java
/**
 * 端到端集成测试
 */
@SpringBootTest
@TestMethodOrder(OrderAnnotation.class)
class EndToEndIntegrationTest {
    
    @Autowired
    private OrderProcessingDemo demo;
    
    @Autowired
    private ExceptionScenarioDemo exceptionDemo;
    
    @Test
    @Order(1)
    @DisplayName("完整订单处理流程测试")
    void testCompleteOrderProcessingFlow() {
        // 执行完整的订单处理流程
        assertDoesNotThrow(() -> demo.demonstrateCompleteOrderFlow());
    }
    
    @Test
    @Order(2)
    @DisplayName("库存不足异常处理测试")
    void testInsufficientInventoryHandling() {
        assertDoesNotThrow(() -> exceptionDemo.demonstrateInsufficientInventory());
    }
    
    @Test
    @Order(3)
    @DisplayName("并发库存操作测试")
    void testConcurrentInventoryOperations() {
        assertDoesNotThrow(() -> exceptionDemo.demonstrateConcurrentInventoryOperations());
    }
}
```

## 7. 运行和测试指南

### 7.1 环境准备

1. **开发环境设置**：
   ```bash
   # 确保Java 17环境
   java -version
   
   # 启动MySQL数据库
   docker run --name mysql-ddd \
     -e MYSQL_ROOT_PASSWORD=password \
     -e MYSQL_DATABASE=ddd_stage3 \
     -p 3306:3306 -d mysql:8.0
   
   # 启动Redis（可选，用于缓存）
   docker run --name redis-ddd -p 6379:6379 -d redis:alpine
   ```

2. **项目构建**：
   ```bash
   # 进入项目根目录
   cd stage-03-bounded-context/assessment-version
   
   # 编译项目
   mvn clean compile
   
   # 运行测试
   mvn test
   ```

### 7.2 功能验证

1. **单元测试验证**：
   ```bash
   # 运行Money值对象测试
   mvn test -Dtest=MoneyTest
   
   # 运行Product聚合测试
   mvn test -Dtest=ProductTest
   
   # 运行Order聚合测试
   mvn test -Dtest=OrderTest
   
   # 运行Saga集成测试
   mvn test -Dtest=OrderProcessingSagaTest
   ```

2. **集成测试验证**：
   ```bash
   # 运行完整的端到端测试
   mvn test -Dtest=EndToEndIntegrationTest
   ```

### 7.3 性能测试

```java
/**
 * 性能测试场景
 */
@Test
void performanceTest() {
    int numberOfOrders = 1000;
    long startTime = System.currentTimeMillis();
    
    // 并发创建1000个订单
    ExecutorService executor = Executors.newFixedThreadPool(50);
    CountDownLatch latch = new CountDownLatch(numberOfOrders);
    
    for (int i = 0; i < numberOfOrders; i++) {
        executor.submit(() -> {
            try {
                // 创建订单逻辑
                createTestOrder();
            } finally {
                latch.countDown();
            }
        });
    }
    
    latch.await();
    long endTime = System.currentTimeMillis();
    
    System.out.println(String.format("创建%d个订单耗时: %d ms", 
        numberOfOrders, endTime - startTime));
}
```

## 8. 学习要点总结

### 8.1 DDD核心概念实践
- **限界上下文**：每个上下文专注特定业务领域
- **聚合根**：封装业务规则，保证数据一致性
- **值对象**：不可变对象，基于值相等
- **防腐层**：隔离外部系统复杂性
- **Saga模式**：管理分布式事务

### 8.2 架构设计要点
- **上下文独立性**：每个上下文独立部署和演进
- **事件驱动**：通过事件实现上下文间解耦
- **最终一致性**：跨上下文的数据一致性保证
- **补偿机制**：分布式事务的回滚策略

### 8.3 代码实现要点
- **工厂方法**：控制对象创建过程
- **状态机**：管理业务对象的状态转换
- **并发安全**：高并发场景的数据一致性
- **异常处理**：业务异常和系统异常的区分

这个实战案例展示了DDD限界上下文在真实业务场景中的应用，帮助学习者理解理论知识如何转化为可运行的系统。