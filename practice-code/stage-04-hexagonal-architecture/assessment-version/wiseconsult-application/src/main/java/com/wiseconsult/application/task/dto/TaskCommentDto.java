package com.wiseconsult.application.task.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/**
 * 任务评论数据传输对象
 * 
 * TODO: 实现任务评论DTO的完整功能
 */
@Getter
@Builder
public final class TaskCommentDto {
    
    private final String content;
    private final String authorId;
    private final Instant createdAt;
    private final String type;
    private final boolean isSystemComment;
    
    // TODO: 实现静态工厂方法和业务方法
}