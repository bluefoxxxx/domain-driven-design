package com.wiseconsult.refactored.domain.event;

import java.time.LocalDateTime;

/**
 * 领域事件基类 - 考核任务实现
 * 
 * **考核要求 (8分)：**
 * 
 * 1. 事件基础设计 (3分)
 *    - 定义领域事件的基本属性
 *    - 提供事件标识和时间戳
 *    - 确保事件不可变性
 * 
 * 2. 事件元数据 (2分)
 *    - 事件类型标识
 *    - 发生时间记录
 *    - 事件版本管理
 * 
 * 3. 序列化支持 (2分)
 *    - 支持JSON序列化
 *    - 提供事件重建能力
 *    - 处理版本兼容性
 * 
 * 4. 标准方法实现 (1分)
 *    - equals和hashCode基于事件ID
 *    - toString提供调试信息
 * 
 * **设计原则：**
 * - 事件应该是不可变的
 * - 事件应该包含重建状态所需的所有信息
 * - 事件应该有明确的业务语义
 * - 事件应该支持序列化和反序列化
 */
public abstract class DomainEvent {
    
    // TODO: 定义事件基本属性
    // 提示：事件ID、发生时间、事件类型等
    // 评分要点：属性定义的完整性和不变性 (2分)
    private final String eventId;
    private final LocalDateTime occurredOn;
    private final String eventType;
    private final int eventVersion;
    
    // ============================================
    // TODO: 实现构造函数
    // ============================================
    
    /**
     * TODO: 保护的构造函数
     * 
     * 任务：
     * 1. 实现保护的构造函数供子类使用
     * 2. 自动生成事件ID和时间戳
     * 3. 设置事件类型和版本
     * 
     * 评分要点：
     * - 访问修饰符正确性 (0.5分)
     * - 自动属性生成逻辑 (1分)
     * - 参数验证 (0.5分)
     */
    protected DomainEvent(String eventType, int eventVersion) {
        // TODO: 实现构造函数逻辑
        // 
        // 实现步骤：
        // 1. 生成唯一的事件ID（可使用UUID）
        // 2. 记录当前时间作为发生时间
        // 3. 验证eventType非空
        // 4. 设置事件版本
        // 5. 赋值给字段
        
        throw new UnsupportedOperationException("TODO: 实现DomainEvent构造函数");
    }
    
    /**
     * TODO: 用于重建的构造函数
     * 
     * 任务：用于从存储中重建事件对象
     * 评分要点：重建构造函数设计 (1分)
     */
    protected DomainEvent(String eventId, LocalDateTime occurredOn, String eventType, int eventVersion) {
        // TODO: 实现重建构造函数
        // 
        // 实现步骤：
        // 1. 验证所有参数非空
        // 2. 直接赋值给字段
        // 3. 不需要自动生成ID和时间
        
        throw new UnsupportedOperationException("TODO: 实现DomainEvent重建构造函数");
    }
    
    // ============================================
    // TODO: 实现抽象方法
    // ============================================
    
    /**
     * TODO: 获取聚合根ID
     * 
     * 任务：子类必须实现此方法，返回相关的聚合根ID
     * 评分要点：抽象方法定义 (0.5分)
     */
    public abstract String getAggregateId();
    
    /**
     * TODO: 获取事件数据
     * 
     * 任务：子类返回事件的业务数据（用于序列化）
     * 评分要点：数据提取设计 (0.5分)
     */
    public abstract Object getEventData();
    
    // ============================================
    // TODO: 实现业务方法
    // ============================================
    
    /**
     * TODO: 检查事件是否已过期
     * 
     * 任务：根据事件发生时间判断是否已过期
     * 评分要点：过期判断逻辑 (0.5分)
     */
    public boolean isExpired(int expirationDays) {
        // TODO: 实现过期检查
        // 
        // 实现步骤：
        // 1. 计算过期时间点
        // 2. 与当前时间比较
        // 3. 返回是否过期
        
        throw new UnsupportedOperationException("TODO: 实现isExpired()方法");
    }
    
    /**
     * TODO: 获取事件年龄（分钟数）
     * 
     * 任务：计算事件发生到现在的分钟数
     * 评分要点：时间计算逻辑 (0.5分)
     */
    public long getAgeInMinutes() {
        // TODO: 实现年龄计算
        throw new UnsupportedOperationException("TODO: 实现getAgeInMinutes()方法");
    }
    
    // ============================================
    // TODO: 实现访问方法
    // ============================================
    
    /**
     * 获取事件ID
     */
    public String getEventId() {
        return eventId;
    }
    
    /**
     * 获取发生时间
     */
    public LocalDateTime getOccurredOn() {
        return occurredOn;
    }
    
    /**
     * 获取事件类型
     */
    public String getEventType() {
        return eventType;
    }
    
    /**
     * 获取事件版本
     */
    public int getEventVersion() {
        return eventVersion;
    }
    
    // ============================================
    // TODO: 实现Object基本方法
    // ============================================
    
    /**
     * TODO: 相等性比较
     * 
     * 任务：基于eventId实现equals方法
     * 评分要点：equals实现正确性 (0.5分)
     */
    @Override
    public boolean equals(Object obj) {
        // TODO: 实现equals方法
        throw new UnsupportedOperationException("TODO: 实现equals()方法");
    }
    
    /**
     * TODO: 哈希码计算
     * 
     * 任务：基于eventId计算hashCode
     * 评分要点：hashCode实现正确性 (0.5分)
     */
    @Override
    public int hashCode() {
        // TODO: 实现hashCode方法
        throw new UnsupportedOperationException("TODO: 实现hashCode()方法");
    }
    
    /**
     * TODO: 字符串表示
     * 
     * 任务：提供有意义的调试信息
     * 评分要点：toString信息完整性 (0.5分)
     */
    @Override
    public String toString() {
        // TODO: 实现toString方法
        // 
        // 建议格式：DomainEvent{eventId='...', eventType='...', occurredOn=..., aggregateId='...'}
        
        throw new UnsupportedOperationException("TODO: 实现toString()方法");
    }
}