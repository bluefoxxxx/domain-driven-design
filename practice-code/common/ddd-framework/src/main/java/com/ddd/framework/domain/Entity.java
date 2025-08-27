package com.ddd.framework.domain;

import java.util.Objects;

/**
 * DDD实体基类
 * 
 * 核心概念：
 * - 实体具有唯一标识，通过ID而非属性值区分
 * - 实体有生命周期，在生命周期中ID不变但属性可变
 * - 实体是可变的，包含业务行为和状态变化逻辑
 * 
 * 设计原则：
 * 1. 充血模型：业务逻辑封装在实体内部
 * 2. 单一职责：每个实体只负责自己的业务规则
 * 3. 不变性保护：通过私有构造函数和工厂方法控制创建
 * 4. 领域事件：状态变化时发布领域事件
 * 
 * @param <ID> 实体标识类型
 */
public abstract class Entity<ID extends Identifier> {
    
    protected final ID id;
    
    /**
     * 受保护的构造函数，强制使用工厂方法创建实体
     * 
     * @param id 实体标识，不能为空
     */
    protected Entity(ID id) {
        this.id = Objects.requireNonNull(id, "实体ID不能为空");
    }
    
    /**
     * 获取实体唯一标识
     * 
     * @return 实体ID
     */
    public ID getId() {
        return id;
    }
    
    /**
     * 实体相等性比较：仅通过ID判断
     * 
     * 重要说明：
     * - 实体的相等性仅基于ID，与属性值无关
     * - 这是DDD中实体的核心特征之一
     * - 即使两个实体的所有属性都相同，如果ID不同，它们也不相等
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Entity<?> other = (Entity<?>) obj;
        return Objects.equals(id, other.id);
    }
    
    /**
     * 哈希码计算：基于ID
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    /**
     * 实体的字符串表示
     */
    @Override
    public String toString() {
        return String.format("%s{id=%s}", this.getClass().getSimpleName(), id);
    }
}