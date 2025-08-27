package com.wiseconsult.application.task.command;

import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.user.UserId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 更新任务命令
 * 
 * TODO: 实现更新任务命令的完整功能
 */
@Getter
@Builder
public final class UpdateTaskCommand {
    
    private final TaskId taskId;
    private final String title;
    private final String description;
    private final Priority priority;
    private final LocalDateTime deadline;
    private final boolean isHardDeadline;
    private final UserId updatedBy;
    private final List<String> tags;
    private final Integer estimatedHours;
    
    // TODO: 实现验证和业务方法
}