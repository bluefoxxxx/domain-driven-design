package com.wiseconsult.domain.project.events;

import com.ddd.framework.domain.DomainEvent;
import com.wiseconsult.domain.project.ProjectId;
import com.wiseconsult.domain.customer.CustomerId;
import com.wiseconsult.domain.project.ProjectComplexity;
import com.wiseconsult.domain.project.ProjectPriority;

import java.time.LocalDateTime;

/**
 * 项目创建领域事件
 * 
 * 【业务场景】：
 * 当客户提交新项目需求并成功创建项目时发布此事件
 * 其他聚合可以订阅此事件来执行相关业务操作
 * 
 * TODO 1: 实现项目创建事件
 * 
 * 用途：
 * - 通知销售团队有新项目机会
 * - 触发项目评估流程
 * - 创建项目跟踪记录
 * - 分配项目经理
 * 
 * @param projectId 项目ID
 * @param customerId 客户ID
 * @param projectTitle 项目标题
 * @param complexity 项目复杂度
 * @param priority 项目优先级
 * @param estimatedDuration 预估持续时间（天）
 * @param occurredOn 事件发生时间
 */
public record ProjectCreatedEvent(
    ProjectId projectId,
    CustomerId customerId,
    String projectTitle,
    ProjectComplexity complexity,
    ProjectPriority priority,
    int estimatedDuration,
    LocalDateTime occurredOn
) implements DomainEvent {
    
    /**
     * TODO 2: 实现紧凑构造函数
     * 
     * 验证规则：
     * 1. 项目ID不能为null
     * 2. 客户ID不能为null
     * 3. 项目标题不能为空
     * 4. 复杂度不能为null
     * 5. 优先级不能为null
     * 6. 预估持续时间必须大于0
     * 7. 发生时间不能为null
     */
    public ProjectCreatedEvent {
        // TODO: 实现事件验证逻辑
    }
    
    /**
     * TODO 3: 实现静态工厂方法 - now()
     * 
     * @param projectId 项目ID
     * @param customerId 客户ID
     * @param projectTitle 项目标题
     * @param complexity 复杂度
     * @param priority 优先级
     * @param estimatedDuration 预估时长
     * @return 项目创建事件
     */
    public static ProjectCreatedEvent now(ProjectId projectId, CustomerId customerId,
                                        String projectTitle, ProjectComplexity complexity,
                                        ProjectPriority priority, int estimatedDuration) {
        // TODO: 实现事件创建逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 4: 实现业务行为 - isHighPriorityProject()
     * 
     * 判断是否为高优先级项目
     * 
     * @return 如果是高优先级返回true
     */
    public boolean isHighPriorityProject() {
        // TODO: 实现高优先级判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 5: 实现业务行为 - isComplexProject()
     * 
     * 判断是否为复杂项目
     * 
     * @return 如果是复杂项目返回true
     */
    public boolean isComplexProject() {
        // TODO: 实现复杂项目判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 6: 实现业务行为 - needsSpecialAttention()
     * 
     * 判断是否需要特别关注（高优先级或高复杂度）
     * 
     * @return 如果需要特别关注返回true
     */
    public boolean needsSpecialAttention() {
        // TODO: 实现特别关注判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 7: 实现业务行为 - isLongTermProject()
     * 
     * 判断是否为长期项目
     * 
     * @return 如果是长期项目返回true
     */
    public boolean isLongTermProject() {
        // TODO: 实现长期项目判断逻辑
        // 提示：可以根据持续时间判断，比如超过90天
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
        return String.format("ProjectCreatedEvent{projectId=%s, customerId=%s, title=%s, complexity=%s}", 
                           projectId, customerId, projectTitle, complexity);
    }
}