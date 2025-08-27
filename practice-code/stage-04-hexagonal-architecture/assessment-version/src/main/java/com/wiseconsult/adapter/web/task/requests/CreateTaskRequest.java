package com.wiseconsult.adapter.web.task.requests;

import com.wiseconsult.domain.task.Priority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 创建任务请求对象
 * 
 * 封装HTTP请求中创建任务所需的参数。
 * 包含验证注解确保数据完整性。
 */
@Builder
@Schema(description = "创建任务请求")
public record CreateTaskRequest(
    
    @NotBlank(message = "任务标题不能为空")
    @Size(min = 3, max = 200, message = "任务标题长度必须在3-200个字符之间")
    @Schema(description = "任务标题", example = "实现用户登录功能")
    String title,
    
    @Size(max = 2000, message = "任务描述长度不能超过2000个字符")
    @Schema(description = "任务描述", example = "实现基于JWT的用户登录认证功能，包括前端页面和后端API")
    String description,
    
    @NotNull(message = "任务优先级不能为空")
    @Schema(description = "任务优先级", example = "HIGH")
    Priority priority,
    
    @NotBlank(message = "分配用户ID不能为空")
    @Schema(description = "分配用户ID", example = "550e8400-e29b-41d4-a716-446655440000")
    String assigneeId,
    
    @NotBlank(message = "项目ID不能为空")
    @Schema(description = "项目ID", example = "660e8400-e29b-41d4-a716-446655440000")
    String projectId,
    
    @Schema(description = "任务截止时间", example = "2025-01-15T18:00:00")
    LocalDateTime deadline,
    
    @Schema(description = "估算工作量（小时）", example = "8.0")
    Double estimatedHours
    
) {
    
    /**
     * 检查是否设置了截止时间
     * 
     * @return 如果设置了截止时间返回true
     */
    public boolean hasDeadline() {
        return deadline != null;
    }
    
    /**
     * 检查是否设置了估算工作量
     * 
     * @return 如果设置了估算工作量返回true
     */
    public boolean hasEstimatedHours() {
        return estimatedHours != null && estimatedHours > 0;
    }
    
    /**
     * 检查是否有描述内容
     * 
     * @return 如果有描述内容返回true
     */
    public boolean hasDescription() {
        return description != null && !description.trim().isEmpty();
    }
    
    /**
     * 获取清理后的描述内容
     * 
     * @return 清理后的描述，如果为空返回null
     */
    public String getCleanDescription() {
        if (description == null || description.trim().isEmpty()) {
            return null;
        }
        return description.trim();
    }
}