package com.wiseconsult.adapter.web.task.requests;

import com.wiseconsult.domain.task.Priority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 更新任务请求对象
 * 
 * 封装HTTP请求中更新任务所需的参数。
 * 所有字段都是可选的，只更新提供的字段。
 */
@Builder
@Schema(description = "更新任务请求")
public record UpdateTaskRequest(
    
    @Size(min = 3, max = 200, message = "任务标题长度必须在3-200个字符之间")
    @Schema(description = "任务标题", example = "实现用户登录功能（更新）")
    String title,
    
    @Size(max = 2000, message = "任务描述长度不能超过2000个字符")
    @Schema(description = "任务描述", example = "实现基于JWT的用户登录认证功能，包括前端页面和后端API（更新版本）")
    String description,
    
    @Schema(description = "任务优先级", example = "CRITICAL")
    Priority priority,
    
    @Schema(description = "任务截止时间", example = "2025-01-20T18:00:00")
    LocalDateTime deadline,
    
    @Schema(description = "估算工作量（小时）", example = "12.0")
    Double estimatedHours
    
) {
    
    /**
     * 检查是否要更新标题
     * 
     * @return 如果要更新标题返回true
     */
    public boolean shouldUpdateTitle() {
        return title != null && !title.trim().isEmpty();
    }
    
    /**
     * 检查是否要更新描述
     * 
     * @return 如果要更新描述返回true
     */
    public boolean shouldUpdateDescription() {
        return description != null;
    }
    
    /**
     * 检查是否要更新优先级
     * 
     * @return 如果要更新优先级返回true
     */
    public boolean shouldUpdatePriority() {
        return priority != null;
    }
    
    /**
     * 检查是否要更新截止时间
     * 
     * @return 如果要更新截止时间返回true
     */
    public boolean shouldUpdateDeadline() {
        return deadline != null;
    }
    
    /**
     * 检查是否要更新估算工作量
     * 
     * @return 如果要更新估算工作量返回true
     */
    public boolean shouldUpdateEstimatedHours() {
        return estimatedHours != null;
    }
    
    /**
     * 检查是否有任何更新
     * 
     * @return 如果有任何字段需要更新返回true
     */
    public boolean hasAnyUpdate() {
        return shouldUpdateTitle() || 
               shouldUpdateDescription() || 
               shouldUpdatePriority() || 
               shouldUpdateDeadline() || 
               shouldUpdateEstimatedHours();
    }
    
    /**
     * 获取清理后的标题
     * 
     * @return 清理后的标题
     */
    public String getCleanTitle() {
        return title != null ? title.trim() : null;
    }
    
    /**
     * 获取清理后的描述
     * 
     * @return 清理后的描述
     */
    public String getCleanDescription() {
        return description != null ? description.trim() : null;
    }
}