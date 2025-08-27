package com.wiseconsult.application.task.command;

import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.user.UserId;
import lombok.Builder;
import lombok.Getter;

/**
 * 分配任务命令
 * 
 * TODO: 实现分配任务命令的完整功能
 */
@Getter
@Builder
public final class AssignTaskCommand {
    
    private final TaskId taskId;
    private final UserId newAssigneeId;
    private final UserId assignedBy;
    private final String reason;
    
    // TODO: 实现验证和业务方法
}