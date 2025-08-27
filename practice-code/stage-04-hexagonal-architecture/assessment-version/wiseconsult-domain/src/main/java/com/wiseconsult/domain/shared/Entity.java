package com.wiseconsult.domain.shared;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 实体基类
 * 
 * 所有领域实体都应该继承这个基类，提供标识符管理、领域事件发布等基础功能。
 * 实体的等价性基于标识符，而非属性值。
 * 
 * @param <ID> 标识符类型
 */
@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public abstract class Entity<ID extends Identifier<?>> {
    
    /**
     * 实体标识符
     * 用于equals和hashCode计算
     */
    @EqualsAndHashCode.Include
    protected final ID id;
    
    /**
     * 创建时间
     */
    protected final Instant createdAt;
    
    /**
     * 最后更新时间
     */
    protected Instant updatedAt;
    
    /**
     * 领域事件列表
     * 存储实体生命周期中产生的领域事件
     */
    private final List<DomainEvent> domainEvents = new ArrayList<>();
    
    /**
     * 构造函数
     * 
     * @param id 实体标识符
     */
    protected Entity(ID id) {
        this.id = id;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }
    
    /**
     * 添加领域事件
     * 
     * @param event 要添加的领域事件
     */
    protected void addDomainEvent(DomainEvent event) {
        this.domainEvents.add(event);
    }
    
    /**
     * 获取所有领域事件
     * 
     * @return 领域事件列表的不可变副本
     */
    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(this.domainEvents);
    }
    
    /**
     * 清空领域事件
     * 通常在事件发布后调用
     */
    public void clearDomainEvents() {
        this.domainEvents.clear();
    }
    
    /**
     * 更新修改时间
     * 在实体状态发生变化时调用
     */
    protected void markAsUpdated() {
        this.updatedAt = Instant.now();
    }
    
    /**
     * 检查实体是否为新创建
     * 基于创建时间和更新时间是否相等判断
     * 
     * @return 如果是新创建的实体返回true
     */
    public boolean isNew() {
        return this.createdAt.equals(this.updatedAt);
    }
    
    /**
     * 检查实体是否有待发布的领域事件
     * 
     * @return 如果有待发布的事件返回true
     */
    public boolean hasDomainEvents() {
        return !this.domainEvents.isEmpty();
    }
    
    /**
     * 获取实体的字符串表示
     * 
     * @return 包含类名和ID的字符串
     */
    @Override
    public String toString() {
        return String.format("%s[id=%s]", getClass().getSimpleName(), id);
    }
}