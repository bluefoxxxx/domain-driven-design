package com.wiseconsult.domain.project.events;

import com.ddd.framework.domain.DomainEvent;
import com.wiseconsult.domain.project.ProjectId;
import com.wiseconsult.domain.consultant.ConsultantId;

import java.time.LocalDateTime;

/**
 * 咨询师分配到项目领域事件
 * 
 * 【业务场景】：
 * 当咨询师被分配到项目时发布此事件
 * 用于更新资源占用状态、通知相关人员、同步项目状态等
 * 
 * TODO 1: 实现咨询师分配事件
 * 
 * 用途：
 * - 更新咨询师可用性状态
 * - 通知项目经理和咨询师
 * - 记录资源分配历史
 * - 触发项目启动流程
 * 
 * @param projectId 项目ID
 * @param consultantId 咨询师ID
 * @param role 项目角色
 * @param assignmentDetails 分配详情
 * @param occurredOn 事件发生时间
 */
public record ConsultantAssignedToProjectEvent(
    ProjectId projectId,
    ConsultantId consultantId,
    String role,
    String assignmentDetails,
    LocalDateTime occurredOn
) implements DomainEvent {
    
    /**
     * TODO 2: 实现紧凑构造函数
     * 
     * 验证规则：
     * 1. 项目ID不能为null
     * 2. 咨询师ID不能为null
     * 3. 角色不能为空
     * 4. 分配详情不能为null（可以为空字符串）
     * 5. 发生时间不能为null
     */
    public ConsultantAssignedToProjectEvent {
        // TODO: 实现事件验证逻辑
    }
    
    /**
     * TODO 3: 实现静态工厂方法 - now()
     * 
     * @param projectId 项目ID
     * @param consultantId 咨询师ID
     * @param role 角色
     * @param assignmentDetails 分配详情
     * @return 咨询师分配事件
     */
    public static ConsultantAssignedToProjectEvent now(ProjectId projectId, ConsultantId consultantId,
                                                      String role, String assignmentDetails) {
        // TODO: 实现事件创建逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 4: 实现业务行为 - isLeadRole()
     * 
     * 判断是否为项目主导角色
     * 
     * @return 如果是主导角色返回true
     */
    public boolean isLeadRole() {
        // TODO: 实现主导角色判断逻辑
        // 提示：检查角色是否包含"Lead"、"Manager"、"主管"等关键词
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 5: 实现业务行为 - isTechnicalRole()
     * 
     * 判断是否为技术角色
     * 
     * @return 如果是技术角色返回true
     */
    public boolean isTechnicalRole() {
        // TODO: 实现技术角色判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 6: 实现业务行为 - isBusinessRole()
     * 
     * 判断是否为业务角色
     * 
     * @return 如果是业务角色返回true
     */
    public boolean isBusinessRole() {
        // TODO: 实现业务角色判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 7: 实现业务行为 - requiresNotification()
     * 
     * 判断是否需要发送通知
     * 
     * @return 如果需要通知返回true
     */
    public boolean requiresNotification() {
        // TODO: 实现通知需求判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 8: 实现DomainEvent接口方法
     */
    @Override
    public String getEventType() {
        // TODO: 实现获取事件类型逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 9: 重写toString方法
     */
    @Override
    public String toString() {
        // TODO: 实现toString方法
        return String.format("ConsultantAssignedToProjectEvent{projectId=%s, consultantId=%s, role=%s}", 
                           projectId, consultantId, role);
    }
}