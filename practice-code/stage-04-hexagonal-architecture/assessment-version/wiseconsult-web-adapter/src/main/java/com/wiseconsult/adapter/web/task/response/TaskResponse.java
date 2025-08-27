package com.wiseconsult.adapter.web.task.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务响应对象
 * 
 * 用于HTTP响应的任务数据传输对象。
 * 与应用层DTO分离，提供Web层的数据格式。
 * 
 * TODO: 实现任务响应的完整功能
 */
@Data
@Builder
public class TaskResponse {
    
    private String id;
    private String title;
    private String description;
    private String priority;
    private String status;
    private String assigneeId;
    private String projectId;
    private LocalDateTime deadline;
    private boolean isHardDeadline;
    private String createdBy;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant completedAt;
    private List<TaskCommentResponse> comments;
    private List<String> tags;
    private Integer estimatedHours;
    private Integer actualHours;
    private int progressPercentage;
    private boolean isOverdue;
    private boolean isDueSoon;
    
    // TODO: 实现静态工厂方法 - 从DTO转换
    public static TaskResponse fromDto(Object taskDto) {
        throw new UnsupportedOperationException("请实现从DTO转换为响应对象的逻辑");
    }
}