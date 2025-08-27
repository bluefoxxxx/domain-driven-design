package com.wiseconsult.application.task.command;

import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.user.UserId;
import lombok.Builder;
import lombok.Getter;

/**
 * 添加任务评论命令
 * 
 * TODO: 实现添加评论命令的完整功能
 */
@Getter
@Builder
public final class AddTaskCommentCommand {
    
    private final TaskId taskId;
    private final String content;
    private final UserId commentBy;
    
    // TODO: 实现验证和业务方法
}