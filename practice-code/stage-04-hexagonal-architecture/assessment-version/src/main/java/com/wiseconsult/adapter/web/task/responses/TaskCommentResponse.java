package com.wiseconsult.adapter.web.task.responses;

import com.wiseconsult.application.task.dto.TaskCommentDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.Instant;

/**
 * 任务评论响应对象
 * 
 * 封装返回给前端的任务评论信息。
 */
@Builder
@Schema(description = "任务评论响应")
public record TaskCommentResponse(
    
    @Schema(description = "评论内容", example = "这个任务需要注意数据安全")
    String content,
    
    @Schema(description = "评论作者ID", example = "550e8400-e29b-41d4-a716-446655440000")
    String authorId,
    
    @Schema(description = "创建时间", example = "2025-01-12T10:30:00Z")
    Instant createdAt,
    
    @Schema(description = "友好时间显示", example = "2小时前")
    String timeAgo,
    
    @Schema(description = "是否为系统评论", example = "false")
    boolean isSystemComment,
    
    @Schema(description = "评论类型", example = "普通")
    String commentType,
    
    @Schema(description = "评论预览", example = "这个任务需要注意数据安全")
    String preview
    
) {
    
    /**
     * 从TaskCommentDto转换为TaskCommentResponse
     * 
     * @param dto 任务评论DTO
     * @return 任务评论响应对象
     */
    public static TaskCommentResponse from(TaskCommentDto dto) {
        return TaskCommentResponse.builder()
            .content(dto.content())
            .authorId(dto.authorId())
            .createdAt(dto.createdAt())
            .timeAgo(dto.timeAgo())
            .isSystemComment(dto.isSystemComment())
            .commentType(dto.commentType())
            .preview(dto.getPreview())
            .build();
    }
    
    /**
     * 检查评论是否包含提及
     * 
     * @return 如果包含@提及返回true
     */
    public boolean hasMentions() {
        return content != null && content.contains("@");
    }
    
    /**
     * 获取指定长度的预览文本
     * 
     * @param maxLength 最大长度
     * @return 预览文本
     */
    public String getPreview(int maxLength) {
        if (content == null) {
            return "";
        }
        
        if (content.length() <= maxLength) {
            return content;
        }
        
        return content.substring(0, maxLength - 3) + "...";
    }
}