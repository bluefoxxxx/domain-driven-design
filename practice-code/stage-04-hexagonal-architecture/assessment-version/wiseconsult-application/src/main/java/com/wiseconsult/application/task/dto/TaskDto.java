package com.wiseconsult.application.task.dto;

import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.task.TaskStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务数据传输对象
 * 
 * 用于在应用层向外部传输任务数据。
 * DTO与领域对象分离，提供稳定的对外接口。
 * 
 * 学习要点：
 * 1. DTO的设计原则和职责
 * 2. 领域对象与DTO的转换
 * 3. 数据展示的优化
 * 4. 版本兼容性的考虑
 * 
 * TODO: 实现任务DTO的完整功能
 */
@Getter
@Builder
public final class TaskDto {
    
    /**
     * 任务ID
     */
    private final String id;
    
    /**
     * 任务标题
     */
    private final String title;
    
    /**
     * 任务描述
     */
    private final String description;
    
    /**
     * 任务优先级
     */
    private final Priority priority;
    
    /**
     * 任务状态
     */
    private final TaskStatus status;
    
    /**
     * 任务负责人ID
     */
    private final String assigneeId;
    
    /**
     * 所属项目ID
     */
    private final String projectId;
    
    /**
     * 任务截止时间
     */
    private final LocalDateTime deadline;
    
    /**
     * 是否为硬性截止时间
     */
    private final boolean isHardDeadline;
    
    /**
     * 任务创建者ID
     */
    private final String createdBy;
    
    /**
     * 任务创建时间
     */
    private final Instant createdAt;
    
    /**
     * 任务更新时间
     */
    private final Instant updatedAt;
    
    /**
     * 任务完成时间
     */
    private final Instant completedAt;
    
    /**
     * 任务评论列表
     */
    private final List<TaskCommentDto> comments;
    
    /**
     * 任务标签列表
     */
    private final List<String> tags;
    
    /**
     * 预估工作时间（小时）
     */
    private final Integer estimatedHours;
    
    /**
     * 实际工作时间（小时）
     */
    private final Integer actualHours;
    
    /**
     * 任务进度百分比
     */
    private final int progressPercentage;
    
    /**
     * 是否逾期
     */
    private final boolean isOverdue;
    
    /**
     * 是否即将到期
     */
    private final boolean isDueSoon;
    
    /**
     * TODO: 实现静态工厂方法 - 从领域对象创建DTO
     * 
     * @param task 任务领域对象
     * @return 任务DTO
     */
    public static TaskDto fromDomain(com.wiseconsult.domain.task.Task task) {
        // TODO: 实现从领域对象创建DTO的逻辑
        throw new UnsupportedOperationException("请实现从领域对象创建DTO的逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否有评论
     * 
     * @return 如果有评论返回true
     */
    public boolean hasComments() {
        // TODO: 实现评论检查逻辑
        throw new UnsupportedOperationException("请实现评论检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取评论数量
     * 
     * @return 评论数量
     */
    public int getCommentCount() {
        // TODO: 实现评论数量计算逻辑
        throw new UnsupportedOperationException("请实现评论数量计算逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取工作量偏差百分比
     * 
     * @return 工作量偏差百分比
     */
    public Double getEffortVariancePercentage() {
        // TODO: 实现工作量偏差计算逻辑
        throw new UnsupportedOperationException("请实现工作量偏差计算逻辑");
    }
}