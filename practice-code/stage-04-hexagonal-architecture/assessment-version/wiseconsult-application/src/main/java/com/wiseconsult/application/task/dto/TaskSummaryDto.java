package com.wiseconsult.application.task.dto;

import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.task.TaskStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务摘要数据传输对象
 * 
 * 用于列表展示的轻量级任务信息。
 * 不包含评论等详细数据，优化查询性能。
 * 
 * TODO: 实现任务摘要DTO的完整功能
 */
@Getter
@Builder
public final class TaskSummaryDto {
    
    private final String id;
    private final String title;
    private final String descriptionSummary;
    private final Priority priority;
    private final TaskStatus status;
    private final String assigneeId;
    private final String projectId;
    private final LocalDateTime deadline;
    private final boolean isHardDeadline;
    private final String createdBy;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final List<String> tags;
    private final int commentCount;
    private final int progressPercentage;
    private final boolean isOverdue;
    private final boolean isDueSoon;
    
    // TODO: 实现静态工厂方法和业务方法
}