package com.wiseconsult.application.task.dto;

import lombok.Builder;

import java.time.Instant;

/**
 * 任务评论数据传输对象
 * 
 * 用于传输任务评论的相关信息。
 */
@Builder
public record TaskCommentDto(
    
    /**
     * 评论内容
     */
    String content,
    
    /**
     * 评论作者ID
     */
    String authorId,
    
    /**
     * 创建时间
     */
    Instant createdAt,
    
    /**
     * 友好时间显示
     */
    String timeAgo,
    
    /**
     * 是否为系统评论
     */
    boolean isSystemComment,
    
    /**
     * 评论类型
     */
    String commentType
    
) {
    
    /**
     * 检查评论是否包含提及
     * 
     * @return 如果包含@提及返回true
     */
    public boolean hasMentions() {
        return content != null && content.contains("@");
    }
    
    /**
     * 获取评论预览（限制长度）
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
    
    /**
     * 获取默认预览（50字符）
     * 
     * @return 预览文本
     */
    public String getPreview() {
        return getPreview(50);
    }
}