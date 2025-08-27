package com.wiseconsult.legacy.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建订单响应DTO
 * 
 * 遗留系统中的响应DTO特点：
 * 1. 简单数据容器：包含返回给客户端的基本信息
 * 2. 扁平结构：避免复杂的嵌套结构
 * 3. 字符串状态：使用字符串表示业务状态
 * 4. 时间信息：包含用户关心的时间信息
 */
public class CreateOrderResponse {
    
    /**
     * 订单ID
     */
    private String orderId;
    
    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 订单状态
     * 
     * 使用字符串表示状态，便于前端显示
     * 常见值：PENDING, PAID, SHIPPED, COMPLETED, CANCELLED
     */
    private String status;
    
    /**
     * 订单创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 预计送达时间
     */
    private LocalDateTime estimatedDeliveryDate;
    
    /**
     * 支付链接（如果需要跳转支付）
     */
    private String paymentUrl;
    
    /**
     * 提示信息
     */
    private String message;
    
    // 构造函数
    public CreateOrderResponse() {
        this.createdAt = LocalDateTime.now();
    }
    
    public CreateOrderResponse(String orderId, BigDecimal totalAmount, String status) {
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getter/Setter方法
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }
    
    public void setEstimatedDeliveryDate(LocalDateTime estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }
    
    public String getPaymentUrl() {
        return paymentUrl;
    }
    
    public void setPaymentUrl(String paymentUrl) {
        this.paymentUrl = paymentUrl;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    @Override
    public String toString() {
        return String.format("CreateOrderResponse{orderId='%s', totalAmount=%s, status='%s', createdAt=%s}", 
                           orderId, totalAmount, status, createdAt);
    }
}