package com.wiseconsult.application.task.commands;

import com.wiseconsult.application.shared.Command;
import com.wiseconsult.domain.shared.UserId;
import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.task.ProjectId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 创建任务命令
 * 
 * 包含创建新任务所需的所有信息。
 * 使用Builder模式和验证注解确保数据的完整性。
 */
@Builder
public record CreateTaskCommand(
    
    /**
     * 任务标题
     */
    @NotBlank(message = "任务标题不能为空")
    @Size(min = 3, max = 200, message = "任务标题长度必须在3-200个字符之间")
    String title,
    
    /**
     * 任务描述（可选）
     */
    @Size(max = 2000, message = "任务描述长度不能超过2000个字符")
    String description,
    
    /**
     * 任务优先级
     */
    @NotNull(message = "任务优先级不能为空")
    Priority priority,
    
    /**
     * 分配给的用户ID
     */
    @NotNull(message = "分配用户ID不能为空")
    UserId assigneeId,
    
    /**
     * 所属项目ID
     */
    @NotNull(message = "项目ID不能为空")
    ProjectId projectId,
    
    /**
     * 截止时间（可选）
     */
    LocalDateTime deadline,
    
    /**
     * 创建者用户ID
     */
    @NotNull(message = "创建者ID不能为空")
    UserId createdBy,
    
    /**
     * 估算工作量（小时，可选）
     */
    Double estimatedHours
    
) implements Command {
    
    /**
     * 验证命令的业务规则
     * 
     * @return 如果命令符合业务规则返回true
     */
    @Override
    public boolean isValid() {
        // 基础验证（注解验证）会在框架层处理
        // 这里添加复杂的业务规则验证
        
        // 验证截止时间不能是过去时间
        if (deadline != null && deadline.isBefore(LocalDateTime.now())) {
            return false;
        }
        
        // 验证估算工作量为正数
        if (estimatedHours != null && estimatedHours <= 0) {
            return false;
        }
        
        return true;
    }
    
    /**
     * 获取命令的唯一标识符
     * 
     * @return 基于关键字段的哈希值
     */
    @Override
    public String getCommandId() {
        return String.format("CreateTask_%s_%s_%d", 
            projectId.asString(), 
            createdBy.asString(), 
            System.currentTimeMillis());
    }
    
    /**
     * 检查任务是否有截止时间
     * 
     * @return 如果设置了截止时间返回true
     */
    public boolean hasDeadline() {
        return deadline != null;
    }
    
    /**
     * 检查任务是否设置了估算工作量
     * 
     * @return 如果设置了估算工作量返回true
     */
    public boolean hasEstimatedHours() {
        return estimatedHours != null;
    }
    
    /**
     * 检查是否为高优先级任务
     * 
     * @return 如果是高优先级任务返回true
     */
    public boolean isHighPriorityTask() {
        return priority != null && priority.isHigh();
    }
    
    /**
     * 检查是否为自分配任务（创建者即分配者）
     * 
     * @return 如果是自分配任务返回true
     */
    public boolean isSelfAssigned() {
        return createdBy != null && createdBy.equals(assigneeId);
    }
    
    /**
     * 获取描述内容，如果为空返回默认值
     * 
     * @return 描述内容或默认值
     */
    public String getDescriptionOrDefault() {
        return (description != null && !description.trim().isEmpty()) ? 
            description.trim() : "无详细描述";
    }
    
    /**
     * 创建命令的摘要信息
     * 
     * @return 命令摘要字符串
     */
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("创建任务: %s", title));
        sb.append(String.format(" | 优先级: %s", priority.getDisplayName()));
        sb.append(String.format(" | 分配给: %s", assigneeId.asString()));
        sb.append(String.format(" | 项目: %s", projectId.asString()));
        
        if (hasDeadline()) {
            sb.append(String.format(" | 截止时间: %s", deadline));
        }
        
        if (hasEstimatedHours()) {
            sb.append(String.format(" | 预估: %.1f小时", estimatedHours));
        }
        
        return sb.toString();
    }
}