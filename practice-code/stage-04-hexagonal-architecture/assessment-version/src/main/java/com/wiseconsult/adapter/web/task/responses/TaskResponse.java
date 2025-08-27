package com.wiseconsult.adapter.web.task.responses;

import com.wiseconsult.application.task.dto.TaskDto;
import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.task.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务响应对象
 * 
 * 封装返回给前端的任务信息。
 * 包含任务的所有展示数据和状态信息。
 */
@Builder
@Schema(description = "任务响应")
public record TaskResponse(
    
    @Schema(description = "任务ID", example = "550e8400-e29b-41d4-a716-446655440000")
    String id,
    
    @Schema(description = "任务标题", example = "实现用户登录功能")
    String title,
    
    @Schema(description = "任务描述", example = "实现基于JWT的用户登录认证功能")
    String description,
    
    @Schema(description = "任务状态", example = "IN_PROGRESS")
    TaskStatus status,
    
    @Schema(description = "任务状态显示名称", example = "进行中")
    String statusDisplayName,
    
    @Schema(description = "任务状态图标", example = "play-circle")
    String statusIcon,
    
    @Schema(description = "任务状态CSS样式", example = "status-in-progress")
    String statusCssClass,
    
    @Schema(description = "任务优先级", example = "HIGH")
    Priority priority,
    
    @Schema(description = "任务优先级显示名称", example = "高")
    String priorityDisplayName,
    
    @Schema(description = "任务优先级图标", example = "arrow-up")
    String priorityIcon,
    
    @Schema(description = "任务优先级CSS样式", example = "priority-high")
    String priorityCssClass,
    
    @Schema(description = "分配用户ID", example = "660e8400-e29b-41d4-a716-446655440000")
    String assigneeId,
    
    @Schema(description = "项目ID", example = "770e8400-e29b-41d4-a716-446655440000")
    String projectId,
    
    @Schema(description = "创建者ID", example = "880e8400-e29b-41d4-a716-446655440000")
    String createdBy,
    
    @Schema(description = "任务截止时间", example = "2025-01-15T18:00:00")
    LocalDateTime deadline,
    
    @Schema(description = "截止时间友好显示", example = "3天后")
    String deadlineFriendly,
    
    @Schema(description = "是否已过期", example = "false")
    boolean isOverdue,
    
    @Schema(description = "是否即将到期", example = "true")
    boolean isDueSoon,
    
    @Schema(description = "估算工作量（小时）", example = "8.0")
    Double estimatedHours,
    
    @Schema(description = "实际工作量（小时）", example = "10.0")
    Double actualHours,
    
    @Schema(description = "工作量偏差（小时）", example = "2.0")
    Double hoursVariance,
    
    @Schema(description = "工作量偏差率（百分比）", example = "25.0")
    Double hoursVariancePercentage,
    
    @Schema(description = "工作量偏差显示", example = "超时 2.0小时")
    String hoursVarianceDisplay,
    
    @Schema(description = "任务进度百分比", example = "75")
    int progressPercentage,
    
    @Schema(description = "进度条CSS样式", example = "progress-bar-warning")
    String progressBarClass,
    
    @Schema(description = "任务评论列表")
    List<TaskCommentResponse> comments,
    
    @Schema(description = "评论数量", example = "3")
    int commentCount,
    
    @Schema(description = "创建时间", example = "2025-01-10T09:00:00Z")
    Instant createdAt,
    
    @Schema(description = "最后更新时间", example = "2025-01-12T14:30:00Z")
    Instant updatedAt,
    
    @Schema(description = "是否为新任务", example = "false")
    boolean isNew,
    
    @Schema(description = "任务摘要信息", example = "[550e8400] 实现用户登录功能 - 进行中")
    String summary
    
) {
    
    /**
     * 从TaskDto转换为TaskResponse
     * 
     * @param dto 任务DTO
     * @return 任务响应对象
     */
    public static TaskResponse from(TaskDto dto) {
        return TaskResponse.builder()
            .id(dto.id())
            .title(dto.title())
            .description(dto.description())
            .status(dto.status())
            .statusDisplayName(dto.statusDisplayName())
            .statusIcon(dto.getStatusIcon())
            .statusCssClass(dto.getStatusCssClass())
            .priority(dto.priority())
            .priorityDisplayName(dto.priorityDisplayName())
            .priorityIcon(dto.getPriorityIcon())
            .priorityCssClass(dto.getPriorityCssClass())
            .assigneeId(dto.assigneeId())
            .projectId(dto.projectId())
            .createdBy(dto.createdBy())
            .deadline(dto.deadline())
            .deadlineFriendly(dto.deadlineFriendly())
            .isOverdue(dto.isOverdue())
            .isDueSoon(dto.isDueSoon())
            .estimatedHours(dto.estimatedHours())
            .actualHours(dto.actualHours())
            .hoursVariance(dto.hoursVariance())
            .hoursVariancePercentage(dto.hoursVariancePercentage())
            .hoursVarianceDisplay(dto.getHoursVarianceDisplay())
            .progressPercentage(dto.progressPercentage())
            .progressBarClass(dto.getProgressBarClass())
            .comments(dto.comments() != null ? 
                dto.comments().stream().map(TaskCommentResponse::from).toList() : List.of())
            .commentCount(dto.commentCount())
            .createdAt(dto.createdAt())
            .updatedAt(dto.updatedAt())
            .isNew(dto.isNew())
            .summary(dto.summary())
            .build();
    }
    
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
     * 检查任务是否为高优先级
     * 
     * @return 如果是高优先级任务返回true
     */
    public boolean isHighPriority() {
        return priority != null && priority.isHigh();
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
}