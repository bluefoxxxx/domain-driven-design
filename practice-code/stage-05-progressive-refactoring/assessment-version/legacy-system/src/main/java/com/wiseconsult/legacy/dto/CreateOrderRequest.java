package com.wiseconsult.legacy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/**
 * 创建订单请求DTO
 * 
 * 遗留系统中的DTO设计特点：
 * 1. 数据传输对象：只包含数据字段，没有业务逻辑
 * 2. 验证注解：使用Bean Validation进行基础验证
 * 3. 扁平结构：通常设计为扁平的数据结构
 * 4. 可变性：所有字段都可以修改
 * 
 * 问题：
 * - 缺乏业务语义表达
 * - 验证逻辑简单，无法表达复杂业务规则
 * - 与领域模型脱节
 */
public class CreateOrderRequest {
    
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    
    @NotEmpty(message = "订单项不能为空")
    private List<Item> items;
    
    @NotBlank(message = "收货地址不能为空")
    private String shippingAddress;
    
    private String couponCode;
    
    private String remarks;
    
    /**
     * 订单项内部类
     * 
     * 嵌套类设计，用于表示订单项信息
     */
    public static class Item {
        
        @NotBlank(message = "产品ID不能为空")
        private String productId;
        
        @NotNull(message = "商品数量不能为空")
        @Positive(message = "商品数量必须大于0")
        private Integer quantity;
        
        // 构造函数
        public Item() {
        }
        
        public Item(String productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
        
        // Getter/Setter
        public String getProductId() {
            return productId;
        }
        
        public void setProductId(String productId) {
            this.productId = productId;
        }
        
        public Integer getQuantity() {
            return quantity;
        }
        
        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
        
        @Override
        public String toString() {
            return String.format("Item{productId='%s', quantity=%d}", productId, quantity);
        }
    }
    
    // 构造函数
    public CreateOrderRequest() {
    }
    
    public CreateOrderRequest(String userId, List<Item> items, String shippingAddress) {
        this.userId = userId;
        this.items = items;
        this.shippingAddress = shippingAddress;
    }
    
    // Getter/Setter方法
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public List<Item> getItems() {
        return items;
    }
    
    public void setItems(List<Item> items) {
        this.items = items;
    }
    
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    public String getCouponCode() {
        return couponCode;
    }
    
    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    @Override
    public String toString() {
        return String.format("CreateOrderRequest{userId='%s', items=%s, shippingAddress='%s', couponCode='%s'}", 
                           userId, items, shippingAddress, couponCode);
    }
}