# 第三阶段：限界上下文划分 - 考核版本

## 🎯 考核目标

通过完成WiseConsult数字化转型咨询平台的多上下文系统实现，展示您对DDD战略设计的深度掌握。

### 📋 能力评估维度

| 评估维度 | 权重 | 考核要点 |
|----------|------|----------|
| **限界上下文识别** | 30% | 业务边界识别、职责划分、统一语言设计 |
| **上下文映射设计** | 25% | 集成模式选择、依赖方向控制、策略设计 |
| **防腐层实现** | 25% | 模型保护、概念转换、语义差异处理 |
| **跨上下文协作** | 15% | Saga模式、分布式事务、数据一致性 |
| **架构文档** | 5% | 上下文地图、ADR文档、设计说明 |

## 🚀 快速开始

### 1. 环境准备

```bash
# 检查Java版本（需要17+）
java -version

# 检查Maven版本（需要3.8+）
mvn -version

# 克隆并进入项目目录
cd assessment-version
```

### 2. 项目构建

```bash
# 编译项目（初次构建可能有编译错误，这是正常的）
mvn clean compile

# 运行测试（完成实现后应该全部通过）
mvn test
```

## 📁 项目结构

```
assessment-version/
├── docs/                              # 考核指导文档
│   ├── implementation-guide.md        # 详细实现指导
│   ├── context-mapping-patterns.md    # 上下文映射模式说明
│   └── assessment-criteria.md         # 评分标准详解
├── shared-kernel/                     # 共享内核（17个TODO）
│   └── src/main/java/com/wiseconsult/shared/
│       ├── Money.java                 # 货币值对象 ⭐️核心
│       └── Email.java                 # 邮箱值对象
├── product-catalog-context/           # 产品目录上下文（25个TODO）
│   └── src/main/java/com/wiseconsult/productcatalog/
│       ├── domain/model/
│       │   ├── Product.java           # 产品聚合根 ⭐️核心
│       │   ├── ProductId.java         # 产品标识符
│       │   ├── ProductName.java       # 产品名称（支持搜索）
│       │   ├── Category.java          # 分类（层级结构）
│       │   └── ProductSKU.java        # SKU值对象
│       ├── domain/service/
│       │   └── ProductCatalogService.java
│       └── domain/repository/
│           └── ProductRepository.java
├── order-management-context/          # 订单管理上下文（30个TODO）
│   └── src/main/java/com/wiseconsult/ordermanagement/
│       ├── domain/model/
│       │   ├── Order.java             # 订单聚合根 ⭐️核心
│       │   ├── OrderId.java           # 订单标识符
│       │   ├── OrderProduct.java      # 订单商品（快照）⭐️关键
│       │   └── OrderStatus.java       # 订单状态
│       └── domain/service/
├── inventory-management-context/      # 库存管理上下文（20个TODO）
│   └── src/main/java/com/wiseconsult/inventory/
│       ├── domain/model/
│       │   ├── Inventory.java         # 库存聚合根
│       │   └── InventoryItem.java     # 库存项
│       └── domain/service/
└── integration-layer/                 # 集成层（35个TODO）
    └── src/main/java/com/wiseconsult/integration/
        ├── anticorruption/            # 防腐层 ⭐️核心
        │   └── OrderManagementAntiCorruptionLayer.java
        ├── saga/                      # Saga协调器 ⭐️核心
        │   └── OrderProcessingSaga.java
        └── events/                    # 跨上下文事件
            └── DomainEventPublisher.java
```

> **⭐️ 标记的文件是考核重点**，包含核心的限界上下文和DDD概念

## 🎯 实现路径

### 阶段1: 基础建模 (建议用时：2天)

```bash
# 优先级顺序
1. shared-kernel/Money.java           # 17个TODO - 共享内核基础
2. product-catalog-context/Product.java  # 15个TODO - 产品聚合根
3. order-management-context/OrderProduct.java  # 12个TODO - 概念转换关键
```

**关键学习点**：
- 值对象的不变性设计
- 聚合根的业务逻辑封装  
- 跨上下文的概念差异

### 阶段2: 上下文集成 (建议用时：2天)

```bash
# 集成重点
1. integration-layer/OrderManagementAntiCorruptionLayer.java  # 18个TODO
2. order-management-context/Order.java    # 15个TODO - 订单聚合根
3. inventory-management-context/Inventory.java  # 12个TODO
```

**关键学习点**：
- 防腐层的概念转换
- 聚合间的协作模式
- 业务规则的分布式处理

### 阶段3: 流程协调 (建议用时：1天)

```bash
# 协调重点  
1. integration-layer/saga/OrderProcessingSaga.java  # 17个TODO
2. 完成剩余的TODO项
3. 编写集成测试
```

**关键学习点**：
- Saga模式的补偿机制
- 分布式事务协调
- 跨上下文数据一致性

## 📊 自我评估清单

### ✅ 共享内核 (17个TODO)

- [ ] `Money.java` - 货币值对象完整实现
- [ ] `Email.java` - 邮箱值对象基础实现
- [ ] 单元测试覆盖核心场景
- [ ] 业务规则验证完善

### ✅ 产品目录上下文 (25个TODO)

- [ ] `Product.java` - 产品聚合根业务逻辑
- [ ] `ProductName.java` - 搜索优化功能
- [ ] `Category.java` - 层级分类支持
- [ ] `ProductSKU.java` - SKU值对象设计
- [ ] 领域服务和仓储接口

### ✅ 订单管理上下文 (30个TODO)

- [ ] `Order.java` - 订单聚合根完整实现
- [ ] `OrderProduct.java` - 商品快照概念
- [ ] 订单状态管理和生命周期
- [ ] 与其他上下文的集成点

### ✅ 库存管理上下文 (20个TODO)

- [ ] `Inventory.java` - 库存聚合根
- [ ] 库存预留和释放机制
- [ ] 并发控制策略
- [ ] 库存检查服务

### ✅ 集成层 (35个TODO)

- [ ] 防腐层 - 概念转换正确性
- [ ] Saga协调器 - 完整业务流程
- [ ] 补偿机制 - 失败恢复处理
- [ ] 事件发布 - 跨上下文通信

## 🔍 关键代码模板

### 防腐层实现示例

```java
@Component
public class OrderManagementAntiCorruptionLayer {
    
    // TODO: 产品目录 → 订单管理转换
    public OrderProduct translateProduct(ProductId productId, String skuCode) {
        // 1. 调用产品目录服务获取产品信息
        // 2. 提取订单需要的信息（名称、价格、图片等）
        // 3. 创建OrderProduct快照对象
        // 4. 返回转换结果
    }
    
    // TODO: 用户管理 → 订单客户转换
    public OrderCustomer translateCustomer(UserId userId) {
        // 转换用户信息为订单上下文的客户概念
    }
}
```

### Saga模式实现要点

```java
public class OrderProcessingSaga {
    
    public void processOrder(OrderId orderId) {
        // TODO: 实现标准Saga模式
        // 1. 创建Saga状态管理
        // 2. 按顺序执行步骤（创建订单→预留库存→处理支付→确认订单）
        // 3. 任何步骤失败都执行补偿操作
        // 4. 保证最终一致性
    }
}
```

## 📝 提交指南

### 代码质量要求

- ✅ 所有TODO必须完成且功能正确
- ✅ 通过所有单元测试
- ✅ 代码注释清晰，符合团队规范
- ✅ 无明显的代码异味

### 文档要求

- ✅ 完整的上下文地图设计
- ✅ 架构决策记录(ADR)
- ✅ 各上下文职责说明
- ✅ 集成策略选择理由

### 测试要求

- ✅ 单元测试覆盖核心业务逻辑
- ✅ 集成测试验证跨上下文协作
- ✅ 异常场景和边界条件测试
- ✅ Saga补偿机制测试

## 💡 学习提示

### 常见问题

1. **概念混淆**: 确保每个上下文有独立的统一语言
2. **过度耦合**: 避免上下文间直接引用领域对象
3. **事务边界**: 不要跨上下文设计强一致性事务
4. **模型泄漏**: 通过防腐层保护下游上下文

### 参考资源

- 📖 教学版本代码: `../teaching-version/`
- 📚 实现指导: `docs/implementation-guide.md`
- 🎯 评分标准: `docs/assessment-criteria.md`

## 🏆 成功标准

### 优秀 (90-100分)

- 深刻理解限界上下文概念，准确识别业务边界
- 防腐层设计优雅，有效保护领域模型
- Saga模式实现完整，补偿机制健壮
- 代码质量高，架构文档完善

### 良好 (75-89分)

- 基本正确的上下文划分和实现
- 主要功能完整，集成方式合理
- 有基础的错误处理和测试

### 及格 (60-74分)

- 能够识别主要上下文边界
- 基本功能实现正确
- 简单的上下文集成

---

**开始您的限界上下文设计之旅！记住，这不仅是技术实现，更是对业务领域深度理解的体现。** 🚀

*预计完成时间: 5-7个工作日*  
*难度等级: ⭐⭐⭐⭐☆ (较高)*