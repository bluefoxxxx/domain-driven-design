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
import java.util.List;
import java.util.UUID;

/**
 * 订单服务 - 典型的遗留系统"神类"
 * 
 * 这个类展示了遗留系统中最常见的问题：
 * 1. 神类问题：承担过多职责，单个类代码行数过千
 * 2. 事务脚本模式：所有业务逻辑都写在Service方法中
 * 3. 紧耦合：直接依赖多个Mapper/DAO，难以测试和维护
 * 4. 重复代码：大量重复的验证逻辑和数据访问代码
 * 5. 复杂方法：单个方法承担多个职责，难以理解和维护
 * 6. 缺乏抽象：没有领域概念的抽象，直接操作数据库字段
 * 
 * 在小型项目中，这种设计可能还能工作，但随着业务复杂度增长，
 * 会产生严重的维护问题：
 * - 修改一个小功能需要理解整个大方法
 * - 新增业务规则需要在多处修改
 * - 测试困难，难以进行单元测试
 * - 代码重复，维护成本高
 * - 并发问题，事务边界不清晰
 */
@Service
@Transactional
public class OrderService {
    
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    
    // ============================================
    // 依赖注入 - 过多的依赖暗示职责过多
    // ============================================
    
    // 模拟的依赖服务 - 在实际代码中会通过@Autowired注入
    // 这里为了教学演示，使用简化的模拟实现
    
    /**
     * 创建订单 - 典型的"神方法"
     * 
     * 这个方法展示了遗留系统中最常见的问题：
     * - 方法过长（100+行代码）
     * - 职责过多（验证、计算、调用外部服务、持久化）
     * - 业务逻辑复杂且难以理解
     * - 异常处理混乱
     * - 难以单元测试
     * 
     * @param request 创建订单请求
     * @return 创建结果
     */
    public Result<CreateOrderResponse> createOrder(CreateOrderRequest request) {
        try {
            // ========================================
            // 第1步：用户验证 - 应该属于用户领域
            // ========================================
            
            if (request.getUserId() == null || request.getUserId().trim().isEmpty()) {
                return Result.error("用户ID不能为空");
            }
            
            // 调用另一个Service进行用户验证
            var user = userService.getUserById(request.getUserId());
            if (user == null) {
                return Result.error("用户不存在：" + request.getUserId());
            }
            
            if (!user.isActive()) {
                return Result.error("用户已被禁用：" + user.getName());
            }
            
            // 检查用户信用状态 - 业务规则分散
            if (user.getCreditScore() < 60) {
                return Result.error("用户信用评分过低，无法创建订单");
            }
            
            // ========================================
            // 第2步：订单基本信息验证
            // ========================================
            
            if (request.getItems() == null || request.getItems().isEmpty()) {
                return Result.error("订单项不能为空");
            }
            
            if (request.getItems().size() > 50) {
                return Result.error("单次订单商品数量不能超过50个");
            }
            
            if (request.getShippingAddress() == null || 
                request.getShippingAddress().trim().isEmpty()) {
                return Result.error("收货地址不能为空");
            }
            
            // ========================================
            // 第3步：产品验证和价格计算 - 复杂的业务逻辑
            // ========================================
            
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<OrderItem> orderItems = new ArrayList<>();
            
            for (CreateOrderRequest.Item requestItem : request.getItems()) {
                // 产品存在性验证
                Product product = productMapper.selectById(requestItem.getProductId());
                if (product == null) {
                    return Result.error("产品不存在：" + requestItem.getProductId());
                }
                
                // 产品状态验证
                if (!product.isAvailable()) {
                    return Result.error("产品已下架：" + product.getName());
                }
                
                // 数量验证
                if (requestItem.getQuantity() <= 0) {
                    return Result.error("商品数量必须大于0：" + product.getName());
                }
                
                if (requestItem.getQuantity() > 999) {
                    return Result.error("单个商品数量不能超过999：" + product.getName());
                }
                
                // ========================================
                // 库存检查 - 可能产生并发问题
                // ========================================
                
                Inventory inventory = inventoryMapper.selectByProductId(requestItem.getProductId());
                if (inventory == null) {
                    return Result.error("产品库存信息不存在：" + product.getName());
                }
                
                if (inventory.getAvailableStock() < requestItem.getQuantity()) {
                    return Result.error("库存不足：" + product.getName() + 
                                      "，可用库存：" + inventory.getAvailableStock());
                }
                
                // 检查预留库存
                if (inventory.getTotalStock() - inventory.getReservedStock() < requestItem.getQuantity()) {
                    return Result.error("库存预留冲突：" + product.getName());
                }
                
                // ========================================
                // 价格计算 - 复杂的定价逻辑
                // ========================================
                
                BigDecimal unitPrice = product.getPrice();
                
                // VIP用户折扣 - 硬编码的业务规则
                if (user.isVip()) {
                    unitPrice = unitPrice.multiply(new BigDecimal("0.9")); // 9折
                }
                
                // 批量采购折扣
                if (requestItem.getQuantity() >= 10) {
                    unitPrice = unitPrice.multiply(new BigDecimal("0.95")); // 95折
                }
                
                // 节日促销折扣 - 硬编码的时间判断
                LocalDateTime now = LocalDateTime.now();
                if (now.getMonthValue() == 12 && now.getDayOfMonth() >= 20) {
                    unitPrice = unitPrice.multiply(new BigDecimal("0.8")); // 圣诞促销8折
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
                
                // ========================================
                // 库存预留 - 可能的并发问题
                // ========================================
                
                // 简单的库存扣减，没有考虑并发和回滚
                inventory.setReservedStock(inventory.getReservedStock() + requestItem.getQuantity());
                inventoryMapper.updateById(inventory);
            }
            
            // ========================================
            // 第4步：运费计算 - 又一个复杂逻辑
            // ========================================
            
            BigDecimal shippingFee = calculateShippingFee(totalAmount, request.getShippingAddress(), user);
            totalAmount = totalAmount.add(shippingFee);
            
            // ========================================
            // 第5步：优惠券处理 - 分散的业务逻辑
            // ========================================
            
            if (request.getCouponCode() != null && !request.getCouponCode().trim().isEmpty()) {
                Result<BigDecimal> discountResult = applyCoupon(request.getCouponCode(), user.getId(), totalAmount);
                if (discountResult.isSuccess()) {
                    totalAmount = totalAmount.subtract(discountResult.getData());
                } else {
                    // 优惠券使用失败，是否要中断订单创建？
                    // 这里的业务逻辑不清晰
                    return Result.error("优惠券使用失败：" + discountResult.getMessage());
                }
            }
            
            // ========================================
            // 第6步：订单创建和持久化
            // ========================================
            
            // 生成订单ID - 简单的UUID生成
            String orderId = "ORD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
            
            Order order = new Order();
            order.setId(orderId);
            order.setUserId(request.getUserId());
            order.setTotalAmount(totalAmount);
            order.setStatus(1); // 待支付状态 - 硬编码
            order.setShippingAddress(request.getShippingAddress());
            order.setCreatedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            
            // 保存订单主记录
            orderMapper.insert(order);
            
            // 批量保存订单项
            for (OrderItem item : orderItems) {
                item.setOrder(order);
                orderMapper.insertOrderItem(item);
            }
            
            // ========================================
            // 第7步：异步处理和通知 - 同步调用异步服务
            // ========================================
            
            try {
                // 发送订单创建通知
                notificationService.sendOrderCreatedNotification(orderId, user.getEmail());
                
                // 触发库存管理事件
                inventoryService.handleOrderCreated(orderId, orderItems);
                
                // 预处理支付流程
                paymentService.preparePayment(orderId, totalAmount, user.getId());
                
            } catch (Exception e) {
                // 异步处理失败是否要回滚整个事务？
                // 业务规则不清晰，异常处理混乱
                log.warn("订单后置处理失败，订单ID：" + orderId, e);
                // 继续执行，不影响订单创建
            }
            
            // ========================================
            // 第8步：返回结果
            // ========================================
            
            CreateOrderResponse response = new CreateOrderResponse();
            response.setOrderId(orderId);
            response.setTotalAmount(totalAmount);
            response.setStatus("PENDING");
            response.setEstimatedDeliveryDate(calculateEstimatedDeliveryDate(request.getShippingAddress()));
            
            return Result.success(response);
            
        } catch (Exception e) {
            // 简单粗暴的异常处理
            log.error("创建订单失败", e);
            return Result.error("系统错误，请稍后重试");
        }
    }
    
    /**
     * 计算运费 - 又一个复杂的方法
     * 
     * 这个方法展示了业务逻辑分散的问题：
     * - 运费计算规则硬编码在代码中
     * - 地址解析逻辑复杂
     * - 没有抽象的运费计算策略
     * 
     * @param orderAmount 订单金额
     * @param shippingAddress 收货地址
     * @param user 用户信息
     * @return 运费
     */
    private BigDecimal calculateShippingFee(BigDecimal orderAmount, String shippingAddress, User user) {
        // 满减包邮
        if (orderAmount.compareTo(new BigDecimal("99")) >= 0) {
            return BigDecimal.ZERO;
        }
        
        // VIP免运费
        if (user.isVip()) {
            return BigDecimal.ZERO;
        }
        
        // 基础运费
        BigDecimal baseFee = new BigDecimal("10.00");
        
        // 按地址计算额外运费 - 硬编码的地址规则
        if (shippingAddress.contains("西藏") || shippingAddress.contains("新疆")) {
            baseFee = baseFee.add(new BigDecimal("20.00"));
        } else if (shippingAddress.contains("内蒙古") || shippingAddress.contains("青海")) {
            baseFee = baseFee.add(new BigDecimal("15.00"));
        }
        
        return baseFee;
    }
    
    /**
     * 应用优惠券 - 复杂的优惠券逻辑
     * 
     * 这种方法在遗留系统中很常见：
     * - 业务逻辑复杂且难以理解
     * - 硬编码的业务规则
     * - 缺乏策略模式的抽象
     * 
     * @param couponCode 优惠券代码
     * @param userId 用户ID
     * @param orderAmount 订单金额
     * @return 折扣金额
     */
    private Result<BigDecimal> applyCoupon(String couponCode, String userId, BigDecimal orderAmount) {
        // 查询优惠券信息 - 又是一次数据库调用
        Coupon coupon = couponMapper.selectByCode(couponCode);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        
        // 优惠券状态验证
        if (coupon.getStatus() != 1) {
            return Result.error("优惠券已失效");
        }
        
        // 时间有效性检查
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            return Result.error("优惠券不在有效期内");
        }
        
        // 使用次数检查
        if (coupon.getUsedCount() >= coupon.getTotalCount()) {
            return Result.error("优惠券已被抢完");
        }
        
        // 用户使用限制检查
        int userUsedCount = couponUserMapper.countByUserAndCoupon(userId, coupon.getId());
        if (userUsedCount >= coupon.getUserLimit()) {
            return Result.error("已达到优惠券使用上限");
        }
        
        // 最低消费金额检查
        if (orderAmount.compareTo(coupon.getMinAmount()) < 0) {
            return Result.error("未达到优惠券最低消费金额：" + coupon.getMinAmount());
        }
        
        // 计算折扣金额 - 硬编码的计算逻辑
        BigDecimal discountAmount;
        if (coupon.getType() == 1) { // 满减券
            discountAmount = coupon.getDiscountAmount();
        } else if (coupon.getType() == 2) { // 折扣券
            discountAmount = orderAmount.multiply(BigDecimal.ONE.subtract(coupon.getDiscountRate()));
        } else {
            return Result.error("不支持的优惠券类型");
        }
        
        // 最大折扣限制
        if (coupon.getMaxDiscount() != null && discountAmount.compareTo(coupon.getMaxDiscount()) > 0) {
            discountAmount = coupon.getMaxDiscount();
        }
        
        // 更新优惠券使用记录 - 又是数据库操作
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponMapper.updateById(coupon);
        
        // 记录用户使用记录
        CouponUser couponUser = new CouponUser();
        couponUser.setUserId(userId);
        couponUser.setCouponId(coupon.getId());
        couponUser.setUsedAt(LocalDateTime.now());
        couponUserMapper.insert(couponUser);
        
        return Result.success(discountAmount);
    }
    
    /**
     * 计算预计送达时间 - 简化的逻辑
     * 
     * 这种方法展示了业务逻辑简化但不够健壮的问题
     * 
     * @param shippingAddress 收货地址
     * @return 预计送达日期
     */
    private LocalDateTime calculateEstimatedDeliveryDate(String shippingAddress) {
        LocalDateTime baseDate = LocalDateTime.now().plusDays(3); // 默认3天
        
        // 偏远地区延长配送时间 - 硬编码规则
        if (shippingAddress.contains("西藏") || shippingAddress.contains("新疆")) {
            baseDate = baseDate.plusDays(4); // 额外4天
        } else if (shippingAddress.contains("内蒙古") || shippingAddress.contains("青海")) {
            baseDate = baseDate.plusDays(2); // 额外2天
        }
        
        return baseDate;
    }
    
    // ============================================
    // 更多的"神方法" - 每个都很复杂
    // ============================================
    
    /**
     * 确认支付 - 又一个复杂的业务流程
     * 
     * 这个方法展示了状态管理的复杂性和异常处理的混乱
     * 
     * @param orderId 订单ID
     * @param paymentId 支付ID
     * @param paidAmount 支付金额
     * @return 处理结果
     */
    public Result<String> confirmPayment(String orderId, String paymentId, BigDecimal paidAmount) {
        try {
            // 查询订单
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            // 状态检查
            if (!order.getStatus().equals(1)) {
                return Result.error("订单状态不正确，当前状态：" + order.getStatus());
            }
            
            // 金额验证
            if (paidAmount.compareTo(order.getTotalAmount()) != 0) {
                return Result.error("支付金额与订单金额不符");
            }
            
            // 更新订单状态
            order.setStatus(2); // 已支付
            order.setPaidAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            orderMapper.updateById(order);
            
            // 库存确认 - 将预留库存转为已售库存
            List<OrderItem> items = orderMapper.selectItemsByOrderId(orderId);
            for (OrderItem item : items) {
                Inventory inventory = inventoryMapper.selectByProductId(item.getProductId());
                inventory.setReservedStock(inventory.getReservedStock() - item.getQuantity());
                inventory.setSoldStock(inventory.getSoldStock() + item.getQuantity());
                inventoryMapper.updateById(inventory);
            }
            
            // 异步处理
            try {
                // 发送支付成功通知
                notificationService.sendPaymentConfirmedNotification(orderId);
                
                // 触发发货流程
                logisticsService.initiateShipment(orderId);
                
                // 更新用户统计
                userService.updateOrderStatistics(order.getUserId());
                
            } catch (Exception e) {
                log.warn("订单支付后置处理失败，订单ID：" + orderId, e);
                // 继续执行，不影响主流程
            }
            
            return Result.success("支付确认成功");
            
        } catch (Exception e) {
            log.error("确认支付失败，订单ID：" + orderId, e);
            return Result.error("支付确认失败，请联系客服");
        }
    }
    
    /**
     * 取消订单 - 复杂的取消逻辑和回滚操作
     * 
     * 这个方法展示了遗留系统中复杂的业务流程处理：
     * - 状态检查和转换
     * - 库存回滚
     * - 支付退款
     * - 各种异常情况处理
     * 
     * @param orderId 订单ID
     * @param cancelReason 取消原因
     * @return 处理结果
     */
    public Result<String> cancelOrder(String orderId, String cancelReason) {
        try {
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            // 业务规则：只有待支付和已支付的订单可以取消
            if (order.getStatus() != 1 && order.getStatus() != 2) {
                return Result.error("当前订单状态不允许取消：" + order.getStatus());
            }
            
            // 已支付订单的退款处理
            if (order.getStatus() == 2) {
                // 调用支付服务退款
                Result<String> refundResult = paymentService.refund(order.getId(), order.getTotalAmount());
                if (!refundResult.isSuccess()) {
                    return Result.error("退款失败：" + refundResult.getMessage());
                }
            }
            
            // 库存回滚
            List<OrderItem> items = orderMapper.selectItemsByOrderId(orderId);
            for (OrderItem item : items) {
                Inventory inventory = inventoryMapper.selectByProductId(item.getProductId());
                
                if (order.getStatus() == 1) {
                    // 待支付订单：回滚预留库存
                    inventory.setReservedStock(inventory.getReservedStock() - item.getQuantity());
                } else if (order.getStatus() == 2) {
                    // 已支付订单：回滚已售库存
                    inventory.setSoldStock(inventory.getSoldStock() - item.getQuantity());
                }
                
                inventoryMapper.updateById(inventory);
            }
            
            // 更新订单状态
            order.setStatus(5); // 已取消
            order.setUpdatedAt(LocalDateTime.now());
            orderMapper.updateById(order);
            
            // 记录取消原因 - 简单的日志记录
            orderMapper.insertCancelRecord(orderId, cancelReason, LocalDateTime.now());
            
            // 异步通知
            try {
                notificationService.sendOrderCancelledNotification(orderId);
            } catch (Exception e) {
                log.warn("发送订单取消通知失败", e);
            }
            
            return Result.success("订单取消成功");
            
        } catch (Exception e) {
            log.error("取消订单失败，订单ID：" + orderId, e);
            return Result.error("取消订单失败，请联系客服");
        }
    }
    
    // ... 更多类似的复杂方法
    
    /**
     * 查询订单详情 - 相对简单的查询方法
     * 
     * 即使是查询方法，在遗留系统中也可能变得复杂
     */
    public Result<OrderDTO> getOrderDetail(String orderId, String userId) {
        try {
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            // 权限检查 - 简单的用户匹配
            if (!order.getUserId().equals(userId)) {
                return Result.error("无权限查看此订单");
            }
            
            // 查询订单项
            List<OrderItem> items = orderMapper.selectItemsByOrderId(orderId);
            
            // 数据转换 - 手工映射，容易出错
            OrderDTO orderDTO = new OrderDTO();
            orderDTO.setId(order.getId());
            orderDTO.setUserId(order.getUserId());
            orderDTO.setTotalAmount(order.getTotalAmount());
            orderDTO.setStatus(order.getStatus());
            orderDTO.setStatusDescription(getStatusDescription(order.getStatus()));
            orderDTO.setShippingAddress(order.getShippingAddress());
            orderDTO.setCreatedAt(order.getCreatedAt());
            orderDTO.setPaidAt(order.getPaidAt());
            orderDTO.setShippedAt(order.getShippedAt());
            
            // 转换订单项
            List<OrderDTO.OrderItemDTO> itemDTOs = new ArrayList<>();
            for (OrderItem item : items) {
                OrderDTO.OrderItemDTO itemDTO = new OrderDTO.OrderItemDTO();
                itemDTO.setProductId(item.getProductId());
                itemDTO.setProductName(item.getProductName());
                itemDTO.setQuantity(item.getQuantity());
                itemDTO.setUnitPrice(item.getUnitPrice());
                itemDTO.setTotalPrice(item.getTotalPrice());
                itemDTOs.add(itemDTO);
            }
            orderDTO.setItems(itemDTOs);
            
            return Result.success(orderDTO);
            
        } catch (Exception e) {
            log.error("查询订单详情失败，订单ID：" + orderId, e);
            return Result.error("查询失败，请稍后重试");
        }
    }
    
    /**
     * 获取状态描述 - 硬编码的状态映射
     * 
     * 这种方法在遗留系统中很常见，缺乏可维护性
     */
    private String getStatusDescription(Integer status) {
        if (status == null) return "未知状态";
        
        return switch (status) {
            case 1 -> "待支付";
            case 2 -> "已支付";
            case 3 -> "已发货";
            case 4 -> "已完成";
            case 5 -> "已取消";
            case 6 -> "已退款";
            default -> "未知状态";
        };
    }
}