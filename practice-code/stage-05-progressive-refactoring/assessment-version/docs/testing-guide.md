# 测试框架使用指南

## 1. 测试框架概述

### 1.1 测试架构

本项目采用分层的测试策略：

```
测试金字塔
    /\
   /  \    E2E测试 (少量)
  /____\   
 /      \   集成测试 (适量)  
/________\  
          \  单元测试 (大量)
```

**测试分层说明：**
- **单元测试**：测试单个类或方法的逻辑，快速反馈
- **集成测试**：测试多个组件协作，验证接口和配置
- **端到端测试**：测试完整业务流程，模拟真实场景

### 1.2 技术栈

**测试框架：**
- JUnit 5：现代化的Java测试框架
- AssertJ：流畅的断言库
- Mockito：Mock框架
- Spring Boot Test：Spring集成测试支持
- H2 Database：内存数据库，测试隔离

**测试工具：**
- @SpringBootTest：Spring Boot集成测试
- @MockBean：Spring环境中的Mock对象
- @Transactional：事务回滚，测试隔离
- @TestProfile：测试环境配置

## 2. 单元测试指南

### 2.1 领域对象测试

**测试目标：**
- 验证业务逻辑的正确性
- 测试边界条件和异常情况
- 确保对象不变性和封装性

**示例：Order聚合根测试**

```java
@DisplayName("Order聚合根测试")
class OrderTest {
    
    @Nested
    @DisplayName("订单创建测试")
    class OrderCreationTests {
        
        @Test
        @DisplayName("正常创建订单 - 应该成功并发布事件")
        void should_create_order_successfully_when_valid_command() {
            // Given
            CreateOrderCommand command = createValidCommand();
            OrderPolicy policy = mock(OrderPolicy.class);
            PricingService pricing = mock(PricingService.class);
            
            when(policy.validateOrderCreation(any())).thenReturn(true);
            when(pricing.calculatePrice(any())).thenReturn(createPriceInfo());
            
            // When
            Order order = Order.create(command, policy, pricing);
            
            // Then
            assertThat(order).isNotNull();
            assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
            assertThat(order.getDomainEvents()).hasSize(1);
            assertThat(order.getDomainEvents().get(0))
                .isInstanceOf(OrderCreatedEvent.class);
        }
    }
}
```

**最佳实践：**

1. **使用嵌套测试类组织**
   ```java
   @Nested
   @DisplayName("功能分组测试")
   class FeatureTests {
       // 相关测试方法
   }
   ```

2. **使用描述性的测试名称**
   ```java
   @Test
   @DisplayName("业务场景描述 - 期望结果")
   void should_do_something_when_condition() { }
   ```

3. **遵循Given-When-Then结构**
   ```java
   @Test
   void test_method() {
       // Given: 准备测试数据
       
       // When: 执行被测试方法
       
       // Then: 验证结果
   }
   ```

### 2.2 值对象测试

**测试重点：**
- 不变性验证
- 等价性测试
- 验证逻辑测试
- 业务操作测试

**示例：OrderAmount值对象测试**

```java
@DisplayName("OrderAmount值对象测试")
class OrderAmountTest {
    
    @ParameterizedTest
    @ValueSource(doubles = {-1.0, -100.5, -0.01})
    @DisplayName("创建失败 - 负数值应抛出异常")
    void should_throw_exception_with_negative_values(double negativeValue) {
        // When & Then
        assertThatThrownBy(() -> OrderAmount.of(negativeValue))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("金额不能为负数");
    }
}
```

**参数化测试使用：**
```java
@ParameterizedTest
@CsvSource({
    "100.00, 0.1, 90.00",
    "200.00, 0.2, 160.00"
})
void should_apply_discount_correctly(double amount, double rate, double expected) {
    // 测试实现
}
```

## 3. 集成测试指南

### 3.1 应用服务集成测试

**测试目标：**
- 验证用例编排逻辑
- 测试事务边界
- 验证依赖注入
- 测试数据持久化

**示例：OrderApplicationService集成测试**

```java
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("OrderApplicationService集成测试")
class OrderApplicationServiceIntegrationTest {
    
    @Autowired
    private OrderApplicationService orderApplicationService;
    
    @MockBean
    private OrderPolicy orderPolicy;
    
    @Test
    @DisplayName("创建订单成功 - 完整的端到端流程")
    void should_create_order_successfully_end_to_end() {
        // Given
        CreateOrderCommand command = createValidCommand();
        when(orderPolicy.validateOrderCreation(any())).thenReturn(true);
        
        // When
        OrderDto result = orderApplicationService.createOrder(command);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo("PENDING");
        
        // 验证数据库持久化
        Optional<Order> savedOrder = orderRepository.findById(
            OrderId.from(result.getId()));
        assertThat(savedOrder).isPresent();
    }
}
```

### 3.2 Repository集成测试

**测试重点：**
- 数据映射正确性
- 查询逻辑验证
- 事务处理
- 级联操作

```java
@DataJpaTest
@DisplayName("OrderRepository集成测试")
class OrderRepositoryTest {
    
    @Test
    @DisplayName("保存和查询订单 - 数据应正确持久化")
    void should_save_and_find_order_correctly() {
        // Given
        Order order = createTestOrder();
        
        // When
        Order savedOrder = orderRepository.save(order);
        Optional<Order> foundOrder = orderRepository.findById(savedOrder.getId());
        
        // Then
        assertThat(foundOrder).isPresent();
        assertThat(foundOrder.get()).isEqualTo(savedOrder);
    }
}
```

## 4. 测试数据管理

### 4.1 测试数据创建策略

**1. Builder模式创建复杂对象**

```java
public class OrderTestDataBuilder {
    private OrderId orderId = OrderId.generate();
    private UserId userId = UserId.from("TEST_USER");
    private List<OrderItem> items = new ArrayList<>();
    
    public OrderTestDataBuilder withUserId(UserId userId) {
        this.userId = userId;
        return this;
    }
    
    public OrderTestDataBuilder addItem(String productId, int quantity) {
        items.add(OrderItem.of(productId, "商品", BigDecimal.TEN, quantity));
        return this;
    }
    
    public Order build() {
        // 创建订单对象
        return Order.reconstitute(orderId, userId, OrderItems.of(items), /* ... */);
    }
}
```

**2. 工厂方法创建标准测试数据**

```java
public class TestDataFactory {
    
    public static CreateOrderCommand standardOrderCommand() {
        return CreateOrderCommand.builder()
            .userId("USER001")
            .items(standardOrderItems())
            .shippingAddress("北京市朝阳区测试地址")
            .build();
    }
    
    public static List<OrderItem> standardOrderItems() {
        return Arrays.asList(
            OrderItem.of("PROD001", "商品1", new BigDecimal("100.00"), 2),
            OrderItem.of("PROD002", "商品2", new BigDecimal("50.00"), 1)
        );
    }
}
```

### 4.2 测试基类使用

**继承BaseIntegrationTest：**

```java
class MyServiceIntegrationTest extends BaseIntegrationTest {
    
    @Test
    void should_process_order_correctly() {
        // 使用基类提供的工具方法
        CreateOrderCommand command = createStandardOrderCommand();
        Order order = createTestOrder(OrderStatus.PENDING);
        
        // 使用基类的断言方法
        assertOrderStatus(order, OrderStatus.PENDING);
        assertDomainEventExists(order, OrderCreatedEvent.class);
    }
}
```

## 5. Mock和Stub使用

### 5.1 外部依赖Mock

**单元测试中的Mock：**

```java
class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private PricingService pricingService;
    
    @InjectMocks
    private OrderApplicationService orderService;
    
    @Test
    void should_create_order_with_correct_price() {
        // Given
        when(pricingService.calculatePrice(any()))
            .thenReturn(PriceInfo.of(new BigDecimal("100.00")));
        when(orderRepository.save(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // When & Then
        // 测试逻辑
    }
}
```

**集成测试中的MockBean：**

```java
@SpringBootTest
class OrderIntegrationTest {
    
    @MockBean
    private ExternalPaymentService paymentService;
    
    @Test
    void should_integrate_with_payment_service() {
        // Given
        when(paymentService.processPayment(any()))
            .thenReturn(PaymentResult.success());
        
        // When & Then
        // 测试逻辑
    }
}
```

### 5.2 Mock验证

**验证方法调用：**

```java
@Test
void should_call_external_service_correctly() {
    // When
    orderService.processOrder(command);
    
    // Then
    verify(pricingService).calculatePrice(argThat(request -> 
        request.getUserId().equals("USER001")));
    verify(orderRepository, times(1)).save(any(Order.class));
}
```

## 6. 异常测试

### 6.1 异常场景覆盖

**业务异常测试：**

```java
@Test
@DisplayName("创建订单失败 - 库存不足时应抛出业务异常")
void should_throw_business_exception_when_insufficient_inventory() {
    // Given
    when(inventoryService.checkInventory(any()))
        .thenThrow(new InsufficientInventoryException("库存不足"));
    
    // When & Then
    assertThatThrownBy(() -> orderService.createOrder(command))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("库存不足")
        .hasCauseInstanceOf(InsufficientInventoryException.class);
}
```

**系统异常测试：**

```java
@Test
@DisplayName("系统异常处理 - 数据库异常时应正确处理")
void should_handle_system_exception_correctly() {
    // Given
    when(orderRepository.save(any()))
        .thenThrow(new DataAccessException("数据库连接失败") {});
    
    // When & Then
    assertThatThrownBy(() -> orderService.createOrder(command))
        .isInstanceOf(SystemException.class)
        .hasMessageContaining("系统异常");
}
```

## 7. 事务测试

### 7.1 事务边界验证

**事务提交测试：**

```java
@Test
@Transactional(propagation = Propagation.NOT_SUPPORTED)
void should_commit_transaction_when_operation_successful() {
    // Given
    CreateOrderCommand command = createValidCommand();
    
    // When
    OrderDto result = orderApplicationService.createOrder(command);
    
    // Then - 在新事务中验证数据已提交
    transactionTemplate.execute(status -> {
        Optional<Order> order = orderRepository.findById(
            OrderId.from(result.getId()));
        assertThat(order).isPresent();
        return null;
    });
}
```

**事务回滚测试：**

```java
@Test
void should_rollback_transaction_when_exception_occurs() {
    // Given
    when(externalService.process(any()))
        .thenThrow(new RuntimeException("外部服务异常"));
    
    // When
    assertThatThrownBy(() -> orderService.createOrder(command));
    
    // Then - 验证数据未保存
    assertThat(orderRepository.findAll()).isEmpty();
}
```

## 8. 性能测试

### 8.1 简单性能测试

```java
@Test
@DisplayName("性能测试 - 订单创建应在合理时间内完成")
void should_create_order_within_reasonable_time() {
    // Given
    CreateOrderCommand command = createValidCommand();
    
    // When
    long startTime = System.currentTimeMillis();
    OrderDto result = orderService.createOrder(command);
    long endTime = System.currentTimeMillis();
    
    // Then
    assertThat(result).isNotNull();
    assertThat(endTime - startTime).isLessThan(500); // 500ms以内
}
```

## 9. 测试配置

### 9.1 测试Profile配置

**application-test.yml：**

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: create-drop
      
logging:
  level:
    com.wiseconsult.refactored: DEBUG
    org.hibernate.SQL: DEBUG
```

### 9.2 测试切片注解

**Repository测试：**
```java
@DataJpaTest
class OrderRepositoryTest { }
```

**Web层测试：**
```java
@WebMvcTest(OrderController.class)
class OrderControllerTest { }
```

**服务层测试：**
```java
@TestConfiguration
@Import({OrderApplicationService.class})
class ServiceTestConfig { }
```

## 10. 测试最佳实践

### 10.1 命名规范

**测试类命名：**
- 单元测试：`ClassNameTest`
- 集成测试：`ClassNameIntegrationTest`
- 端到端测试：`FeatureE2ETest`

**测试方法命名：**
- 使用should_when_given模式
- 或者使用@DisplayName提供清晰描述

### 10.2 测试组织

**1. 按功能分组**
```java
@Nested
@DisplayName("订单创建功能")
class OrderCreationTests { }

@Nested  
@DisplayName("支付处理功能")
class PaymentProcessingTests { }
```

**2. 按场景分类**
```java
@Nested
@DisplayName("正常流程测试")
class HappyPathTests { }

@Nested
@DisplayName("异常处理测试")  
class ExceptionHandlingTests { }
```

### 10.3 断言技巧

**使用AssertJ流畅断言：**

```java
// 对象断言
assertThat(order)
    .isNotNull()
    .extracting(Order::getStatus, Order::getTotalAmount)
    .containsExactly(OrderStatus.PENDING, OrderAmount.of(100.00));

// 集合断言
assertThat(order.getItems())
    .hasSize(2)
    .extracting(OrderItem::getProductId)
    .containsExactlyInAnyOrder("PROD001", "PROD002");

// 异常断言
assertThatThrownBy(() -> order.confirmPayment(null))
    .isInstanceOf(IllegalArgumentException.class)
    .hasMessageContaining("支付信息不能为空");
```

### 10.4 测试数据隔离

**1. 使用@Transactional自动回滚**
```java
@Test
@Transactional
void test_method() {
    // 测试数据会自动回滚
}
```

**2. 使用@DirtiesContext重新加载上下文**
```java
@Test
@DirtiesContext
void test_that_changes_application_context() {
    // 测试后重新加载应用上下文
}
```

## 11. 测试运行和报告

### 11.1 Maven测试运行

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=OrderTest

# 运行集成测试
mvn test -Dtest="*IntegrationTest"

# 生成测试报告
mvn surefire-report:report
```

### 11.2 测试覆盖率

**配置JaCoCo插件：**

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

## 12. 常见问题解答

### 12.1 测试执行问题

**Q: 测试运行缓慢怎么办？**
A: 
- 检查是否使用了不必要的@SpringBootTest
- 优先使用测试切片注解(@WebMvcTest, @DataJpaTest)
- 使用@MockBean而不是真实的外部依赖

**Q: 测试数据污染怎么解决？**
A:
- 使用@Transactional确保数据回滚
- 每个测试方法重置Mock状态
- 使用独立的测试数据库

**Q: 如何测试异步操作？**
A:
- 使用@Async测试支持
- 使用CompletableFuture.get()等待结果
- 使用Awaitility库进行异步断言

### 12.2 断言技巧

**Q: 如何测试时间相关的逻辑？**
A:
```java
// 使用Clock进行时间控制
@MockBean
private Clock clock;

@Test
void should_expire_after_certain_time() {
    // 模拟固定时间点
    when(clock.instant()).thenReturn(fixedInstant);
    // 测试逻辑
}
```

**Q: 如何测试随机数相关逻辑？**
A:
```java
// 注入Random或使用种子
Random random = new Random(12345); // 固定种子
```

这个测试指南为考核版本提供了完整的测试框架使用说明，学员可以参考这些示例完成自己的测试实现。