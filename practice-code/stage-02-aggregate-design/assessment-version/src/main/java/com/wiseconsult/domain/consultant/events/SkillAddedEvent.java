package com.wiseconsult.domain.consultant.events;

import com.ddd.framework.domain.DomainEvent;
import com.wiseconsult.domain.consultant.ConsultantId;
import com.wiseconsult.domain.consultant.Skill;
import com.wiseconsult.domain.consultant.SkillCategory;

import java.time.LocalDateTime;

/**
 * 技能添加领域事件
 * 
 * 【业务场景】：
 * 当咨询师添加新技能时发布此事件
 * 用于更新技能索引、重新计算匹配度、通知相关项目等
 * 
 * TODO 1: 实现技能添加事件
 * 
 * 用途：
 * - 更新搜索索引
 * - 重新计算项目匹配度
 * - 通知项目经理有新的候选人
 * - 更新咨询师能力档案
 * 
 * @param consultantId 咨询师ID
 * @param skill 添加的技能
 * @param occurredOn 事件发生时间
 */
public record SkillAddedEvent(
    ConsultantId consultantId,
    Skill skill,
    LocalDateTime occurredOn
) implements DomainEvent {
    
    /**
     * TODO 2: 实现紧凑构造函数
     * 
     * 验证规则：
     * 1. 咨询师ID不能为null
     * 2. 技能不能为null
     * 3. 发生时间不能为null
     */
    public SkillAddedEvent {
        // TODO: 实现事件验证逻辑
    }
    
    /**
     * TODO 3: 实现静态工厂方法 - now()
     * 
     * @param consultantId 咨询师ID
     * @param skill 技能
     * @return 技能添加事件
     */
    public static SkillAddedEvent now(ConsultantId consultantId, Skill skill) {
        // TODO: 实现事件创建逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 4: 实现业务行为 - getSkillCategory()
     * 
     * 获取技能类别
     * 
     * @return 技能类别
     */
    public SkillCategory getSkillCategory() {
        // TODO: 实现获取技能类别逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 5: 实现业务行为 - getSkillName()
     * 
     * 获取技能名称
     * 
     * @return 技能名称
     */
    public String getSkillName() {
        // TODO: 实现获取技能名称逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 6: 实现业务行为 - isHighDemandSkill()
     * 
     * 判断是否为高需求技能
     * 
     * @return 如果是高需求技能返回true
     */
    public boolean isHighDemandSkill() {
        // TODO: 实现高需求技能判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 7: 实现DomainEvent接口方法
     */
    @Override
    public String getEventType() {
        // TODO: 实现获取事件类型逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 8: 重写toString方法
     */
    @Override
    public String toString() {
        // TODO: 实现toString方法
        return String.format("SkillAddedEvent{consultantId=%s, skill=%s, occurredOn=%s}", 
                           consultantId, skill, occurredOn);
    }
}