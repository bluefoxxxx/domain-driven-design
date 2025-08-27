package com.wiseconsult.legacy.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 产品实体 - 遗留系统的贫血模型
 * 
 * 典型的遗留系统产品设计问题：
 * 1. 数据和行为分离：产品相关的业务逻辑分散在各个Service中
 * 2. 状态管理混乱：产品状态（上架/下架）缺乏业务规则保护
 * 3. 缺乏封装：所有字段都可以被外部随意修改
 * 4. 职责不清：既是业务实体又是数据库映射对象
 */
@Entity
@Table(name = "products")
public class Product {
    
    @Id
    private String id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(name = "category")
    private String category;
    
    /**
     * 产品状态：
     * 0 - 下架 (INACTIVE)
     * 1 - 上架 (ACTIVE) 
     * 2 - 缺货 (OUT_OF_STOCK)
     * 3 - 停产 (DISCONTINUED)
     * 
     * 问题：使用int类型缺乏类型安全和业务语义
     */
    @Column(name = "status", nullable = false)
    private Integer status;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ============================================
    // 构造函数
    // ============================================
    
    public Product() {
    }
    
    /**
     * 带参数的构造函数
     * 
     * 问题：参数过多，容易出错，且没有业务规则验证
     */
    public Product(String id, String name, String description, BigDecimal price, 
                  String category, Integer status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.status = status;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // ============================================
    // Getter/Setter 方法 - 典型贫血模型
    // ============================================
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    /**
     * 设置产品名称
     * 
     * 问题：没有业务规则验证，如名称唯一性检查
     */
    public void setName(String name) {
        this.name = name;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    /**
     * 设置产品价格
     * 
     * 严重问题：
     * 1. 没有价格合理性验证（如非负数检查）
     * 2. 没有价格变更历史记录
     * 3. 没有考虑现有订单的影响
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
        this.updatedAt = LocalDateTime.now();
    }
    
    public Integer getStatus() {
        return status;
    }
    
    /**
     * 设置产品状态
     * 
     * 严重问题：
     * 1. 没有状态转换验证
     * 2. 没有业务规则检查（如缺货时不能上架）
     * 3. 没有状态变更事件通知
     */
    public void setStatus(Integer status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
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
    
    // ============================================
    // 少量业务方法 - 但功能有限
    // ============================================
    
    /**
     * 检查产品是否可用（上架状态）
     * 
     * 使用硬编码状态值，缺乏可读性
     */
    public boolean isAvailable() {
        return Integer.valueOf(1).equals(this.status);
    }
    
    /**
     * 检查是否缺货
     */
    public boolean isOutOfStock() {
        return Integer.valueOf(2).equals(this.status);
    }
    
    /**
     * 检查是否停产
     */
    public boolean isDiscontinued() {
        return Integer.valueOf(3).equals(this.status);
    }
    
    /**
     * 检查价格是否有效
     * 
     * 简单的验证逻辑，实际业务规则会更复杂
     */
    public boolean hasValidPrice() {
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * 获取状态描述
     * 
     * 硬编码的状态映射，难以维护
     */
    public String getStatusDescription() {
        if (status == null) return "未知";
        
        return switch (status) {
            case 0 -> "下架";
            case 1 -> "上架";
            case 2 -> "缺货";
            case 3 -> "停产";
            default -> "未知状态";
        };
    }
    
    /**
     * 检查产品是否可以购买
     * 
     * 简单的业务规则，实际会更复杂
     */
    public boolean canBePurchased() {
        return isAvailable() && hasValidPrice();
    }
    
    /**
     * 获取价格显示字符串
     * 
     * 简单的格式化，实际会考虑币种、汇率等
     */
    public String getPriceDisplay() {
        return price != null ? "¥" + price.toString() : "价格待定";
    }
    
    /**
     * 检查是否需要更新
     * 
     * 基于时间的简单判断，实际业务规则会更复杂
     */
    public boolean needsUpdate() {
        if (updatedAt == null) return true;
        return updatedAt.isBefore(LocalDateTime.now().minusDays(30));
    }
    
    /**
     * toString方法 - 用于调试
     */
    @Override
    public String toString() {
        return String.format("Product{id='%s', name='%s', price=%s, status=%d (%s)}", 
                           id, name, price, status, getStatusDescription());
    }
    
    /**
     * equals和hashCode - 基于ID的比较
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Product product = (Product) obj;
        return id != null ? id.equals(product.id) : product.id == null;
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}