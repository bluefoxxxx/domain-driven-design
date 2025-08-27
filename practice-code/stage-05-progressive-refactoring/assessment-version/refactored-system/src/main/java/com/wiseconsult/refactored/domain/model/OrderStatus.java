package com.wiseconsult.refactored.domain.model;

/**
 * 订单状态枚举 - 考核任务实现
 * 
 * **考核要求 (10分)：**
 * 
 * 1. 状态定义完整性 (3分)
 *    - 定义所有业务相关的订单状态
 *    - 每个状态有明确的业务含义
 *    - 状态命名符合业务语义
 * 
 * 2. 状态转换规则 (4分)
 *    - 实现状态转换的验证逻辑
 *    - 定义允许的状态转换路径
 *    - 防止非法状态转换
 * 
 * 3. 业务行为封装 (2分)
 *    - 提供状态相关的业务查询方法
 *    - 封装状态相关的业务规则
 *    - 避免在其他地方硬编码状态判断
 * 
 * 4. 遗留系统兼容性 (1分)
 *    - 提供与遗留系统状态码的映射
 *    - 确保状态转换行为一致
 * 
 * **业务状态说明：**
 * - PENDING: 待支付状态，订单创建后的初始状态
 * - PAID: 已支付状态，支付确认后的状态
 * - SHIPPED: 已发货状态，商品发出后的状态
 * - DELIVERED: 已送达状态，客户确认收货后的状态
 * - CANCELLED: 已取消状态，订单取消后的状态
 * - REFUNDED: 已退款状态，退款处理完成后的状态
 * 
 * **状态转换规则：**
 * - PENDING -> PAID, CANCELLED
 * - PAID -> SHIPPED, CANCELLED, REFUNDED
 * - SHIPPED -> DELIVERED, CANCELLED
 * - DELIVERED -> REFUNDED
 * - CANCELLED, REFUNDED -> 终态，不可再转换
 */
public enum OrderStatus {
    
    // TODO: 定义订单状态枚举值
    // 提示：每个状态包含状态码、显示名称、描述信息
    // 评分要点：状态定义的完整性和合理性 (3分)
    
    /**
     * TODO: 待支付状态
     */
    PENDING("PENDING", "待支付", "订单已创建，等待客户支付"),
    
    /**
     * TODO: 已支付状态  
     */
    PAID("PAID", "已支付", "客户已完成支付，等待发货"),
    
    /**
     * TODO: 已发货状态
     */
    SHIPPED("SHIPPED", "已发货", "商品已发出，正在配送中"),
    
    /**
     * TODO: 已送达状态
     */
    DELIVERED("DELIVERED", "已送达", "商品已送达，交易完成"),
    
    /**
     * TODO: 已取消状态
     */
    CANCELLED("CANCELLED", "已取消", "订单已取消"),
    
    /**
     * TODO: 已退款状态
     */
    REFUNDED("REFUNDED", "已退款", "订单已退款");
    
    // TODO: 定义枚举字段
    // 提示：状态码用于持久化和API，显示名称用于界面展示
    private final String code;
    private final String displayName;
    private final String description;
    
    // TODO: 实现构造函数
    OrderStatus(String code, String displayName, String description) {
        // TODO: 实现枚举构造函数
        throw new UnsupportedOperationException("TODO: 实现OrderStatus构造函数");
    }
    
    // ============================================
    // TODO: 实现状态转换验证方法
    // ============================================
    
    /**
     * TODO: 检查是否可以转换到目标状态
     * 
     * 任务：
     * 1. 根据业务规则验证状态转换的合法性
     * 2. 实现完整的状态转换矩阵
     * 3. 返回转换是否允许的布尔值
     * 
     * 评分要点：
     * - 状态转换规则的完整性 (2分)
     * - 转换验证逻辑的正确性 (2分)
     * 
     * @param targetStatus 目标状态
     * @return 是否可以转换
     */
    public boolean canTransitionTo(OrderStatus targetStatus) {
        // TODO: 实现状态转换验证逻辑
        // 
        // 实现步骤：
        // 1. 使用switch语句或Map定义转换规则
        // 2. 针对当前状态，列出所有允许的目标状态
        // 3. 检查targetStatus是否在允许列表中
        // 
        // 转换规则：
        // PENDING -> PAID, CANCELLED
        // PAID -> SHIPPED, CANCELLED, REFUNDED  
        // SHIPPED -> DELIVERED, CANCELLED
        // DELIVERED -> REFUNDED
        // CANCELLED, REFUNDED -> 无（终态）
        
        throw new UnsupportedOperationException("TODO: 实现canTransitionTo()方法");
    }
    
    /**
     * TODO: 验证状态转换并抛出异常
     * 
     * 任务：如果不能转换到目标状态，抛出业务异常
     * 评分要点：异常处理和消息构造 (1分)
     */
    public void validateTransition(OrderStatus targetStatus) {
        // TODO: 实现状态转换验证
        // 
        // 实现步骤：
        // 1. 调用canTransitionTo方法检查是否可转换
        // 2. 如果不可转换，抛出IllegalStateException
        // 3. 异常消息应包含当前状态和目标状态信息
        
        throw new UnsupportedOperationException("TODO: 实现validateTransition()方法");
    }
    
    // ============================================
    // TODO: 实现业务查询方法
    // ============================================
    
    /**
     * TODO: 检查是否为终态
     * 
     * 任务：判断当前状态是否为终态（不可再转换）
     * 评分要点：终态判断逻辑 (1分)
     */
    public boolean isFinalState() {
        // TODO: 实现终态检查
        // 提示：CANCELLED和REFUNDED为终态
        throw new UnsupportedOperationException("TODO: 实现isFinalState()方法");
    }
    
    /**
     * TODO: 检查是否可以取消
     * 
     * 任务：判断当前状态下订单是否可以取消
     * 评分要点：取消规则判断 (0.5分)
     */
    public boolean canBeCancelled() {
        // TODO: 实现取消检查
        // 提示：PENDING、PAID、SHIPPED状态可以取消
        throw new UnsupportedOperationException("TODO: 实现canBeCancelled()方法");
    }
    
    /**
     * TODO: 检查是否可以退款
     * 
     * 任务：判断当前状态下订单是否可以退款
     * 评分要点：退款规则判断 (0.5分)
     */
    public boolean canBeRefunded() {
        // TODO: 实现退款检查
        // 提示：PAID、DELIVERED状态可以退款
        throw new UnsupportedOperationException("TODO: 实现canBeRefunded()方法");
    }
    
    // ============================================
    // TODO: 实现遗留系统兼容方法
    // ============================================
    
    /**
     * TODO: 从遗留系统状态码创建枚举
     * 
     * 任务：提供与遗留系统的兼容性映射
     * 评分要点：映射逻辑正确性 (1分)
     */
    public static OrderStatus fromLegacyStatus(String legacyStatus) {
        // TODO: 实现遗留系统状态码映射
        // 
        // 映射关系（基于遗留系统）：
        // "PENDING" -> PENDING
        // "PAID" -> PAID  
        // "SHIPPED" -> SHIPPED
        // "DELIVERED" -> DELIVERED
        // "CANCELLED" -> CANCELLED
        // "REFUNDED" -> REFUNDED
        
        throw new UnsupportedOperationException("TODO: 实现fromLegacyStatus()方法");
    }
    
    /**
     * TODO: 转换为遗留系统状态码
     * 
     * 任务：返回与遗留系统兼容的状态码
     * 评分要点：兼容性保证 (0.5分)
     */
    public String toLegacyStatus() {
        // TODO: 实现转换为遗留状态码
        // 提示：直接返回code字段即可
        throw new UnsupportedOperationException("TODO: 实现toLegacyStatus()方法");
    }
    
    // ============================================
    // TODO: 实现访问方法
    // ============================================
    
    /**
     * 获取状态码
     */
    public String getCode() {
        return code;
    }
    
    /**
     * 获取显示名称
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * 获取状态描述
     */
    public String getDescription() {
        return description;
    }
}