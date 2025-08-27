# 阶段3：限界上下文划分 - 评分体系文档

## 1. 评分总体框架

### 1.1 评分维度与权重

| 评分维度 | 权重 | 分值 | 评分重点 |
|----------|------|------|----------|
| **DDD战略设计** | 30% | 30分 | 限界上下文划分、统一语言、上下文映射 |
| **聚合设计** | 25% | 25分 | 聚合边界、业务规则封装、状态管理 |
| **集成设计** | 20% | 20分 | 防腐层、Saga模式、补偿机制 |
| **代码质量** | 15% | 15分 | 设计模式、异常处理、代码规范 |
| **业务理解** | 10% | 10分 | 业务规则实现、领域知识体现 |
| **总计** | 100% | 100分 | - |

### 1.2 评分等级标准

| 等级 | 分数区间 | 标准描述 |
|------|----------|----------|
| **优秀(A)** | 90-100分 | 完全掌握DDD核心概念，代码设计优雅，业务理解深刻 |
| **良好(B)** | 80-89分 | 基本掌握DDD概念，代码实现正确，业务规则完整 |
| **中等(C)** | 70-79分 | 理解基本概念，实现功能可用，存在设计缺陷 |
| **及格(D)** | 60-69分 | 完成基本功能，概念理解不够深入，设计简单 |
| **不及格(F)** | 0-59分 | 未能完成基本功能，概念理解错误，设计有严重问题 |

## 2. DDD战略设计评分(30分)

### 2.1 限界上下文划分 (12分)

**评分标准**：

**优秀 (11-12分)**：
- ✅ 上下文边界清晰，职责明确
- ✅ 每个上下文专注于特定业务领域
- ✅ 避免了概念混杂和职责重叠
- ✅ 体现了业务领域的自然边界

**良好 (9-10分)**：
- ✅ 上下文划分基本合理
- ✅ 大部分职责划分正确
- ⚠️ 存在少量边界模糊问题

**中等 (7-8分)**：
- ✅ 完成了基本的上下文分离
- ⚠️ 职责划分有明显问题
- ⚠️ 存在跨上下文的紧耦合

**及格 (5-6分)**：
- ✅ 创建了多个上下文
- ❌ 划分逻辑不清晰
- ❌ 存在严重的职责混乱

**不及格 (0-4分)**：
- ❌ 未能正确理解限界上下文概念
- ❌ 划分不合理或未进行划分

**评分检查点**：
```java
// 检查点1：产品目录上下文是否专注于产品信息管理？
public class Product {
    // ✅ 正确：包含产品基本信息、SKU、分类
    private ProductName name;
    private List<ProductSKU> skus;
    private Category category;
    
    // ❌ 错误：不应该包含订单、库存相关概念
    // private List<Order> orders;  // 这属于订单管理上下文
    // private int stockQuantity;   // 这属于库存管理上下文
}
```

### 2.2 统一语言使用 (10分)

**评分标准**：

**优秀 (9-10分)**：
- ✅ 每个上下文都有清晰的统一语言
- ✅ 概念命名体现业务语义
- ✅ 避免了技术术语污染业务概念
- ✅ 不同上下文的同名概念含义清晰

**评分检查点**：
```java
// ✅ 正确：使用业务语言
public class Product {
    public void publish(String publishedBy) {  // 使用业务术语"发布"
        // 业务逻辑
    }
    
    public boolean matchesSearchKeyword(String keyword) {  // 体现搜索业务
        // 搜索匹配逻辑
    }
}

// ❌ 错误：技术术语
public class Product {
    public void updateStatus(int status) {  // 技术化的状态更新
        // 缺乏业务语义
    }
}
```

### 2.3 上下文映射关系 (8分)

**评分标准**：

**优秀 (7-8分)**：
- ✅ 正确识别和实现了各种上下文映射关系
- ✅ 防腐层有效隔离了外部复杂性
- ✅ 上下文间接口设计合理

**评分检查点**：
```java
// ✅ 正确：防腐层隔离外部系统
public class OrderManagementAntiCorruptionLayer {
    public Optional<OrderProduct> translateProductInfo(String productId, String skuCode) {
        // 将外部产品信息转换为订单上下文所需格式
        ExternalProductInfo external = productService.getProduct(productId);
        return Optional.of(convertToOrderProduct(external));
    }
}
```

## 3. 聚合设计评分(25分)

### 3.1 聚合边界设计 (10分)

**评分标准**：

**优秀 (9-10分)**：
- ✅ 聚合边界体现了事务一致性需求
- ✅ 聚合内部高内聚，聚合间低耦合
- ✅ 避免了过大或过小的聚合设计

**评分检查点**：
```java
// ✅ 正确：Product聚合包含强相关的SKU
public class Product extends Entity<ProductId> {
    private List<ProductSKU> skus;  // SKU与Product强相关
    
    public void addSKU(String skuCode, String skuName, Money price) {
        // 在聚合内管理SKU，保证一致性
        ProductSKU sku = ProductSKU.create(skuCode, skuName, price);
        this.skus.add(sku);
    }
}

// ❌ 错误：跨聚合引用
public class Product extends Entity<ProductId> {
    private List<Order> orders;  // 不应该直接包含其他聚合
}
```

### 3.2 业务规则封装 (8分)

**评分标准**：

**优秀 (7-8分)**：
- ✅ 业务规则封装在聚合内部
- ✅ 提供了有意义的业务方法
- ✅ 验证逻辑完整且合理

**评分检查点**：
```java
// ✅ 正确：业务规则封装
public void publish(String publishedBy) {
    // 业务规则：只有草稿状态可以发布
    if (status != ProductStatus.DRAFT) {
        throw new BusinessException("只有草稿状态的产品可以发布");
    }
    
    // 业务规则：发布前必须验证完整性
    validatePublishRequirements();
    
    this.status = ProductStatus.PUBLISHED;
    this.publishedBy = publishedBy;
    this.publishedAt = LocalDateTime.now();
}
```

### 3.3 状态管理 (7分)

**评分标准**：

**优秀 (6-7分)**：
- ✅ 状态转换遵循业务规则
- ✅ 提供了清晰的状态机设计
- ✅ 状态变更有完整的审计信息

**评分检查点**：
```java
// ✅ 正确：状态机管理
public void confirm() {
    if (status != OrderStatus.PENDING) {
        throw new BusinessException("只有待确认状态的订单可以确认");
    }
    
    validateConfirmRequirements();
    
    this.status = OrderStatus.CONFIRMED;
    this.confirmedAt = LocalDateTime.now();
}
```

## 4. 集成设计评分(20分)

### 4.1 防腐层设计 (8分)

**评分标准**：

**优秀 (7-8分)**：
- ✅ 有效隔离了外部系统复杂性
- ✅ 数据转换逻辑完整
- ✅ 异常处理机制完善

**评分检查点**：
```java
// ✅ 正确：完整的防腐层实现
public Optional<OrderProduct> translateProductInfo(String productId, String skuCode) {
    try {
        ExternalProductInfo external = productService.getProduct(productId, skuCode);
        
        if (external == null || !validateProductForOrder(external)) {
            return Optional.empty();
        }
        
        OrderProduct orderProduct = OrderProduct.builder()
            .productId(external.getId())
            .productName(external.getName())
            .price(convertMoneyFormat(external.getPrice()))
            .build();
            
        return Optional.of(orderProduct);
        
    } catch (ExternalServiceException e) {
        handleExternalServiceException(e);
        return Optional.empty();
    }
}
```

### 4.2 Saga模式实现 (12分)

**评分标准**：

**优秀 (11-12分)**：
- ✅ Saga流程设计合理
- ✅ 补偿机制完整
- ✅ 状态管理清晰
- ✅ 错误处理完善

**良好 (9-10分)**：
- ✅ 基本的Saga流程正确
- ✅ 主要补偿操作实现
- ⚠️ 部分错误处理不够完善

**评分检查点**：
```java
// ✅ 正确：完整的Saga实现
public SagaExecutionResult execute() {
    updateState(SagaState.STARTED);
    
    try {
        // 步骤1：验证订单
        SagaStepResult step1 = validateOrderAndProducts();
        recordStep("VALIDATE", step1.getResult(), null);
        
        // 步骤2：预留库存
        SagaStepResult step2 = reserveInventory();
        recordStep("RESERVE", step2.getResult(), 
                  () -> compensateInventoryReservation());
        
        // 其他步骤...
        
        updateState(SagaState.COMPLETED);
        return SagaExecutionResult.success();
        
    } catch (Exception e) {
        updateState(SagaState.COMPENSATING);
        compensate();
        return SagaExecutionResult.failure(e.getMessage());
    }
}
```

## 5. 代码质量评分(15分)

### 5.1 设计模式使用 (6分)

**评分标准**：

**优秀 (5-6分)**：
- ✅ 正确使用工厂方法模式
- ✅ 合理应用值对象模式
- ✅ 恰当使用仓储模式

**评分检查点**：
```java
// ✅ 正确：工厂方法模式
public static Product create(ProductName name, String description, Category category) {
    ProductId id = ProductId.generate();
    return new Product(id, name, description, category);
}

// ✅ 正确：值对象模式
public class Money extends ValueObject {
    private final BigDecimal amount;
    private final String currency;
    
    // 不可变性、值相等...
}
```

### 5.2 异常处理 (4分)

**评分标准**：

**优秀 (4分)**：
- ✅ 区分业务异常和系统异常
- ✅ 异常信息有意义
- ✅ 异常处理策略合理

### 5.3 代码规范 (5分)

**评分标准**：

**优秀 (4-5分)**：
- ✅ 命名规范，体现业务语义
- ✅ 代码结构清晰
- ✅ 注释完整且有意义

## 6. 业务理解评分(10分)

### 6.1 业务规则实现 (6分)

**评分检查点**：
- BR001: 产品必须有名称、描述和至少一个SKU ✅
- BR002: 订单必须有至少一个订单项 ✅  
- BR003: 库存预留不能超过可用库存 ✅
- BR004: 订单支付前必须预留库存 ✅

### 6.2 领域知识体现 (4分)

**评分检查点**：
- 产品目录上下文体现搜索优化特色 ✅
- 订单管理上下文体现流程协调特色 ✅
- 库存管理上下文体现并发安全特色 ✅

## 7. 评分实施指南

### 7.1 评分流程

**第一步：功能完整性检查**
- 检查所有TODO是否完成
- 验证基本功能是否可用
- 确认代码能够编译运行

**第二步：概念理解评估**
- 检查DDD概念的理解程度
- 评估业务建模的合理性
- 验证设计决策的正确性

**第三步：代码质量评估**  
- 检查代码规范和可读性
- 评估设计模式的使用
- 验证异常处理的完整性

**第四步：综合评分**
- 按照权重计算各维度得分
- 给出总体评价和改进建议
- 记录优秀实践和典型问题

### 7.2 常见扣分点

**重大扣分(每项扣5-10分)**：
- ❌ 上下文职责混乱，边界不清
- ❌ 聚合设计错误，违反事务边界
- ❌ 缺少关键的业务规则验证
- ❌ Saga补偿机制缺失或错误

**一般扣分(每项扣2-5分)**：
- ⚠️ 命名不规范，缺乏业务语义
- ⚠️ 异常处理不完整
- ⚠️ 代码注释缺失或不准确
- ⚠️ 设计模式使用不当

**轻微扣分(每项扣1-2分)**：
- ⚠️ 代码格式不规范
- ⚠️ 变量命名不够清晰
- ⚠️ 部分TODO注释未删除

### 7.3 加分项

**优秀设计(每项加2-5分)**：
- ✨ 创新性的业务规则实现
- ✨ 优雅的设计模式应用
- ✨ 完善的错误处理机制
- ✨ 深度的业务理解体现

**最佳实践(每项加1-3分)**：
- ✨ 详细且准确的代码注释
- ✨ 完整的单元测试覆盖
- ✨ 良好的代码组织结构

## 8. 评分示例

### 8.1 优秀实现示例(92分)

**优点**：
- DDD概念理解深刻，上下文划分合理 (28/30)
- 聚合设计优雅，业务规则封装完整 (23/25)
- 集成层设计完善，Saga模式实现正确 (18/20)
- 代码质量高，设计模式使用得当 (14/15)
- 业务理解深入，规则实现完整 (9/10)

**改进建议**：
- 部分异常信息可以更具体
- 可以增加更多的业务场景覆盖

### 8.2 良好实现示例(82分)

**优点**：
- 基本掌握DDD核心概念 (25/30)
- 聚合设计基本正确 (20/25)
- 集成层功能完整 (16/20)
- 代码规范良好 (12/15)
- 业务规则实现正确 (9/10)

**需要改进**：
- 上下文边界还可以更清晰
- Saga补偿机制需要加强
- 异常处理可以更完善

### 8.3 中等实现示例(75分)

**需要重点改进**：
- 上下文职责划分存在混乱
- 聚合边界设计不够合理
- 防腐层实现不够完整
- 部分业务规则缺失

这个评分体系为阶段3的考核提供了全面、客观的评估标准，确保学习者能够真正掌握DDD战略设计的核心技能。