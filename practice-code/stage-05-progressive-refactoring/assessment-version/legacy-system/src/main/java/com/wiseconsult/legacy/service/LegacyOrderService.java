package com.wiseconsult.legacy.service;

import com.wiseconsult.legacy.dto.CreateOrderRequest;
import com.wiseconsult.legacy.dto.CreateOrderResponse;
import com.wiseconsult.legacy.entity.Order;
import com.wiseconsult.legacy.entity.OrderItem;
import com.wiseconsult.legacy.entity.Product;
import com.wiseconsult.legacy.util.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 遗留系统订单服务 - 典型的"神类"演示
 * 
 * 这个类集中展示了遗留系统中最典型的问题：
 * 1. 神类问题：承担了过多的职责
 * 2. 事务脚本模式：所有业务逻辑都在Service方法中
 * 3. 贫血模型：实体只是数据容器，没有业务行为
 * 4. 硬编码：业务规则直接写在代码中，难以维护
 * 5. 紧耦合：各个功能模块之间存在直接依赖
 * 
 * 设计问题分析：
 * - 单一职责原则违反：订单创建、支付、库存、通知等都在一个类中
 * - 开闭原则违反：新增业务规则需要修改现有代码
 * - 依赖倒置原则违反：依赖具体实现而不是抽象
 * - 缺乏封装：业务逻辑暴露在Service层，实体类缺乏行为
 * 
 * 为了教学目的，这里使用模拟的数据存储，
 * 在真实环境中会使用数据库和各种外部服务。
 */
@Service
@Transactional
public class LegacyOrderService {
    
    private static final Logger log = LoggerFactory.getLogger(LegacyOrderService.class);
    
    // ============================================
    // 模拟数据存储 - 实际环境中会是数据库操作
    // ============================================
    
    // 模拟产品库存数据
    private static final Map<String, Integer> PRODUCT_INVENTORY = new HashMap<>();
    // 模拟产品价格数据
    private static final Map<String, BigDecimal> PRODUCT_PRICES = new HashMap<>();
    // 模拟产品信息
    private static final Map<String, Product> PRODUCTS = new HashMap<>();
    // 模拟用户VIP状态
    private static final Map<String, Boolean> USER_VIP_STATUS = new HashMap<>();
    // 模拟订单存储
    private static final Map<String, Order> ORDERS = new HashMap<>();
    
    // 静态初始化一些测试数据
    static {
        // 初始化产品数据
        PRODUCTS.put("PROD001", createProduct("PROD001", "智能手机", new BigDecimal("2999.00")));
        PRODUCTS.put("PROD002", createProduct("PROD002", "笔记本电脑", new BigDecimal("5999.00")));
        PRODUCTS.put("PROD003", createProduct("PROD003", "蓝牙耳机", new BigDecimal("199.00")));
        
        // 初始化库存
        PRODUCT_INVENTORY.put("PROD001", 100);
        PRODUCT_INVENTORY.put("PROD002", 50);
        PRODUCT_INVENTORY.put("PROD003", 200);
        
        // 初始化价格
        PRODUCT_PRICES.put("PROD001", new BigDecimal("2999.00"));
        PRODUCT_PRICES.put("PROD002", new BigDecimal("5999.00"));
        PRODUCT_PRICES.put("PROD003", new BigDecimal("199.00"));
        
        // 模拟用户VIP状态
        USER_VIP_STATUS.put("USER001", true);
        USER_VIP_STATUS.put("USER002", false);
    }
    
    private static Product createProduct(String id, String name, BigDecimal price) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setStatus(1); // 上架状态
        product.setCreatedAt(LocalDateTime.now());
        return product;
    }
    
    /**
     * 创建订单 - 典型的"神方法"
     * 
     * 这个方法集中展示了遗留系统的所有问题：
     * - 方法过长：包含了太多的业务逻辑
     * - 职责过多：验证、计算、调用外部服务、数据持久化
     * - 业务逻辑硬编码：价格计算、折扣规则都写死在代码中
     * - 异常处理简单粗暴：统一返回系统错误
     * - 难以测试：依赖外部服务，难以进行单元测试
     * 
     * @param request 创建订单请求
     * @return 创建订单响应
     */
    public Result<CreateOrderResponse> createOrder(CreateOrderRequest request) {
        log.info("开始创建订单，用户ID：{}", request.getUserId());
        
        try {
            // ====================================================
            // 第1步：基础验证 - 大量的参数检查
            // ====================================================
            
            if (request.getUserId() == null || request.getUserId().trim().isEmpty()) {
                return Result.error("用户ID不能为空");
            }
            
            if (request.getItems() == null || request.getItems().isEmpty()) {
                return Result.error("订单项不能为空");
            }
            
            if (request.getItems().size() > 20) {
                return Result.error("单次订单商品种类不能超过20种");
            }
            
            if (request.getShippingAddress() == null || request.getShippingAddress().trim().length() < 10) {
                return Result.error("请提供详细的收货地址");
            }
            
            // 检查用户状态 - 模拟用户服务调用
            if (!isValidUser(request.getUserId())) {
                return Result.error("用户状态异常，无法创建订单");
            }
            
            // ====================================================
            // 第2步：产品验证和价格计算 - 复杂的业务逻辑
            // ====================================================
            
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<OrderItem> orderItems = new ArrayList<>();
            
            for (CreateOrderRequest.Item requestItem : request.getItems()) {
                // 产品存在性验证
                Product product = PRODUCTS.get(requestItem.getProductId());
                if (product == null) {
                    return Result.error("产品不存在：" + requestItem.getProductId());
                }
                
                // 产品状态检查
                if (!product.isAvailable()) {
                    return Result.error("产品已下架：" + product.getName());
                }
                
                // 数量验证
                if (requestItem.getQuantity() <= 0) {
                    return Result.error("商品数量必须大于0：" + product.getName());
                }
                
                if (requestItem.getQuantity() > 99) {
                    return Result.error("单个商品数量不能超过99：" + product.getName());
                }
                
                // 库存检查 - 简单的库存验证，没有考虑并发
                Integer availableStock = PRODUCT_INVENTORY.get(requestItem.getProductId());
                if (availableStock == null || availableStock < requestItem.getQuantity()) {
                    return Result.error("库存不足：" + product.getName() + 
                                      "，剩余库存：" + (availableStock != null ? availableStock : 0));
                }
                
                // ====================================================
                // 价格计算 - 硬编码的业务规则
                // ====================================================
                
                BigDecimal unitPrice = product.getPrice();
                
                // VIP用户折扣 - 硬编码的折扣规则
                Boolean isVip = USER_VIP_STATUS.get(request.getUserId());
                if (Boolean.TRUE.equals(isVip)) {
                    unitPrice = unitPrice.multiply(new BigDecimal("0.9")); // VIP 9折
                }
                
                // 批量采购折扣 - 硬编码的数量阶梯
                if (requestItem.getQuantity() >= 5) {
                    unitPrice = unitPrice.multiply(new BigDecimal("0.95")); // 5个以上95折
                }
                
                if (requestItem.getQuantity() >= 10) {
                    unitPrice = unitPrice.multiply(new BigDecimal("0.9")); // 10个以上9折
                }
                
                // 特殊商品额外折扣 - 硬编码的商品规则
                if ("PROD003".equals(requestItem.getProductId())) {
                    unitPrice = unitPrice.multiply(new BigDecimal("0.8")); // 蓝牙耳机特价8折
                }
                
                // 计算订单项总价
                BigDecimal itemTotalPrice = unitPrice.multiply(BigDecimal.valueOf(requestItem.getQuantity()));
                totalAmount = totalAmount.add(itemTotalPrice);
                
                // 创建订单项
                OrderItem orderItem = new OrderItem();
                orderItem.setProductId(requestItem.getProductId());
                orderItem.setProductName(product.getName());
                orderItem.setQuantity(requestItem.getQuantity());
                orderItem.setUnitPrice(unitPrice);
                orderItem.setTotalPrice(itemTotalPrice);
                
                orderItems.add(orderItem);
                
                // 扣减库存 - 简单的库存扣减，存在并发问题
                PRODUCT_INVENTORY.put(requestItem.getProductId(), availableStock - requestItem.getQuantity());
            }
            
            // ====================================================
            // 第3步：运费计算 - 又一段复杂的业务逻辑
            // ====================================================
            
            BigDecimal shippingFee = calculateShippingFee(totalAmount, request.getShippingAddress(), request.getUserId());
            totalAmount = totalAmount.add(shippingFee);
            
            // ====================================================
            // 第4步：优惠券处理 - 可选的业务逻辑
            // ====================================================
            
            BigDecimal discountAmount = BigDecimal.ZERO;
            if (request.getCouponCode() != null && !request.getCouponCode().trim().isEmpty()) {
                discountAmount = applyCoupon(request.getCouponCode(), request.getUserId(), totalAmount);
                if (discountAmount.compareTo(BigDecimal.ZERO) > 0) {
                    totalAmount = totalAmount.subtract(discountAmount);
                }
            }
            
            // ====================================================
            // 第5步：订单创建和持久化
            // ====================================================
            
            // 生成订单ID - 简单的ID生成策略
            String orderId = generateOrderId();
            
            Order order = new Order();
            order.setId(orderId);
            order.setUserId(request.getUserId());
            order.setTotalAmount(totalAmount);
            order.setStatus(1); // 待支付状态 - 硬编码的状态值
            order.setShippingAddress(request.getShippingAddress());
            order.setCreatedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            
            // 设置订单项关联
            for (OrderItem item : orderItems) {
                item.setOrder(order);
            }
            order.setItems(orderItems);
            
            // 保存订单 - 模拟数据库保存
            ORDERS.put(orderId, order);
            
            // ====================================================
            // 第6步：后置处理 - 各种异步调用
            // ====================================================
            
            try {
                // 发送订单创建通知 - 模拟异步调用
                sendOrderNotification(orderId, request.getUserId());
                
                // 更新用户统计信息 - 模拟统计服务调用
                updateUserStatistics(request.getUserId(), totalAmount);
                
                // 触发库存预警检查 - 模拟库存服务调用
                checkInventoryAlert();
                
                // 记录操作日志 - 模拟日志服务
                logOrderCreation(orderId, request.getUserId(), totalAmount);
                
            } catch (Exception e) {
                // 后置处理失败不影响主流程，但会记录错误
                log.warn("订单后置处理失败，订单ID：{}，错误：{}", orderId, e.getMessage());
            }
            
            // ====================================================
            // 第7步：构建响应结果
            // ====================================================
            
            CreateOrderResponse response = new CreateOrderResponse();
            response.setOrderId(orderId);
            response.setTotalAmount(totalAmount);
            response.setStatus("PENDING"); // 待支付
            response.setCreatedAt(LocalDateTime.now());
            response.setEstimatedDeliveryDate(calculateDeliveryDate(request.getShippingAddress()));
            response.setMessage("订单创建成功，请尽快支付");
            
            log.info("订单创建成功，订单ID：{}，总金额：{}", orderId, totalAmount);
            return Result.success(response);
            
        } catch (Exception e) {
            // 统一的异常处理 - 简单粗暴的错误处理
            log.error("创建订单失败，用户ID：" + request.getUserId(), e);
            
            // 发生异常时需要回滚库存 - 但这里的实现是不完整的
            rollbackInventoryOnError(request);
            
            return Result.error("创建订单失败，请稍后重试");
        }
    }
    
    /**
     * 计算运费 - 复杂的运费计算逻辑
     * 
     * 这个方法展示了遗留系统中业务规则硬编码的问题：
     * - 地址解析逻辑复杂
     * - 运费规则写死在代码中
     * - 难以扩展和维护
     * 
     * @param orderAmount 订单金额
     * @param shippingAddress 收货地址
     * @param userId 用户ID
     * @return 运费
     */
    private BigDecimal calculateShippingFee(BigDecimal orderAmount, String shippingAddress, String userId) {
        // 满99包邮
        if (orderAmount.compareTo(new BigDecimal("99")) >= 0) {
            return BigDecimal.ZERO;
        }
        
        // VIP用户免运费
        if (Boolean.TRUE.equals(USER_VIP_STATUS.get(userId))) {
            return BigDecimal.ZERO;
        }
        
        // 基础运费
        BigDecimal shippingFee = new BigDecimal("10.00");
        
        // 偏远地区额外收费 - 硬编码的地址规则
        if (isRemoteArea(shippingAddress)) {
            shippingFee = shippingFee.add(new BigDecimal("20.00"));
        }
        
        // 重点城市快递费优惠
        if (isMajorCity(shippingAddress)) {
            shippingFee = shippingFee.multiply(new BigDecimal("0.8"));
        }
        
        return shippingFee;
    }
    
    /**
     * 应用优惠券 - 简化的优惠券逻辑
     * 
     * @param couponCode 优惠券代码
     * @param userId 用户ID
     * @param orderAmount 订单金额
     * @return 折扣金额
     */
    private BigDecimal applyCoupon(String couponCode, String userId, BigDecimal orderAmount) {
        // 简化的优惠券验证和计算
        if ("SAVE20".equals(couponCode) && orderAmount.compareTo(new BigDecimal("100")) >= 0) {
            return new BigDecimal("20.00"); // 满100减20
        }
        
        if ("VIP50".equals(couponCode) && Boolean.TRUE.equals(USER_VIP_STATUS.get(userId))) {
            return new BigDecimal("50.00"); // VIP专享券
        }
        
        return BigDecimal.ZERO; // 无效优惠券
    }
    
    /**
     * 生成订单ID - 简单的ID生成策略
     */
    private String generateOrderId() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
    
    /**
     * 计算预计送达时间
     */
    private LocalDateTime calculateDeliveryDate(String shippingAddress) {
        LocalDateTime baseDate = LocalDateTime.now().plusDays(3);
        
        if (isRemoteArea(shippingAddress)) {
            baseDate = baseDate.plusDays(2); // 偏远地区多2天
        }
        
        return baseDate;
    }
    
    // ============================================
    // 各种工具方法 - 都是简化的业务逻辑
    // ============================================
    
    private boolean isValidUser(String userId) {
        // 简单的用户验证 - 实际会调用用户服务
        return userId != null && userId.startsWith("USER");
    }
    
    private boolean isRemoteArea(String address) {
        // 简化的偏远地区判断
        return address.contains("西藏") || address.contains("新疆") || address.contains("内蒙古");
    }
    
    private boolean isMajorCity(String address) {
        // 简化的重点城市判断
        return address.contains("北京") || address.contains("上海") || address.contains("深圳") || address.contains("广州");
    }
    
    private void sendOrderNotification(String orderId, String userId) {
        // 模拟发送通知
        log.info("发送订单通知，订单ID：{}，用户ID：{}", orderId, userId);
    }
    
    private void updateUserStatistics(String userId, BigDecimal amount) {
        // 模拟更新用户统计
        log.info("更新用户统计，用户ID：{}，订单金额：{}", userId, amount);
    }
    
    private void checkInventoryAlert() {
        // 模拟库存预警检查
        PRODUCT_INVENTORY.forEach((productId, stock) -> {
            if (stock < 10) {
                log.warn("商品库存不足预警，商品ID：{}，剩余库存：{}", productId, stock);
            }
        });
    }
    
    private void logOrderCreation(String orderId, String userId, BigDecimal amount) {
        // 模拟记录操作日志
        log.info("记录订单创建日志，订单ID：{}，用户ID：{}，金额：{}", orderId, userId, amount);
    }
    
    private void rollbackInventoryOnError(CreateOrderRequest request) {
        // 简化的库存回滚逻辑 - 实际实现会更复杂
        log.warn("订单创建失败，执行库存回滚，用户ID：{}", request.getUserId());
        // 注意：这里的回滚逻辑是不完整的，只是为了演示
    }
    
    /**
     * 获取订单详情 - 查询方法也可能很复杂
     * 
     * @param orderId 订单ID
     * @return 订单信息
     */
    public Result<Order> getOrderById(String orderId) {
        try {
            Order order = ORDERS.get(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            return Result.success(order);
            
        } catch (Exception e) {
            log.error("查询订单失败，订单ID：" + orderId, e);
            return Result.error("查询订单失败");
        }
    }
    
    /**
     * 支付确认 - 又一个复杂的业务流程
     * 
     * @param orderId 订单ID
     * @param paymentAmount 支付金额
     * @return 处理结果
     */
    public Result<String> confirmPayment(String orderId, BigDecimal paymentAmount) {
        try {
            Order order = ORDERS.get(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            if (!order.getStatus().equals(1)) {
                return Result.error("订单状态不正确");
            }
            
            if (paymentAmount.compareTo(order.getTotalAmount()) != 0) {
                return Result.error("支付金额与订单金额不符");
            }
            
            // 更新订单状态
            order.setStatus(2); // 已支付
            order.setPaidAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            
            log.info("订单支付确认成功，订单ID：{}", orderId);
            return Result.success("支付确认成功");
            
        } catch (Exception e) {
            log.error("确认支付失败，订单ID：" + orderId, e);
            return Result.error("支付确认失败");
        }
    }
}