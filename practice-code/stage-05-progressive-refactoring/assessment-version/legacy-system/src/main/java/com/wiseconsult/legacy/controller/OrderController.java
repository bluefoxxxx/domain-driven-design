package com.wiseconsult.legacy.controller;

import com.wiseconsult.legacy.dto.CreateOrderRequest;
import com.wiseconsult.legacy.dto.CreateOrderResponse;
import com.wiseconsult.legacy.entity.Order;
import com.wiseconsult.legacy.service.LegacyOrderService;
import com.wiseconsult.legacy.util.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;

/**
 * 订单控制器 - 遗留系统的典型Controller设计
 * 
 * 遗留系统Controller层的典型特点：
 * 1. 薄薄的一层：主要负责HTTP请求处理和响应转换
 * 2. 参数验证：使用Bean Validation进行基础参数验证
 * 3. 异常统一处理：通过@ExceptionHandler或全局异常处理
 * 4. 直接依赖Service：简单的调用转发模式
 * 5. HTTP状态码映射：将业务结果映射为HTTP状态码
 * 
 * 这种设计的优点：
 * - 职责单一：专注于HTTP协议处理
 * - 简单直接：逻辑清晰，容易理解
 * - 标准化：遵循Spring MVC的标准模式
 * 
 * 潜在问题：
 * - 缺乏业务语义：只是简单的CRUD操作映射
 * - 异常处理简单：无法很好地表达业务异常
 * - 依赖Service层：Controller的复杂度取决于Service的复杂度
 * - 缺乏安全考虑：身份验证和授权逻辑可能分散
 */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*") // 简单的跨域配置，生产环境需要更严格的配置
public class OrderController {
    
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    
    @Autowired
    private LegacyOrderService orderService;
    
    /**
     * 创建订单接口
     * 
     * 典型的POST接口设计：
     * 1. 使用@Valid进行参数验证
     * 2. 调用Service层处理业务逻辑
     * 3. 根据业务结果返回HTTP响应
     * 4. 统一的异常处理
     * 
     * @param request 创建订单请求
     * @return HTTP响应
     */
    @PostMapping
    public ResponseEntity<Result<CreateOrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("接收创建订单请求：{}", request);
        
        try {
            // 简单的参数日志记录
            log.debug("创建订单参数：用户ID={}, 商品数量={}, 收货地址={}", 
                     request.getUserId(), 
                     request.getItems() != null ? request.getItems().size() : 0, 
                     request.getShippingAddress());
            
            // 调用Service层处理业务逻辑
            Result<CreateOrderResponse> result = orderService.createOrder(request);
            
            // 根据业务结果返回不同的HTTP状态码
            if (result.isSuccess()) {
                log.info("订单创建成功：{}", result.getData().getOrderId());
                return ResponseEntity.ok(result); // 200 OK
            } else {
                log.warn("订单创建失败：{}", result.getErrorMessage());
                return ResponseEntity.badRequest().body(result); // 400 Bad Request
            }
            
        } catch (Exception e) {
            // Controller层的异常处理 - 通常会有全局异常处理器
            log.error("创建订单接口异常", e);
            Result<CreateOrderResponse> errorResult = Result.error("系统繁忙，请稍后重试");
            return ResponseEntity.internalServerError().body(errorResult); // 500 Internal Server Error
        }
    }
    
    /**
     * 查询订单详情接口
     * 
     * 典型的GET接口设计：
     * 1. 路径参数接收订单ID
     * 2. 查询参数接收用户ID（简单的权限控制）
     * 3. 返回订单详情或404
     * 
     * @param orderId 订单ID
     * @param userId 用户ID（用于权限验证）
     * @return 订单详情
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<Result<Order>> getOrderById(@PathVariable String orderId, 
                                                     @RequestParam(required = false) String userId) {
        log.info("查询订单详情，订单ID：{}，用户ID：{}", orderId, userId);
        
        try {
            // 简单的参数验证
            if (orderId == null || orderId.trim().isEmpty()) {
                Result<Order> errorResult = Result.error("订单ID不能为空");
                return ResponseEntity.badRequest().body(errorResult);
            }
            
            // 调用Service查询订单
            Result<Order> result = orderService.getOrderById(orderId);
            
            if (result.isSuccess()) {
                Order order = result.getData();
                
                // 简单的权限检查 - 实际项目中会有更复杂的权限验证
                if (userId != null && !userId.equals(order.getUserId())) {
                    Result<Order> forbiddenResult = Result.error("无权限查看此订单");
                    return ResponseEntity.status(403).body(forbiddenResult); // 403 Forbidden
                }
                
                log.debug("订单查询成功：{}", order);
                return ResponseEntity.ok(result);
            } else {
                log.warn("订单查询失败：{}", result.getErrorMessage());
                // 订单不存在返回404
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            log.error("查询订单接口异常，订单ID：" + orderId, e);
            Result<Order> errorResult = Result.error("查询订单失败");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }
    
    /**
     * 确认支付接口
     * 
     * 典型的PUT接口设计：
     * 1. 使用路径参数指定订单
     * 2. 使用请求体传递支付信息
     * 3. 幂等性操作
     * 
     * @param orderId 订单ID
     * @param paymentRequest 支付确认请求
     * @return 处理结果
     */
    @PutMapping("/{orderId}/payment")
    public ResponseEntity<Result<String>> confirmPayment(@PathVariable String orderId, 
                                                        @RequestBody PaymentConfirmRequest paymentRequest) {
        log.info("确认订单支付，订单ID：{}，支付金额：{}", orderId, paymentRequest.getAmount());
        
        try {
            // 调用Service处理支付确认
            Result<String> result = orderService.confirmPayment(orderId, paymentRequest.getAmount());
            
            if (result.isSuccess()) {
                log.info("支付确认成功，订单ID：{}", orderId);
                return ResponseEntity.ok(result);
            } else {
                log.warn("支付确认失败，订单ID：{}，错误：{}", orderId, result.getErrorMessage());
                return ResponseEntity.badRequest().body(result);
            }
            
        } catch (Exception e) {
            log.error("确认支付接口异常，订单ID：" + orderId, e);
            Result<String> errorResult = Result.error("支付确认失败");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }
    
    /**
     * 取消订单接口
     * 
     * 典型的DELETE或PUT接口设计（这里使用PUT表示状态变更）
     * 
     * @param orderId 订单ID
     * @param cancelRequest 取消请求
     * @return 处理结果
     */
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Result<String>> cancelOrder(@PathVariable String orderId,
                                                     @RequestBody(required = false) CancelOrderRequest cancelRequest) {
        String cancelReason = cancelRequest != null ? cancelRequest.getReason() : "用户主动取消";
        log.info("取消订单，订单ID：{}，取消原因：{}", orderId, cancelReason);
        
        try {
            // 这里省略了取消订单的Service调用，因为在前面的代码中没有实现
            // Result<String> result = orderService.cancelOrder(orderId, cancelReason);
            
            // 模拟返回成功结果
            Result<String> result = Result.success("订单取消成功");
            
            log.info("订单取消成功，订单ID：{}", orderId);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("取消订单接口异常，订单ID：" + orderId, e);
            Result<String> errorResult = Result.error("取消订单失败");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }
    
    // ============================================
    // 内部类：请求/响应DTO
    // ============================================
    
    /**
     * 支付确认请求DTO
     * 
     * 简单的内部DTO类，用于接收支付确认请求
     */
    public static class PaymentConfirmRequest {
        private BigDecimal amount;
        private String paymentMethod;
        private String transactionId;
        
        // 构造函数
        public PaymentConfirmRequest() {}
        
        // Getter/Setter
        public BigDecimal getAmount() {
            return amount;
        }
        
        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
        
        public String getPaymentMethod() {
            return paymentMethod;
        }
        
        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }
        
        public String getTransactionId() {
            return transactionId;
        }
        
        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }
        
        @Override
        public String toString() {
            return String.format("PaymentConfirmRequest{amount=%s, paymentMethod='%s', transactionId='%s'}", 
                               amount, paymentMethod, transactionId);
        }
    }
    
    /**
     * 取消订单请求DTO
     */
    public static class CancelOrderRequest {
        private String reason;
        
        public CancelOrderRequest() {}
        
        public String getReason() {
            return reason;
        }
        
        public void setReason(String reason) {
            this.reason = reason;
        }
        
        @Override
        public String toString() {
            return String.format("CancelOrderRequest{reason='%s'}", reason);
        }
    }
    
    // ============================================
    // 异常处理（通常会放在全局异常处理器中）
    // ============================================
    
    /**
     * 处理参数验证异常
     * 
     * 这种异常处理在遗留系统中很常见，
     * 但通常会抽取到全局异常处理器中
     */
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Object>> handleValidationException(
            org.springframework.web.bind.MethodArgumentNotValidException e) {
        
        log.warn("参数验证失败：{}", e.getMessage());
        
        // 提取第一个验证错误信息
        String errorMessage = e.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        Result<Object> errorResult = Result.error("参数验证失败：" + errorMessage);
        
        return ResponseEntity.badRequest().body(errorResult);
    }
    
    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Object>> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("非法参数异常：{}", e.getMessage());
        Result<Object> errorResult = Result.error("参数错误：" + e.getMessage());
        return ResponseEntity.badRequest().body(errorResult);
    }
    
    /**
     * 处理通用异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Object>> handleGenericException(Exception e) {
        log.error("Controller异常", e);
        Result<Object> errorResult = Result.error("系统异常，请稍后重试");
        return ResponseEntity.internalServerError().body(errorResult);
    }
}