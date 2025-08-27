# 第三阶段实现指导 - 限界上下文划分

## 📋 考核目标

本阶段要求您完成WiseConsult平台的多上下文系统设计与实现，展示对DDD战略设计的深度理解。

### 核心能力评估

1. **限界上下文识别与划分** (30分)
   - 能够准确识别业务边界
   - 合理划分上下文职责
   - 设计清晰的统一语言

2. **上下文映射设计** (25分)
   - 选择合适的集成模式
   - 控制依赖方向
   - 设计有效的集成策略

3. **防腐层实现** (25分)
   - 保护领域模型纯净性
   - 实现概念转换
   - 处理不同上下文的语义差异

4. **跨上下文协作** (15分)
   - 实现Saga模式
   - 处理分布式事务
   - 保证数据最终一致性

5. **系统架构文档** (5分)
   - 完整的上下文地图
   - 架构决策记录(ADR)

## 🎯 实现任务清单

### 第一阶段：上下文识别与建模 (第1-2天)

#### ✅ 任务1: 完成共享内核设计
- [ ] 实现 `Money.java` 货币值对象
- [ ] 实现 `Email.java` 邮箱值对象  
- [ ] 添加必要的业务验证逻辑
- [ ] 编写单元测试

**实现要点**:
```java
// 货币值对象设计要点
public final class Money implements ValueObject {
    // TODO 1: 定义私有属性 - amount(BigDecimal), currency(Currency)
    // TODO 2: 实现私有构造函数，确保不变性
    // TODO 3: 实现工厂方法 - of(), cny(), zero()
    // TODO 4: 实现货币运算 - add(), subtract(), multiply()
    // TODO 5: 实现货币比较 - isGreaterThan(), isEqualTo()
}
```

#### ✅ 任务2: 设计产品目录上下文
- [ ] 实现 `Product.java` 聚合根
- [ ] 实现 `ProductId.java` 强类型标识符
- [ ] 实现 `ProductName.java` 值对象（支持搜索优化）
- [ ] 实现 `Category.java` 分类值对象（支持层级结构）
- [ ] 实现 `ProductSKU.java` SKU值对象
- [ ] 设计 `ProductRepository.java` 仓储接口

**关键考核点**:
- 产品聚合根的业务逻辑封装
- 搜索相关的特殊业务方法
- 支持产品分类的层级导航

#### ✅ 任务3: 设计订单管理上下文
- [ ] 实现 `Order.java` 聚合根
- [ ] 实现 `OrderProduct.java` 值对象（商品快照）
- [ ] 实现订单状态管理和生命周期控制
- [ ] 设计订单的业务规则和约束

**统一语言对比**:
```java
// 产品目录上下文的Product - 关注完整信息和搜索
public class Product {
    private ProductName name;
    private String description;
    private List<ProductSKU> skus;
    private Set<String> searchTags;
    // 搜索和展示相关的完整信息
}

// 订单管理上下文的OrderProduct - 关注交易快照  
public class OrderProduct {
    private String productId;
    private String productName;  // 下单时的快照
    private Money unitPrice;     // 价格快照
    // 只保留订单处理需要的信息
}
```

### 第二阶段：上下文集成实现 (第3-4天)

#### ✅ 任务4: 实现防腐层
- [ ] 设计 `OrderManagementAntiCorruptionLayer.java`
- [ ] 实现产品目录到订单的概念转换
- [ ] 实现用户管理到订单客户的转换
- [ ] 实现库存检查的防腐层处理

**防腐层实现示例**:
```java
@Component
public class OrderManagementAntiCorruptionLayer {
    
    // TODO: 实现产品转换方法
    public OrderProduct translateProduct(ProductId productId, String skuCode) {
        // 1. 从产品目录上下文获取产品信息
        // 2. 转换为订单上下文的概念
        // 3. 返回OrderProduct实例
    }
    
    // TODO: 实现客户转换方法  
    public OrderCustomer translateCustomer(UserId userId) {
        // 转换用户信息为订单客户概念
    }
}
```

#### ✅ 任务5: 实现库存管理上下文
- [ ] 设计 `Inventory.java` 聚合根
- [ ] 实现库存预留和释放逻辑
- [ ] 实现库存检查和更新机制
- [ ] 设计并发控制策略

#### ✅ 任务6: 实现Saga模式协调器
- [ ] 设计 `OrderProcessingSaga.java`
- [ ] 实现跨上下文的订单处理流程
- [ ] 实现补偿操作机制
- [ ] 处理分布式事务的失败恢复

**Saga模式实现要点**:
```java
public class OrderProcessingSaga {
    
    public void processOrder(OrderId orderId) {
        var sagaId = SagaId.generate();
        var saga = OrderProcessingSagaState.start(sagaId, orderId);
        
        try {
            // TODO: 步骤1 - 创建订单
            executeCreateOrder(saga);
            
            // TODO: 步骤2 - 检查和预留库存  
            executeInventoryReservation(saga);
            
            // TODO: 步骤3 - 处理支付
            executePayment(saga);
            
            // TODO: 步骤4 - 确认订单
            executeOrderConfirmation(saga);
            
        } catch (SagaStepFailedException e) {
            // TODO: 执行补偿操作
            executeCompensation(saga, e.getFailedStep());
        }
    }
}
```

### 第三阶段：测试与文档 (第5天)

#### ✅ 任务7: 编写集成测试
- [ ] 测试跨上下文的完整业务流程
- [ ] 验证防腐层的转换正确性
- [ ] 测试Saga协调器的补偿机制
- [ ] 验证数据一致性保证

#### ✅ 任务8: 完成架构文档
- [ ] 绘制完整的上下文地图
- [ ] 编写架构决策记录(ADR)
- [ ] 说明各上下文的职责边界
- [ ] 记录集成模式的选择理由

## 📊 评分标准

### 优秀标准 (90-100分)

- ✅ 准确识别业务边界，上下文职责清晰
- ✅ 统一语言设计合理，概念模型清晰
- ✅ 防腐层设计优雅，有效保护领域模型
- ✅ Saga模式实现完整，补偿机制健壮
- ✅ 代码结构清晰，注释详细，测试覆盖率高

### 良好标准 (75-89分)

- ✅ 基本正确的上下文划分
- ✅ 实现主要的业务功能
- ✅ 防腐层基本功能正确
- ✅ 简单的跨上下文协作
- ✅ 基础的测试用例

### 及格标准 (60-74分)

- ✅ 能够识别主要的上下文边界
- ✅ 基本的领域模型实现
- ✅ 简单的上下文集成
- ✅ 部分功能测试

## 🚀 实现建议

### 开发顺序建议

1. **先内聚再集成**: 先完善各个上下文内部的领域模型，再考虑上下文间集成
2. **测试驱动**: 每完成一个聚合根就编写对应的单元测试
3. **迭代演进**: 先实现基础功能，再逐步增加复杂的业务规则
4. **文档同步**: 边开发边更新架构文档和ADR

### 常见陷阱

1. **过度耦合**: 避免上下文间直接引用领域对象
2. **概念混淆**: 确保每个上下文有独立的统一语言
3. **事务边界**: 不要跨上下文设计强一致性事务
4. **模型泄漏**: 通过防腐层保护下游上下文模型

## 💡 参考资源

- 教学版本代码: `../teaching-version/`
- DDD理论文档: `../../docs/07-bounded-context-deep-dive.md`
- 上下文映射指南: `../../docs/08-context-mapping-complete-guide.md`

## 📝 提交要求

### 代码提交
- 所有TODO标记的代码必须完成
- 通过所有单元测试和集成测试
- 代码符合团队编码规范

### 文档提交
- 完整的上下文地图设计
- 架构决策记录(ADR)文档
- 实现总结和反思报告

---

**开始您的DDD战略设计之旅吧！记住，限界上下文不仅是技术架构，更是业务架构的体现。** 🚀