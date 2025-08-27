package com.wiseconsult.legacy.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单实体 - 典型的贫血模型
 * 
 * 遗留系统设计特点：
 * 1. 贫血模型：只有getter/setter，没有业务逻辑
 * 2. 数据库映射：直接对应数据库表结构
 * 3. 可变性：所有字段都可以通过setter随意修改
 * 4. 缺乏封装：内部状态完全暴露给外部
 * 
 * 存在的问题：
 * - 违反单一职责原则：既是数据容器又是持久化映射
 * - 缺乏业务规则保护：任何代码都可以随意修改状态
 * - 数据一致性风险：状态变更没有业务规则验证
 * - 难以维护：业务逻辑散落在Service层的各个方法中
 * 
 * 这种设计在小型系统中可能工作良好，但随着业务复杂度增加，
 * 会产生大量的技术债务和维护问题。
 */
@Entity
@Table(name = "orders")
public class Order {
    
    @Id
    private String id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    /**
     * 订单状态：
     * 1 - 待支付 (PENDING)
     * 2 - 已支付 (PAID) 
     * 3 - 已发货 (SHIPPED)
     * 4 - 已完成 (COMPLETED)
     * 5 - 已取消 (CANCELLED)
     * 6 - 已退款 (REFUNDED)
     * 
     * 注意：使用int类型表示状态是典型的遗留系统设计，
     * 缺乏类型安全和业务语义表达
     */
    @Column(name = "status", nullable = false)
    private Integer status;
    
    @Column(name = "shipping_address")
    private String shippingAddress;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "paid_at")
    private LocalDateTime paidAt;
    
    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;
    
    /**
     * 一对多关联：订单项
     * 
     * 遗留系统中经常使用JPA的级联操作，
     * 这会导致意外的数据库操作和性能问题
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> items = new ArrayList<>();
    
    // ============================================
    // 无参构造函数 - JPA要求
    // ============================================
    public Order() {
    }
    
    /**
     * 全参构造函数 - 通常用于测试或初始化
     * 
     * 问题：参数过多，容易出错，不利于维护
     */
    public Order(String id, String userId, BigDecimal totalAmount, Integer status, 
                String shippingAddress, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.shippingAddress = shippingAddress;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }
    
    // ============================================
    // Getter/Setter 方法 - 典型的贫血模型
    // ============================================
    
    /**
     * 获取订单ID
     * 
     * 注意：在遗留系统中，ID通常是String类型，
     * 缺乏类型安全和业务语义
     */
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    /**
     * 设置用户ID
     * 
     * 问题：没有业务规则验证，任何代码都可以修改
     * 这在复杂业务场景下是危险的
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * 设置总金额
     * 
     * 问题：没有验证金额的合理性（如非负数检查）
     * 没有与订单项金额的一致性检查
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    /**
     * 设置订单状态
     * 
     * 严重问题：
     * 1. 使用Integer而不是枚举，缺乏类型安全
     * 2. 没有状态转换验证，可能产生无效的状态变更
     * 3. 没有业务规则约束，如"已完成的订单不能取消"
     */
    public void setStatus(Integer status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now(); // 简单的更新时间处理
    }
    
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public LocalDateTime getPaidAt() {
        return paidAt;
    }
    
    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }
    
    public LocalDateTime getShippedAt() {
        return shippedAt;
    }
    
    public void setShippedAt(LocalDateTime shippedAt) {
        this.shippedAt = shippedAt;
    }
    
    public List<OrderItem> getItems() {
        return items;
    }
    
    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
    
    // ============================================
    // 一些简单的工具方法 - 但业务逻辑有限
    // ============================================
    
    /**
     * 添加订单项
     * 
     * 问题：只是简单的集合操作，没有业务规则验证
     * 如价格计算、库存检查等
     */
    public void addItem(OrderItem item) {
        this.items.add(item);
        item.setOrder(this); // 维护双向关联
    }
    
    /**
     * 计算订单项数量
     * 
     * 这是少数包含"业务逻辑"的方法，但过于简单
     */
    public int getItemCount() {
        return items.size();
    }
    
    /**
     * 检查是否是待支付状态
     * 
     * 使用硬编码的状态值，缺乏可读性和维护性
     */
    public boolean isPending() {
        return Integer.valueOf(1).equals(this.status);
    }
    
    /**
     * 检查是否已支付
     */
    public boolean isPaid() {
        return Integer.valueOf(2).equals(this.status);
    }
    
    /**
     * 检查是否可以取消
     * 
     * 包含一些业务规则，但过于简单，
     * 实际业务中的取消规则会更复杂
     */
    public boolean canCancel() {
        return this.status != null && (this.status == 1 || this.status == 2);
    }
    
    /**
     * toString方法 - 主要用于调试
     */
    @Override
    public String toString() {
        return String.format("Order{id='%s', userId='%s', status=%d, totalAmount=%s, itemCount=%d}", 
                           id, userId, status, totalAmount, getItemCount());
    }
    
    /**
     * equals和hashCode - 基于ID的相等性比较
     * 
     * 问题：在遗留系统中经常被忽略，导致集合操作异常
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Order order = (Order) obj;
        return id != null ? id.equals(order.id) : order.id == null;
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}