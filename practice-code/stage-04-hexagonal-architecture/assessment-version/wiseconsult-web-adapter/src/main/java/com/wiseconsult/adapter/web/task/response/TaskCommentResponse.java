package com.wiseconsult.adapter.web.task.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * 任务评论响应对象
 * 
 * TODO: 实现评论响应的完整功能
 */
@Data
@Builder
public class TaskCommentResponse {
    
    private String content;
    private String authorId;
    private Instant createdAt;
    private String type;
    private boolean isSystemComment;
    
    // TODO: 实现静态工厂方法
}