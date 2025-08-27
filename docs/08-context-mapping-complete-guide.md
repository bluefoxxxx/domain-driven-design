# 上下文映射完全指南：编织系统全局

## 📖 本章概览

在上一章中，我们学会了如何识别和设计限界上下文。但现实中的业务系统不是一个个孤立的岛屿——它们需要相互协作才能完成完整的业务流程。一个客户下单的过程可能涉及商品目录、库存管理、订单处理、支付、物流等多个上下文的协同工作。

**上下文映射（Context Map）**正是为此而生。它不仅描述了限界上下文之间的技术集成关系，更重要的是，它揭示了团队之间的协作模式和权力关系。

## 🎯 学习目标

- 理解上下文映射的本质和价值
- 掌握各种上下文集成模式及其适用场景
- 学会绘制和维护上下文映射图
- 理解集成模式对团队协作的影响
- 掌握上下文映射的演进策略

---

## 1. 上下文映射：不仅是技术，更是组织

### 1.1 什么是上下文映射

**上下文映射（Context Map）**是一种用于描述限界上下文之间关系的可视化图表和文档。它回答了以下关键问题：

- **哪些上下文需要协作？** - 识别集成需求
- **它们如何协作？** - 定义集成模式
- **谁主导这种协作？** - 明确权力关系
- **团队如何配合？** - 指导组织协作

### 1.2 一个真实的例子

让我们以一个电商平台的"客户下单"流程为例：

```mermaid
graph LR
    A[客户浏览商品] --> B[添加到购物车]
    B --> C[确认订单]
    C --> D[选择支付方式]
    D --> E[完成支付]
    E --> F[减少库存]
    F --> G[安排发货]
    G --> H[物流跟踪]
    H --> I[确认收货]
```

这个看似简单的流程，实际上涉及了多个限界上下文：

- **商品目录上下文**：提供商品信息
- **购物车上下文**：管理购物车状态
- **订单管理上下文**：处理订单生命周期
- **支付上下文**：处理支付流程
- **库存管理上下文**：管理商品库存
- **物流上下文**：处理配送流程
- **客户服务上下文**：处理售后问题

这些上下文之间必须协作才能完成完整的业务目标。

### 1.3 上下文映射的层次

#### 层次1：技术集成
描述系统间的技术交互方式：
- API调用
- 消息队列
- 数据库共享
- 文件交换

#### 层次2：数据转换
描述不同上下文间的数据映射：
- 模型转换
- 格式适配
- 语义翻译

#### 层次3：组织协作
描述团队间的工作关系：
- 沟通频率
- 决策权力
- 协调成本
- 交付依赖

**重要理解**：
> 上下文映射不仅仅是架构图，它更是组织协作的蓝图。技术架构往往反映组织架构，而组织架构又影响技术选择。

---

## 2. 上下文集成模式详解

DDD总结了多种经过实践验证的集成模式。每种模式不仅代表了一种技术实现方式，更重要的是，它反映了团队间的协作关系。

### 2.1 合作关系（Partnership）

#### 定义
两个上下文/团队紧密合作，共同为实现某个业务目标负责，一荣俱荣，一损俱损。

#### 团队关系特征
- **平等合作**：没有明显的上下游关系
- **高频沟通**：团队间有密切的日常协作
- **共同目标**：为同一个业务目标负责
- **联合规划**：共同规划接口和演进路径

#### 适用场景
- 功能紧密相关，必须同时交付
- 两个团队有相似的技术栈和工作方式
- 业务变化时需要两个上下文同步调整

#### 实际案例：订单与支付的合作

**业务背景**：
在电商系统中，订单管理和支付处理必须紧密配合，订单状态变化直接影响支付流程，支付结果又直接影响订单状态。

**技术实现**：
```java
// 订单上下文中的接口
public interface PaymentService {
    PaymentResult processPayment(OrderId orderId, PaymentRequest request);
    void cancelPayment(OrderId orderId);
}

// 支付上下文中的接口  
public interface OrderNotificationService {
    void notifyPaymentCompleted(OrderId orderId, PaymentId paymentId);
    void notifyPaymentFailed(OrderId orderId, String reason);
}
```

**协作方式**：
- 两个团队共同设计API接口
- 定期举行联合会议讨论业务变更
- 同步发布新版本
- 共同承担业务目标的责任

**优点**：
- 高度协调，能快速响应业务变化
- 接口设计最优，减少不必要的复杂性
- 问题定位快速，责任明确

**缺点**：
- 协调成本高
- 团队自治度低
- 技术选型受限

### 2.2 共享内核（Shared Kernel）

#### 定义
两个上下文共享一小部分通用的领域模型代码。这是最紧密的耦合关系。

#### 团队关系特征
- **极度紧密**：共享同一份代码
- **协商一致**：任何修改都需要两个团队同意
- **高协调成本**：修改影响范围大

#### 适用场景
- 存在大量通用的核心概念
- 两个上下文的业务逻辑高度重叠
- 维护两套类似代码的成本过高

#### 实际案例：用户管理的共享内核

**业务背景**：
在一个企业级平台中，多个业务模块都需要用户信息，包括基本信息、权限、偏好等。

**技术实现**：
```java
// 共享内核：user-core
public class User {
    private UserId id;
    private String name;
    private Email email;
    private Set<Role> roles;
    
    // 核心的用户行为
    public boolean hasPermission(Permission permission) {
        return roles.stream()
            .flatMap(role -> role.getPermissions().stream())
            .anyMatch(p -> p.equals(permission));
    }
}

public class UserRepository {
    User findById(UserId id);
    void save(User user);
}
```

**使用方式**：
```java
// 订单管理上下文使用共享内核
public class OrderService {
    private UserRepository userRepository; // 来自共享内核
    
    public void createOrder(CreateOrderRequest request) {
        User user = userRepository.findById(request.getUserId());
        if (!user.hasPermission(Permission.PLACE_ORDER)) {
            throw new InsufficientPermissionException();
        }
        // 创建订单逻辑...
    }
}

// 商品管理上下文也使用相同的共享内核
public class ProductService {
    private UserRepository userRepository; // 相同的共享内核
    
    public void createProduct(CreateProductRequest request) {
        User user = userRepository.findById(request.getCreatorId());
        if (!user.hasPermission(Permission.MANAGE_PRODUCT)) {
            throw new InsufficientPermissionException();
        }
        // 创建商品逻辑...
    }
}
```

**管理方式**：
- 共享内核有独立的版本管理
- 任何修改需要所有使用方同意
- 有严格的向后兼容性要求

**优点**：
- 避免了重复实现
- 保证了一致性
- 减少了维护成本

**缺点**：
- 修改困难，需要多方协调
- 版本管理复杂
- 限制了各自的演进速度

**注意事项**：
共享内核应该谨慎使用，只有在以下情况下才考虑：
- 共享的部分非常稳定，很少变化
- 维护两套代码的成本确实很高
- 团队间协作非常顺畅

### 2.3 客户-供应商（Customer-Supplier）

#### 定义
上游（供应商）上下文为下游（客户）上下文提供服务。下游的需求会影响上游的开发优先级。

#### 团队关系特征
- **明确的上下游**：一个提供服务，一个消费服务
- **需求驱动**：下游可以向上游提出需求
- **协作但有主次**：上游会考虑下游需求，但保持主导权

#### 适用场景
- 有明确的服务提供方和消费方
- 双方团队愿意协作
- 下游对上游有一定的影响力

#### 实际案例：商品目录服务与营销服务

**业务背景**：
营销团队需要商品信息来制作广告和推荐，商品目录团队愿意配合营销需求。

**协作模式**：
```
商品目录服务（供应商）    营销服务（客户）
        ↓                     ↑
    提供商品API              提出需求
        ↓                     ↑  
    考虑营销需求              消费商品数据
```

**需求协作过程**：
```
1. 营销团队提需求：
   "我们需要商品的营销标签和促销信息"

2. 商品团队评估：
   "这个需求合理，我们可以在下个版本中提供"

3. 接口设计协商：
   商品团队："我们建议这样设计API..."
   营销团队："我们希望能增加这个字段..."

4. 实现与交付：
   商品团队实现新API，营销团队进行集成测试
```

**技术实现**：
```java
// 上游：商品目录服务API
@RestController
public class ProductController {
    
    // 基础商品信息接口
    @GetMapping("/products/{id}")
    public ProductInfo getProduct(@PathVariable ProductId id) {
        return productService.getProductInfo(id);
    }
    
    // 为营销团队定制的接口
    @GetMapping("/products/{id}/marketing")
    public ProductMarketingInfo getProductForMarketing(@PathVariable ProductId id) {
        return productService.getProductMarketingInfo(id);
    }
}

// 专为营销定制的数据模型
public class ProductMarketingInfo {
    private ProductId id;
    private String name;
    private String marketingTitle;        // 营销标题
    private List<String> marketingTags;   // 营销标签
    private PromotionInfo promotion;      // 促销信息
    private String targetAudience;        // 目标受众
}

// 下游：营销服务使用商品信息
@Service
public class CampaignService {
    private ProductServiceClient productClient;
    
    public Campaign createProductCampaign(ProductId productId) {
        ProductMarketingInfo productInfo = productClient.getProductForMarketing(productId);
        
        return Campaign.builder()
            .title(productInfo.getMarketingTitle())
            .tags(productInfo.getMarketingTags())
            .targetAudience(productInfo.getTargetAudience())
            .build();
    }
}
```

**优点**：
- 明确的责任分工
- 下游需求得到响应
- 保持一定的灵活性

**缺点**：
- 上游需要考虑多个下游的需求
- 协调成本存在但可控
- 接口可能变得复杂

### 2.4 遵奉者（Conformist）

#### 定义
下游上下文完全遵从上游上下文的模型和语言，没有能力或意愿去影响上游。

#### 团队关系特征
- **上强下弱**：上游占据主导地位
- **被动接受**：下游只能适应上游的接口
- **影响力有限**：下游对上游的影响微乎其微

#### 适用场景
- 与外部强大系统集成（如大型SaaS平台）
- 与不可改变的遗留系统集成
- 与开源软件或第三方库集成
- 内部系统但上游团队不愿配合

#### 实际案例：与第三方支付系统集成

**业务背景**：
电商平台需要集成微信支付，必须完全按照微信支付的API规范来实现。

**技术实现**：
```java
// 完全按照微信支付的模型定义
public class WeChatPayRequest {
    private String appid;           // 微信分配的公众账号ID
    private String mch_id;          // 微信分配的商户号  
    private String nonce_str;       // 随机字符串
    private String body;            // 商品描述
    private String out_trade_no;    // 商户订单号
    private String total_fee;       // 总金额，单位为分
    private String spbill_create_ip; // 终端IP
    private String notify_url;      // 通知地址
    private String trade_type;      // 交易类型
    private String sign;            // 签名
    
    // 完全按照微信的命名和数据格式
}

// 适配器模式：将内部模型转换为微信模型
@Service
public class WeChatPaymentService implements PaymentService {
    private WeChatPayClient weChatClient;
    
    @Override
    public PaymentResult processPayment(PaymentRequest request) {
        // 将内部模型转换为微信模型
        WeChatPayRequest weChatRequest = convertToWeChatRequest(request);
        
        // 调用微信API
        WeChatPayResponse weChatResponse = weChatClient.pay(weChatRequest);
        
        // 将微信响应转换为内部模型
        return convertToInternalResult(weChatResponse);
    }
    
    private WeChatPayRequest convertToWeChatRequest(PaymentRequest request) {
        return WeChatPayRequest.builder()
            .appid(weChatConfig.getAppId())
            .mch_id(weChatConfig.getMerchantId())
            .out_trade_no(request.getOrderId().toString())
            .total_fee(request.getAmount().multiply(100).toString()) // 转换为分
            .body(request.getDescription())
            .notify_url(weChatConfig.getNotifyUrl())
            .trade_type("JSAPI")
            .build();
    }
}
```

**处理策略**：
- 完全接受上游的数据模型和API设计
- 使用适配器模式进行模型转换
- 在内部保持自己的领域模型

**优点**：
- 实现简单，不需要协调
- 可以快速集成成熟的外部服务
- 减少沟通成本

**缺点**：
- 被动接受，缺乏控制力
- 可能需要复杂的适配逻辑
- 上游变更时必须跟随

### 2.5 防腐层（Anti-Corruption Layer, ACL）

#### 定义
在下游上下文中建立一个独立的转换层，将上游模型的概念翻译成本上下文能理解的模型，保护自己的领域不被外部概念"腐化"。

#### 团队关系特征
- **防御性**：主动保护自己的领域模型
- **独立性**：不依赖上游的模型设计
- **转换职责**：承担模型转换的复杂性

#### 适用场景
- 与设计糟糕的遗留系统集成
- 与第三方系统集成，但不想被其模型影响
- 上游模型与下游的领域概念差异很大
- 需要保持下游模型的纯净性

#### 实际案例：与遗留ERP系统集成

**业务背景**：
新的电商系统需要从老的ERP系统同步商品信息，但ERP系统的数据模型设计很糟糕，包含大量冗余和不一致的数据。

**遗留系统的糟糕模型**：
```java
// ERP系统的商品表结构（简化版）
public class ERPProductRecord {
    private String PROD_ID;           // 商品ID
    private String PROD_NAME;         // 商品名称
    private String PROD_DESC1;        // 描述1
    private String PROD_DESC2;        // 描述2  
    private String PROD_DESC3;        // 描述3
    private String PRICE_1;           // 价格1（字符串！）
    private String PRICE_2;           // 价格2
    private String CATEGORY_CD;       // 类目代码
    private String CATEGORY_NM;       // 类目名称
    private String STATUS_FLAG;       // 状态标志（Y/N/A/D...）
    private String CREATE_DT;         // 创建日期（字符串格式）
    private String UPDATE_DT;         // 更新日期
    private String FIELD1;            // 预留字段1
    private String FIELD2;            // 预留字段2
    // ... 还有很多奇怪的字段
}
```

**防腐层设计**：
```java
// 防腐层：ERP数据适配器
@Component
public class ERPProductAdapter {
    
    public Product convertToProduct(ERPProductRecord erpRecord) {
        // 复杂的转换逻辑
        return Product.builder()
            .id(ProductId.of(erpRecord.getPROD_ID()))
            .name(cleanProductName(erpRecord.getPROD_NAME()))
            .description(combineDescriptions(erpRecord))
            .price(parsePrice(erpRecord.getPRICE_1()))
            .category(convertCategory(erpRecord))
            .status(convertStatus(erpRecord.getSTATUS_FLAG()))
            .createdAt(parseDate(erpRecord.getCREATE_DT()))
            .build();
    }
    
    private String cleanProductName(String rawName) {
        // 清理ERP中的脏数据
        return rawName != null ? rawName.trim().replaceAll("\\s+", " ") : "";
    }
    
    private String combineDescriptions(ERPProductRecord record) {
        // 合并多个描述字段
        StringBuilder desc = new StringBuilder();
        appendIfNotEmpty(desc, record.getPROD_DESC1());
        appendIfNotEmpty(desc, record.getPROD_DESC2()); 
        appendIfNotEmpty(desc, record.getPROD_DESC3());
        return desc.toString();
    }
    
    private Money parsePrice(String priceStr) {
        try {
            BigDecimal price = new BigDecimal(priceStr);
            return Money.of(price, "CNY");
        } catch (Exception e) {
            log.warn("Invalid price format: {}", priceStr);
            return Money.ZERO;
        }
    }
    
    private ProductStatus convertStatus(String statusFlag) {
        return switch (statusFlag) {
            case "Y" -> ProductStatus.ACTIVE;
            case "N" -> ProductStatus.INACTIVE;
            case "A" -> ProductStatus.ACTIVE;
            case "D" -> ProductStatus.DELETED;
            default -> ProductStatus.UNKNOWN;
        };
    }
    
    private Category convertCategory(ERPProductRecord record) {
        // 根据ERP的类目代码和名称创建Category对象
        return Category.of(
            CategoryId.of(record.getCATEGORY_CD()),
            record.getCATEGORY_NM()
        );
    }
}

// 数据同步服务
@Service
public class ProductSyncService {
    private ERPProductAdapter erpAdapter;
    private ProductRepository productRepository;
    
    public void syncProductsFromERP() {
        List<ERPProductRecord> erpRecords = erpService.getAllProducts();
        
        for (ERPProductRecord erpRecord : erpRecords) {
            try {
                // 通过防腐层转换
                Product product = erpAdapter.convertToProduct(erpRecord);
                
                // 使用纯净的领域对象
                productRepository.save(product);
                
            } catch (Exception e) {
                log.error("Failed to sync product: {}", erpRecord.getPROD_ID(), e);
            }
        }
    }
}
```

**防腐层的职责**：
1. **数据清洗**：处理脏数据和不一致的格式
2. **模型转换**：将外部模型转换为内部模型
3. **异常处理**：处理外部系统的异常情况
4. **语义翻译**：将外部概念翻译为内部概念

**优点**：
- 保护内部模型的纯净性
- 隔离外部系统的复杂性
- 提供稳定的内部接口
- 便于测试和维护

**缺点**：
- 增加了系统复杂性
- 需要维护转换逻辑
- 可能存在性能开销

### 2.6 开放主机服务（Open Host Service, OHS）

#### 定义
上游上下文通过定义一套公开、标准化的协议（如REST API）来提供服务，供多个下游消费。

#### 团队关系特征
- **服务提供者**：上游专注于提供稳定的服务
- **多个消费者**：服务多个下游客户
- **标准化接口**：提供通用的、文档化的API

#### 适用场景
- 一个核心服务需要被多个系统使用
- 希望减少点对点的集成复杂性
- 需要为外部第三方提供API

#### 实际案例：商品信息开放API

**业务背景**：
商品目录服务需要为多个内部系统（营销、客服、数据分析）以及外部合作伙伴提供商品信息。

**开放主机服务设计**：
```java
// 标准化的商品API
@RestController
@RequestMapping("/api/v1/products")
public class ProductOpenAPIController {
    
    private ProductQueryService productQueryService;
    
    // 基础商品信息查询
    @GetMapping("/{id}")
    public ProductDTO getProduct(@PathVariable String id) {
        Product product = productQueryService.findById(ProductId.of(id));
        return ProductDTOMapper.toDTO(product);
    }
    
    // 商品列表查询
    @GetMapping
    public PageResult<ProductDTO> getProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        ProductQuery query = ProductQuery.builder()
            .category(category)
            .brand(brand)
            .page(page)
            .size(size)
            .build();
            
        Page<Product> products = productQueryService.findProducts(query);
        return PageResult.of(products, ProductDTOMapper::toDTO);
    }
    
    // 商品搜索
    @GetMapping("/search")
    public List<ProductDTO> searchProducts(@RequestParam String q) {
        List<Product> products = productQueryService.search(q);
        return products.stream()
            .map(ProductDTOMapper::toDTO)
            .collect(Collectors.toList());
    }
}

// 标准化的数据传输对象
public class ProductDTO {
    private String id;
    private String name;
    private String description;
    private String category;
    private String brand;
    private PriceDTO price;
    private List<String> images;
    private Map<String, String> attributes;
    private String status;
    private String createdAt;
    private String updatedAt;
    
    // 标准的getter/setter...
}

// API文档和规范
@OpenAPIDefinition(
    info = @Info(
        title = "Product Open API",
        version = "v1.0",
        description = "标准化的商品信息API，为内外部系统提供商品数据访问服务"
    )
)
public class ProductOpenAPISpec {
    // OpenAPI规范定义...
}
```

**多个消费者的使用方式**：

```java
// 营销服务消费商品API
@Service
public class MarketingService {
    private ProductAPIClient productClient;
    
    public Campaign createProductCampaign(String productId) {
        ProductDTO product = productClient.getProduct(productId);
        
        return Campaign.builder()
            .productId(productId)
            .productName(product.getName())
            .productImage(product.getImages().get(0))
            .build();
    }
}

// 数据分析服务消费商品API
@Service  
public class AnalyticsService {
    private ProductAPIClient productClient;
    
    public void analyzeProductPerformance() {
        PageResult<ProductDTO> products = productClient.getProducts(null, null, 0, 100);
        
        products.getItems().forEach(product -> {
            // 分析商品数据...
            analyzeProduct(product);
        });
    }
}

// 外部合作伙伴也可以使用同样的API
// 第三方开发者通过公开的API文档进行集成
```

**优点**：
- 减少集成复杂性（1对N，而不是N对N）
- 提供标准化、文档化的接口
- 便于版本管理和兼容性控制
- 支持外部生态系统的发展

**缺点**：
- 需要考虑多个消费者的需求
- API设计需要更加通用和稳定
- 维护成本较高

### 2.7 发布语言（Published Language）

#### 定义
多个上下文之间通过一种共享的、文档化的信息格式（如JSON Schema, XML Schema, Avro）进行交流。

#### 团队关系特征
- **松散协作**：通过标准化格式协作
- **标准依赖**：依赖共同的数据格式规范
- **版本管理**：格式演进需要版本控制

#### 适用场景
- 事件驱动架构中的事件格式定义
- 批量数据交换
- 跨组织的数据集成
- 需要长期兼容性的数据交换

#### 实际案例：订单事件的发布语言

**业务背景**：
在事件驱动的电商系统中，订单相关的事件需要被多个上下文消费，需要定义标准的事件格式。

**发布语言定义**：
```json
// 订单事件的JSON Schema定义
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "Order Event Schema",
  "description": "电商系统订单事件的标准格式",
  "version": "1.2.0",
  
  "definitions": {
    "OrderPlaced": {
      "type": "object",
      "properties": {
        "eventId": {"type": "string"},
        "eventType": {"const": "OrderPlaced"},
        "eventTime": {"type": "string", "format": "date-time"},
        "eventVersion": {"const": "1.2.0"},
        "payload": {
          "type": "object", 
          "properties": {
            "orderId": {"type": "string"},
            "customerId": {"type": "string"},
            "orderItems": {
              "type": "array",
              "items": {
                "type": "object",
                "properties": {
                  "productId": {"type": "string"},
                  "productName": {"type": "string"},
                  "quantity": {"type": "integer"},
                  "unitPrice": {
                    "type": "object",
                    "properties": {
                      "amount": {"type": "number"},
                      "currency": {"type": "string"}
                    }
                  }
                }
              }
            },
            "totalAmount": {
              "type": "object",
              "properties": {
                "amount": {"type": "number"},
                "currency": {"type": "string"}
              }
            },
            "shippingAddress": {
              "type": "object",
              "properties": {
                "street": {"type": "string"},
                "city": {"type": "string"},
                "zipCode": {"type": "string"},
                "country": {"type": "string"}
              }
            }
          },
          "required": ["orderId", "customerId", "orderItems", "totalAmount"]
        }
      },
      "required": ["eventId", "eventType", "eventTime", "eventVersion", "payload"]
    }
  }
}
```

**事件生产和消费**：
```java
// 订单服务发布标准格式的事件
@Service
public class OrderEventPublisher {
    private EventBus eventBus;
    
    public void publishOrderPlaced(Order order) {
        OrderPlacedEvent event = OrderPlacedEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .eventType("OrderPlaced")
            .eventTime(Instant.now())
            .eventVersion("1.2.0")
            .payload(OrderPlacedPayload.builder()
                .orderId(order.getId().toString())
                .customerId(order.getCustomerId().toString())
                .orderItems(convertOrderItems(order.getItems()))
                .totalAmount(convertMoney(order.getTotalAmount()))
                .shippingAddress(convertAddress(order.getShippingAddress()))
                .build())
            .build();
            
        eventBus.publish("order.placed", event);
    }
}

// 库存服务消费标准格式的事件
@EventHandler("order.placed")
public class InventoryEventHandler {
    
    public void handle(OrderPlacedEvent event) {
        OrderPlacedPayload payload = event.getPayload();
        
        for (OrderItemData item : payload.getOrderItems()) {
            inventoryService.reduceStock(
                ProductId.of(item.getProductId()),
                item.getQuantity()
            );
        }
    }
}

// 营销服务也消费同样格式的事件
@EventHandler("order.placed")
public class MarketingEventHandler {
    
    public void handle(OrderPlacedEvent event) {
        OrderPlacedPayload payload = event.getPayload();
        
        // 更新客户购买历史
        customerAnalyticsService.recordPurchase(
            payload.getCustomerId(),
            payload.getTotalAmount(),
            payload.getOrderItems()
        );
        
        // 触发推荐算法
        recommendationService.updateRecommendations(payload.getCustomerId());
    }
}
```

**版本演进管理**：
```java
// 支持多版本的事件处理
@EventHandler("order.placed")
public class VersionAwareInventoryHandler {
    
    public void handle(String eventJson) {
        JsonNode eventNode = objectMapper.readTree(eventJson);
        String version = eventNode.get("eventVersion").asText();
        
        switch (version) {
            case "1.0.0" -> handleV1(eventNode);
            case "1.1.0" -> handleV11(eventNode);
            case "1.2.0" -> handleV12(eventNode);
            default -> throw new UnsupportedEventVersionException(version);
        }
    }
    
    private void handleV1(JsonNode eventNode) {
        // 处理1.0版本的事件格式
    }
    
    private void handleV12(JsonNode eventNode) {
        // 处理1.2版本的事件格式
    }
}
```

**优点**：
- 明确的数据交换标准
- 支持版本演进和兼容性管理
- 便于多团队协作
- 支持工具生成和验证

**缺点**：
- 需要维护格式规范
- 版本管理复杂性
- 可能存在格式转换开销

---

## 3. 绘制上下文映射图

### 3.1 映射图的基本元素

#### 符号约定
```
[上下文A] --模式--> [上下文B]

常用符号：
[BC] : Bounded Context (限界上下文)
--P--> : Partnership (合作关系)
--SK--> : Shared Kernel (共享内核)  
--CS--> : Customer-Supplier (客户-供应商)
--CF--> : Conformist (遵奉者)
--ACL--> : Anti-Corruption Layer (防腐层)
--OHS--> : Open Host Service (开放主机服务)
--PL--> : Published Language (发布语言)
```

### 3.2 实际案例：电商系统的上下文映射

```mermaid
graph TB
    subgraph "电商系统上下文映射图"
        UC[用户管理上下文<br/>User Context]
        PC[商品目录上下文<br/>Product Catalog Context]  
        IC[库存管理上下文<br/>Inventory Context]
        OC[订单管理上下文<br/>Order Context]
        PAC[支付上下文<br/>Payment Context]
        LC[物流上下文<br/>Logistics Context]
        MC[营销上下文<br/>Marketing Context]
        CSC[客服上下文<br/>Customer Service Context]
        
        UC --OHS--> OC
        UC --OHS--> MC
        PC --OHS--> OC
        PC --OHS--> MC
        PC --CS--> IC
        OC --P--> PAC
        OC --CS--> LC
        OC --PL--> IC
        OC --PL--> MC
        OC --PL--> CSC
        IC --ACL--> ERP[遗留ERP系统]
        PAC --CF--> WP[微信支付]
        PAC --CF--> AP[支付宝]
        LC --CF--> SF[顺丰API]
        MC --ACL--> CRM[遗留CRM系统]
    end
```

**映射关系说明**：

1. **用户管理 → 订单管理/营销**：开放主机服务
   - 用户管理提供标准化的用户API
   - 订单和营销服务作为消费者

2. **商品目录 → 订单管理/营销**：开放主机服务
   - 商品目录提供标准化的商品API
   - 多个服务消费商品信息

3. **商品目录 → 库存管理**：客户-供应商
   - 库存管理需要商品信息
   - 商品目录团队会考虑库存的需求

4. **订单管理 ↔ 支付管理**：合作关系
   - 两个团队紧密协作
   - 共同负责交易流程

5. **订单管理 → 物流管理**：客户-供应商
   - 物流服务订单的配送需求
   - 订单团队可以影响物流优先级

6. **订单管理 → 其他系统**：发布语言
   - 订单事件使用标准化格式
   - 多个系统监听订单事件

7. **支付管理 → 第三方支付**：遵奉者
   - 完全遵循第三方支付的API

8. **库存/营销 → 遗留系统**：防腐层
   - 保护新系统不被遗留系统污染

### 3.3 映射图的演进

上下文映射不是静态的，会随着业务和组织的变化而演进：

#### 演进示例：从单体到微服务

**阶段1：单体应用内的模块关系**
```
[订单模块] --直接调用--> [用户模块]
[订单模块] --直接调用--> [商品模块]
[订单模块] --直接调用--> [库存模块]
```

**阶段2：初步服务化**
```
[订单服务] --REST API--> [用户服务]
[订单服务] --REST API--> [商品服务]  
[订单服务] --REST API--> [库存服务]
```

**阶段3：成熟的上下文映射**
```
[订单上下文] --OHS--> [用户上下文]
[订单上下文] --CS--> [商品上下文]
[订单上下文] --PL--> [库存上下文]
```

---

## 📝 自我检测

### 检测题1：模式识别
以下场景应该使用哪种上下文集成模式？

**场景A**：新开发的客户关系管理系统需要从一个设计糟糕的旧系统中同步客户数据，旧系统的数据格式混乱，字段命名不规范。

**场景B**：订单管理团队和支付管理团队需要紧密配合，订单的每个状态变化都可能影响支付流程，两个团队经常需要协商接口变更。

**场景C**：商品信息服务需要为公司的多个内部系统（营销、客服、数据分析）以及外部的合作伙伴提供商品数据。

### 检测题2：映射图设计
请为以下在线教育系统设计上下文映射：
- 用户管理上下文：管理学员和教师信息
- 课程管理上下文：管理课程内容和结构
- 学习进度上下文：跟踪学员学习情况
- 支付上下文：处理课程购买
- 直播上下文：提供在线直播功能
- 第三方视频服务：提供视频存储和播放

### 检测题3：团队协作分析
某公司的订单系统需要调用库存系统检查商品库存，目前有两种方案：

**方案A**：订单团队和库存团队共同设计API接口，库存团队会根据订单团队的需求调整接口设计。

**方案B**：库存团队提供标准的库存查询API，订单团队直接调用，不对API设计产生影响。

这两种方案分别对应什么集成模式？各有什么优缺点？

### 答案与解析

**检测题1答案**：
- **场景A**：防腐层（ACL） - 保护新系统不被旧系统的糟糕设计污染
- **场景B**：合作关系（Partnership） - 两个团队需要紧密协作，共同负责业务目标
- **场景C**：开放主机服务（OHS） - 一对多的服务提供，需要标准化接口

**检测题2答案**：
```
[用户管理] --OHS--> [学习进度]
[用户管理] --OHS--> [支付]
[课程管理] --OHS--> [学习进度]
[课程管理] --CS--> [支付]
[学习进度] --PL--> [课程管理] (学习事件)
[支付] --P--> [第三方支付]
[直播] --CF--> [第三方视频服务]
```

**检测题3答案**：
- **方案A**：客户-供应商模式 - 下游（订单）可以影响上游（库存）的接口设计
- **方案B**：遵奉者模式 - 下游（订单）完全适应上游（库存）的接口

**优缺点对比**：
- 方案A：接口更贴合订单需求，但需要更多协调成本
- 方案B：实现简单，但可能需要额外的适配工作

---

## 🎯 章节总结

**上下文映射的核心价值**：
- **可视化系统架构**：清晰地展现系统间的关系
- **指导团队协作**：明确团队间的工作模式
- **支持架构演进**：为系统演进提供决策依据
- **降低集成成本**：选择合适的集成模式

**集成模式选择指南**：
- **Partnership**：功能紧密相关，团队愿意协作
- **Shared Kernel**：有大量共同概念，变化频率低
- **Customer-Supplier**：明确的服务关系，下游有影响力
- **Conformist**：与强势外部系统集成
- **Anti-Corruption Layer**：保护领域模型的纯净性
- **Open Host Service**：一对多的服务提供
- **Published Language**：标准化的数据交换

**实践建议**：
1. **从组织结构出发**：技术架构要反映组织现实
2. **渐进式演进**：不要试图一步到位设计完美的映射
3. **持续维护**：定期审查和更新映射关系
4. **文档化**：保持映射图和实际实现的一致性

掌握了上下文映射，你就拥有了设计大型分布式系统的全局视野。下一章，我们将学习如何通过子域分类来进行战略性的资源投入决策。