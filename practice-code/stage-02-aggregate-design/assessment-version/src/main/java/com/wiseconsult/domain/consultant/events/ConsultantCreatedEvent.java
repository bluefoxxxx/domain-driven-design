package com.wiseconsult.domain.consultant.events;

import com.ddd.framework.domain.DomainEvent;
import com.wiseconsult.domain.consultant.ConsultantId;
import com.wiseconsult.domain.consultant.ExperienceLevel;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 咨询师创建领域事件
 * 
 * 【业务场景】：
 * 当新咨询师成功注册到平台时发布此事件
 * 其他聚合可以订阅此事件来执行相关业务操作
 * 
 * TODO 1: 实现咨询师创建事件
 * 
 * 用途：
 * - 触发欢迎邮件发送
 * - 创建咨询师档案
 * - 分配初始权限
 * - 记录审计日志
 * 
 * @param consultantId 咨询师ID
 * @param consultantName 咨询师姓名
 * @param email 邮箱地址
 * @param experienceLevel 经验等级
 * @param skillCount 初始技能数量
 * @param occurredOn 事件发生时间
 */
public record ConsultantCreatedEvent(
    ConsultantId consultantId,
    String consultantName,
    String email,
    ExperienceLevel experienceLevel,
    int skillCount,
    LocalDateTime occurredOn
) implements DomainEvent {
    
    /**
     * TODO 2: 实现紧凑构造函数
     * 
     * 验证规则：
     * 1. 咨询师ID不能为null
     * 2. 咨询师姓名不能为空
     * 3. 邮箱不能为空
     * 4. 经验等级不能为null
     * 5. 技能数量不能为负数
     * 6. 发生时间不能为null
     */
    public ConsultantCreatedEvent {
        // TODO: 实现事件验证逻辑
    }
    
    /**
     * TODO 3: 实现静态工厂方法 - create()
     * 
     * @param consultantId 咨询师ID
     * @param consultantName 咨询师姓名
     * @param email 邮箱地址
     * @param experienceLevel 经验等级
     * @param skillCount 技能数量
     * @return 咨询师创建事件
     */
    public static ConsultantCreatedEvent create(ConsultantId consultantId, String consultantName, 
                                              String email, ExperienceLevel experienceLevel, int skillCount) {
        // TODO: 实现事件创建逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 4: 实现业务行为 - isHighExperienceLevel()
     * 
     * 判断是否为高级别咨询师（用于特殊处理）
     * 
     * @return 如果是高级别返回true
     */
    public boolean isHighExperienceLevel() {
        // TODO: 实现高级别判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 5: 实现业务行为 - needsWelcomePackage()
     * 
     * 判断是否需要发送欢迎包
     * 
     * @return 如果需要欢迎包返回true
     */
    public boolean needsWelcomePackage() {
        // TODO: 实现欢迎包需求判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 6: 实现DomainEvent接口方法
     */
    @Override
    public String getEventType() {
        // TODO: 实现获取事件类型逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 7: 重写toString方法
     */
    @Override
    public String toString() {
        // TODO: 实现toString方法
        return String.format("ConsultantCreatedEvent{consultantId=%s, name=%s, level=%s}", 
                           consultantId, consultantName, experienceLevel);
    }
}