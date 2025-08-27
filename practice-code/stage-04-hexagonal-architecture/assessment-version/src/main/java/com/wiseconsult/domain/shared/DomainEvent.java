package com.wiseconsult.domain.shared;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

/**
 * 领域事件基类
 * 
 * 所有领域事件都应该继承这个基类，包含事件的基本元数据信息。
 * 使用Jackson的类型信息注解支持多态序列化。
 */
@Data
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, property = "@class")
public abstract class DomainEvent {
    
    /**
     * 事件唯一标识符
     */
    private final String eventId;
    
    /**
     * 事件发生时间
     */
    private final Instant occurredOn;
    
    /**
     * 事件版本号，用于支持事件演进
     */
    private final int version;
    
    /**
     * 构造函数
     * 
     * @param version 事件版本号
     */
    protected DomainEvent(int version) {
        this.eventId = UUID.randomUUID().toString();
        this.occurredOn = Instant.now();
        this.version = version;
    }
    
    /**
     * 默认构造函数，版本号为1
     */
    protected DomainEvent() {
        this(1);
    }
    
    /**
     * 获取事件类型名称
     * 
     * @return 事件类型名称
     */
    public String getEventType() {
        return this.getClass().getSimpleName();
    }
    
    /**
     * 判断事件是否在指定时间之后发生
     * 
     * @param timestamp 比较时间
     * @return 如果事件发生时间晚于指定时间返回true
     */
    public boolean isOccurredAfter(Instant timestamp) {
        return this.occurredOn.isAfter(timestamp);
    }
    
    /**
     * 判断事件是否在指定时间之前发生
     * 
     * @param timestamp 比较时间
     * @return 如果事件发生时间早于指定时间返回true
     */
    public boolean isOccurredBefore(Instant timestamp) {
        return this.occurredOn.isBefore(timestamp);
    }
}