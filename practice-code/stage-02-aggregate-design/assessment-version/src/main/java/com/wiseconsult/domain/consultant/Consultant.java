package com.wiseconsult.domain.consultant;

import com.ddd.framework.domain.DomainEvent;
import com.wiseconsult.domain.shared.AggregateRoot;
import com.wiseconsult.domain.shared.PersonName;
import com.wiseconsult.domain.shared.Email;
import com.wiseconsult.domain.shared.PhoneNumber;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 咨询师聚合根
 * 
 * 【业务背景】：
 * 咨询师是WiseConsult平台的核心资源，负责为客户提供数字化转型咨询服务。
 * 每个咨询师都有其专业技能、经验水平、可用性状态等核心属性。
 * 
 * 【聚合边界】：
 * - 聚合根：Consultant（咨询师）
 * - 实体：无（使用值对象组合）
 * - 值对象：PersonName、Email、PhoneNumber、Skill等
 * 
 * TODO 1: 实现咨询师聚合根
 * 
 * 核心属性：
 * - id: ConsultantId (咨询师标识)
 * - personalInfo: ConsultantPersonalInfo (个人信息)
 * - skills: Set<Skill> (技能集合)
 * - experienceLevel: ExperienceLevel (经验等级)  
 * - status: ConsultantStatus (状态)
 * - joinDate: LocalDate (入职日期)
 * - lastActiveDate: LocalDateTime (最后活跃时间)
 * 
 * 【学习重点】：
 * 1. 如何设计聚合根的业务行为
 * 2. 如何管理聚合内的值对象集合
 * 3. 如何发布领域事件
 * 4. 如何实现业务不变性验证
 */
public class Consultant extends AggregateRoot<ConsultantId> {
    
    // TODO 2: 定义聚合属性
    // 提示：使用private final确保不可变性，通过业务方法修改状态
    
    /**
     * TODO 3: 实现构造函数
     * 
     * @param id 咨询师ID
     * @param personalInfo 个人信息
     * @param experienceLevel 经验等级
     */
    private Consultant(ConsultantId id, ConsultantPersonalInfo personalInfo, ExperienceLevel experienceLevel) {
        // TODO: 实现构造函数逻辑
        super(id);
        // TODO: 初始化属性和发布创建事件
    }
    
    /**
     * TODO 4: 实现静态工厂方法 - create()
     * 
     * 创建新的咨询师
     * 
     * @param personalInfo 个人信息
     * @param initialSkills 初始技能集合
     * @param experienceLevel 经验等级
     * @return 新创建的咨询师
     */
    public static Consultant create(ConsultantPersonalInfo personalInfo, 
                                  Set<Skill> initialSkills,
                                  ExperienceLevel experienceLevel) {
        // TODO: 实现咨询师创建逻辑
        // 提示：1. 参数验证 2. 创建咨询师 3. 发布ConsultantCreated事件
        return null; // 替换为实际实现
    }
    
    // TODO 5: 实现getter方法（只读访问）
    // - getPersonalInfo()
    // - getSkills()
    // - getExperienceLevel()  
    // - getStatus()
    // - getJoinDate()
    // - getLastActiveDate()
    
    /**
     * TODO 6: 实现业务行为 - addSkill()
     * 
     * 添加新技能
     * 
     * @param skill 新技能
     * @throws IllegalArgumentException 如果技能已存在
     */
    public void addSkill(Skill skill) {
        // TODO: 实现添加技能逻辑
        // 提示：1. 验证技能不重复 2. 添加到技能集合 3. 发布SkillAdded事件
    }
    
    /**
     * TODO 7: 实现业务行为 - removeSkill()
     * 
     * 移除技能
     * 
     * @param skillName 技能名称
     * @throws IllegalArgumentException 如果技能不存在
     */
    public void removeSkill(String skillName) {
        // TODO: 实现移除技能逻辑
        // 提示：1. 验证技能存在 2. 从集合中移除 3. 发布SkillRemoved事件
    }
    
    /**
     * TODO 8: 实现业务行为 - updateExperienceLevel()
     * 
     * 更新经验级别（通常用于晋升）
     * 
     * @param newLevel 新的经验级别
     * @param reason 级别变更原因
     * @throws IllegalArgumentException 如果级别降低
     */
    public void updateExperienceLevel(ExperienceLevel newLevel, String reason) {
        // TODO: 实现经验级别更新逻辑
        // 提示：1. 验证不能降级 2. 更新级别 3. 发布ExperienceLevelUpdated事件
    }
    
    /**
     * TODO 9: 实现业务行为 - activate()
     * 
     * 激活咨询师（可接受项目分配）
     */
    public void activate() {
        // TODO: 实现激活逻辑
        // 提示：1. 检查当前状态 2. 更改为ACTIVE状态 3. 发布ConsultantActivated事件
    }
    
    /**
     * TODO 10: 实现业务行为 - deactivate()
     * 
     * 停用咨询师（暂停接受新项目）
     * 
     * @param reason 停用原因
     */
    public void deactivate(String reason) {
        // TODO: 实现停用逻辑
        // 提示：1. 更改为INACTIVE状态 2. 发布ConsultantDeactivated事件
    }
    
    /**
     * TODO 11: 实现业务行为 - suspend()
     * 
     * 暂停咨询师（违规处理）
     * 
     * @param reason 暂停原因
     * @param suspendUntil 暂停截止时间
     */
    public void suspend(String reason, LocalDateTime suspendUntil) {
        // TODO: 实现暂停逻辑
        // 提示：1. 更改为SUSPENDED状态 2. 记录暂停信息 3. 发布ConsultantSuspended事件
    }
    
    /**
     * TODO 12: 实现业务行为 - hasSkill()
     * 
     * 检查是否具备指定技能
     * 
     * @param skillName 技能名称
     * @return 如果具备技能返回true
     */
    public boolean hasSkill(String skillName) {
        // TODO: 实现技能检查逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 13: 实现业务行为 - hasSkillInCategory()
     * 
     * 检查是否具备指定类别的技能
     * 
     * @param category 技能类别
     * @return 如果具备该类别技能返回true
     */
    public boolean hasSkillInCategory(SkillCategory category) {
        // TODO: 实现类别技能检查逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 14: 实现业务行为 - getSkillsInCategory()
     * 
     * 获取指定类别的所有技能
     * 
     * @param category 技能类别
     * @return 该类别的技能列表
     */
    public List<Skill> getSkillsInCategory(SkillCategory category) {
        // TODO: 实现获取类别技能逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 15: 实现业务行为 - calculateSkillMatchScore()
     * 
     * 计算与项目需求的技能匹配度
     * 
     * @param requiredSkills 项目所需技能
     * @return 匹配度评分(0-1)
     */
    public double calculateSkillMatchScore(Set<String> requiredSkills) {
        // TODO: 实现技能匹配度计算逻辑
        return 0.0; // 替换为实际实现
    }
    
    /**
     * TODO 16: 实现业务行为 - isAvailableForProject()
     * 
     * 检查是否可用于新项目
     * 
     * @return 如果可用返回true
     */
    public boolean isAvailableForProject() {
        // TODO: 实现可用性检查逻辑
        // 提示：检查状态、当前项目负载等
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 17: 实现业务行为 - updateLastActiveDate()
     * 
     * 更新最后活跃时间
     */
    public void updateLastActiveDate() {
        // TODO: 实现更新活跃时间逻辑
    }
    
    /**
     * TODO 18: 实现业务行为 - getYearsOfExperience()
     * 
     * 计算工作年限
     * 
     * @return 从入职到现在的年限
     */
    public int getYearsOfExperience() {
        // TODO: 实现工作年限计算逻辑
        return 0; // 替换为实际实现
    }
    
    /**
     * TODO 19: 重写validateInvariants方法
     * 
     * 验证聚合的业务不变性
     */
    @Override
    protected void validateInvariants() {
        super.validateInvariants();
        
        // TODO: 实现咨询师特定的业务规则验证
        // 提示：
        // 1. 个人信息不能为null
        // 2. 至少要有一项技能（除非是新注册的咨询师）
        // 3. 经验等级不能为null
        // 4. 状态不能为null
        // 5. 入职日期不能晚于今天
        // 6. 如果状态是SUSPENDED，必须有暂停信息
    }
    
    /**
     * TODO 20: 重写toString方法
     */
    @Override
    public String toString() {
        // TODO: 实现toString方法
        return String.format("Consultant{id=%s, name=%s, level=%s, status=%s}", 
                           getId(), 
                           "personalInfo.getName()", // 待实现后替换
                           "experienceLevel", // 待实现后替换  
                           "status"); // 待实现后替换
    }
}

/**
 * TODO 21: 定义咨询师个人信息值对象
 * 
 * 个人基本信息的封装
 */
class ConsultantPersonalInfo {
    // TODO: 实现个人信息值对象
    // 包含：姓名、邮箱、电话、简介等
}

/**
 * TODO 22: 定义咨询师状态枚举  
 * 
 * 咨询师的生命周期状态
 */
enum ConsultantStatus {
    // TODO: 定义状态枚举
    // PENDING, ACTIVE, INACTIVE, SUSPENDED, TERMINATED
}