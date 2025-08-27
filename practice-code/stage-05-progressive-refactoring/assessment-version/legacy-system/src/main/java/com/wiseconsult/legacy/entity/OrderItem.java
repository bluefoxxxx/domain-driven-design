package com.wiseconsult.legacy.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * 订单项实体 - 典型的贫血模型
 * 
 * 遗留系统中的订单项设计问题：
 * 1. 数据容器：只是简单的数据存储，没有业务行为
 * 2. 缺乏完整性约束：价格计算逻辑分散在外部
 * 3. 双向关联：与Order存在双向JPA关联，增加复杂性
 * 4. 可变性：所有状态都可以被外部随意修改
 */
@Entity
@Table(name = "order_items")
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 多对一关联：订单
     * 
     * 遗留系统中的典型JPA关联映射，
     * 容易产生N+1查询问题和循环依赖
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Column(name = "product_id", nullable = false)
    private String productId;
    
    @Column(name = "product_name", nullable = false)
    private String productName;
    
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
    
    // ============================================
    // 构造函数
    // ============================================
    
    public OrderItem() {
    }
    
    /**
     * 全参构造函数
     * 
     * 问题：构造时没有进行价格一致性验证
     * totalPrice应该等于quantity * unitPrice，但没有强制约束
     */
    public OrderItem(String productId, String productName, Integer quantity, 
                    BigDecimal unitPrice, BigDecimal totalPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
    }
    
    // ============================================
    // Getter/Setter 方法 - 贫血模型特征
    // ============================================
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Order getOrder() {
        return order;
    }
    
    public void setOrder(Order order) {
        this.order = order;
    }
    
    public String getProductId() {
        return productId;
    }
    
    /**
     * 设置产品ID
     * 
     * 问题：没有验证产品是否存在，没有业务规则检查
     */
    public void setProductId(String productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    /**
     * 设置数量
     * 
     * 严重问题：
     * 1. 没有验证数量的合理性（如正数检查）
     * 2. 修改数量后没有重新计算总价
     * 3. 没有库存检查
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    /**
     * 设置单价
     * 
     * 问题：修改单价后没有重新计算总价，
     * 可能导致数据不一致
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    /**
     * 设置总价
     * 
     * 危险的设计：允许直接设置总价，
     * 可能与quantity * unitPrice不一致
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    // ============================================
    // 少量的业务方法 - 但功能有限
    // ============================================
    
    /**
     * 计算总价
     * 
     * 这个方法展示了业务逻辑应该在哪里，
     * 但在贫血模型中，这种方法很少被使用，
     * 业务逻辑通常在Service层重复实现
     */
    public BigDecimal calculateTotalPrice() {
        if (quantity == null || unitPrice == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    /**
     * 验证价格一致性
     * 
     * 良好的设计：验证内部状态一致性
     * 但在遗留系统中很少被调用
     */
    public boolean isPriceConsistent() {
        BigDecimal calculatedPrice = calculateTotalPrice();
        return totalPrice != null && totalPrice.compareTo(calculatedPrice) == 0;
    }
    
    /**
     * 检查是否是有效的订单项
     * 
     * 简单的验证逻辑，但不够完整
     */
    public boolean isValid() {
        return productId != null && !productId.trim().isEmpty()
               && productName != null && !productName.trim().isEmpty()
               && quantity != null && quantity > 0
               && unitPrice != null && unitPrice.compareTo(BigDecimal.ZERO) > 0
               && totalPrice != null && totalPrice.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * 获取商品摘要信息
     * 
     * 简单的信息组合，用于显示
     */
    public String getProductSummary() {
        return String.format("%s (x%d)", productName, quantity);
    }
    
    /**
     * toString方法 - 用于调试
     */
    @Override
    public String toString() {
        return String.format("OrderItem{id=%d, productId='%s', productName='%s', quantity=%d, unitPrice=%s, totalPrice=%s}", 
                           id, productId, productName, quantity, unitPrice, totalPrice);
    }
    
    /**
     * equals和hashCode - 基于ID的比较
     * 
     * 注意：在遗留系统中，这些方法的实现经常不一致，
     * 导致集合操作的异常行为
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        OrderItem orderItem = (OrderItem) obj;
        
        // 对于新创建的对象（id为null），使用业务字段比较
        if (id == null && orderItem.id == null) {
            return productId != null ? productId.equals(orderItem.productId) : orderItem.productId == null;
        }
        
        return id != null ? id.equals(orderItem.id) : orderItem.id == null;
    }
    
    @Override
    public int hashCode() {
        // 简化的hashCode实现，可能导致哈希冲突
        return id != null ? id.hashCode() : (productId != null ? productId.hashCode() : 0);
    }
}