package com.wiseconsult.adapter.web.task.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务列表响应对象
 * 
 * 用于任务列表展示的轻量级响应对象。
 * 
 * TODO: 实现任务列表响应的完整功能
 */
@Data
@Builder
public class TaskListResponse {
    
    private String id;
    private String title;
    private String descriptionSummary;
    private String priority;
    private String status;
    private String assigneeId;
    private String projectId;
    private LocalDateTime deadline;
    private boolean isHardDeadline;
    private String createdBy;
    private Instant createdAt;
    private Instant updatedAt;
    private List<String> tags;
    private int commentCount;
    private int progressPercentage;
    private boolean isOverdue;
    private boolean isDueSoon;
    
    // TODO: 实现静态工厂方法
}