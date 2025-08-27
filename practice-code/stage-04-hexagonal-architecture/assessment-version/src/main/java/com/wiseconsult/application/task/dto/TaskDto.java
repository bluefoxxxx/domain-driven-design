package com.wiseconsult.application.task.dto;

import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.task.TaskStatus;
import lombok.Builder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务数据传输对象
 * 
 * 用于在应用层和外部世界之间传输任务数据。
 * 包含任务的所有展示信息，但不包含业务行为。
 */
@Builder
public record TaskDto(
    
    /**
     * 任务ID
     */
    String id,
    
    /**
     * 任务标题
     */
    String title,
    
    /**
     * 任务描述
     */
    String description,
    
    /**
     * 任务状态
     */
    TaskStatus status,
    
    /**
     * 任务状态显示名称
     */
    String statusDisplayName,
    
    /**
     * 任务优先级
     */
    Priority priority,
    
    /**
     * 任务优先级显示名称
     */
    String priorityDisplayName,
    
    /**
     * 分配用户ID
     */
    String assigneeId,
    
    /**
     * 项目ID
     */
    String projectId,
    
    /**
     * 创建者ID
     */
    String createdBy,
    
    /**
     * 截止时间
     */
    LocalDateTime deadline,
    
    /**
     * 截止时间友好显示
     */
    String deadlineFriendly,
    
    /**
     * 是否已过期
     */
    boolean isOverdue,
    
    /**
     * 是否即将到期
     */
    boolean isDueSoon,
    
    /**
     * 估算工作量（小时）
     */
    Double estimatedHours,
    
    /**
     * 实际工作量（小时）
     */
    Double actualHours,
    
    /**
     * 工作量偏差（小时）
     */
    Double hoursVariance,
    
    /**
     * 工作量偏差率（百分比）
     */
    Double hoursVariancePercentage,
    
    /**
     * 任务进度百分比
     */
    int progressPercentage,
    
    /**
     * 任务评论列表
     */
    List<TaskCommentDto> comments,
    
    /**
     * 评论数量
     */
    int commentCount,
    
    /**
     * 创建时间
     */
    Instant createdAt,
    
    /**
     * 最后更新时间
     */
    Instant updatedAt,
    
    /**
     * 是否为新任务
     */
    boolean isNew,
    
    /**
     * 任务摘要信息
     */
    String summary
    
) {
    
    /**
     * 检查任务是否有截止时间
     * 
     * @return 如果有截止时间返回true
     */
    public boolean hasDeadline() {
        return deadline != null;
    }
    
    /**
     * 检查任务是否有描述
     * 
     * @return 如果有描述返回true
     */
    public boolean hasDescription() {
        return description != null && !description.trim().isEmpty();
    }
    
    /**
     * 检查任务是否有评论
     * 
     * @return 如果有评论返回true
     */
    public boolean hasComments() {
        return comments != null && !comments.isEmpty();
    }
    
    /**
     * 检查任务是否有工作量估算
     * 
     * @return 如果有工作量估算返回true
     */
    public boolean hasEstimatedHours() {
        return estimatedHours != null;
    }
    
    /**
     * 检查任务是否有实际工作量记录
     * 
     * @return 如果有实际工作量记录返回true
     */
    public boolean hasActualHours() {
        return actualHours != null;
    }
    
    /**
     * 检查任务是否超时完成
     * 
     * @return 如果实际工作量超过估算工作量返回true
     */
    public boolean isOverEstimated() {
        return hoursVariance != null && hoursVariance > 0;
    }
    
    /**
     * 检查任务是否为高优先级
     * 
     * @return 如果是高优先级任务返回true
     */
    public boolean isHighPriority() {
        return priority != null && priority.isHigh();
    }
    
    /**
     * 检查任务是否为关键优先级
     * 
     * @return 如果是关键优先级任务返回true
     */
    public boolean isCriticalPriority() {
        return priority != null && priority.isCritical();
    }
    
    /**
     * 检查任务是否为活跃状态
     * 
     * @return 如果是活跃状态返回true
     */
    public boolean isActive() {
        return status != null && status.isActiveStatus();
    }
    
    /**
     * 检查任务是否已完成
     * 
     * @return 如果已完成返回true
     */
    public boolean isCompleted() {
        return status != null && status.isCompleted();
    }
    
    /**
     * 检查任务是否已取消
     * 
     * @return 如果已取消返回true
     */
    public boolean isCancelled() {
        return status != null && status.isCancelled();
    }
    
    /**
     * 检查任务是否为终止状态
     * 
     * @return 如果是终止状态返回true
     */
    public boolean isTerminal() {
        return status != null && status.isTerminalStatus();
    }
    
    /**
     * 获取任务状态的CSS样式类
     * 
     * @return CSS样式类名
     */
    public String getStatusCssClass() {
        return status != null ? status.getColorClass() : "";
    }
    
    /**
     * 获取任务优先级的CSS样式类
     * 
     * @return CSS样式类名
     */
    public String getPriorityCssClass() {
        return priority != null ? priority.getCssClass() : "";
    }
    
    /**
     * 获取任务状态图标
     * 
     * @return 图标名称
     */
    public String getStatusIcon() {
        return status != null ? status.getIcon() : "";
    }
    
    /**
     * 获取任务优先级图标
     * 
     * @return 图标名称
     */
    public String getPriorityIcon() {
        return priority != null ? priority.getIcon() : "";
    }
    
    /**
     * 获取工作量偏差的显示文本
     * 
     * @return 偏差显示文本
     */
    public String getHoursVarianceDisplay() {
        if (hoursVariance == null) {
            return "无数据";
        }
        
        if (hoursVariance > 0) {
            return String.format("超时 %.1f小时", hoursVariance);
        } else if (hoursVariance < 0) {
            return String.format("提前 %.1f小时", Math.abs(hoursVariance));
        } else {
            return "准时完成";
        }
    }
    
    /**
     * 获取进度条样式类
     * 
     * @return 进度条CSS类名
     */
    public String getProgressBarClass() {
        if (progressPercentage >= 100) {
            return "progress-bar-success";
        } else if (progressPercentage >= 75) {
            return "progress-bar-info";
        } else if (progressPercentage >= 50) {
            return "progress-bar-warning";
        } else {
            return "progress-bar-danger";
        }
    }
    
    /**
     * 创建任务的简要展示信息
     * 
     * @return 任务简要信息
     */
    public String toBriefString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[%s] %s", id, title));
        sb.append(String.format(" - %s", statusDisplayName));
        if (hasDeadline()) {
            sb.append(String.format(" (截止: %s)", deadlineFriendly));
        }
        return sb.toString();
    }
}