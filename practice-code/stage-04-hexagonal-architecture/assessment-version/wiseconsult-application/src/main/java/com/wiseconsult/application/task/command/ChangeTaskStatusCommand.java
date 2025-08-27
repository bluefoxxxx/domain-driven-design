package com.wiseconsult.application.task.command;

import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.task.TaskStatus;
import com.wiseconsult.domain.user.UserId;
import lombok.Builder;
import lombok.Getter;

/**
 * 变更任务状态命令
 * 
 * 封装任务状态变更操作所需的参数。
 * 状态变更是任务管理中的核心操作，需要严格的权限控制和业务规则验证。
 * 
 * 学习要点：
 * 1. 状态变更操作的封装
 * 2. 审计信息的记录
 * 3. 业务规则验证
 * 4. 操作原因的重要性
 * 
 * TODO: 实现状态变更命令的完整功能
 */
@Getter
@Builder
public final class ChangeTaskStatusCommand {
    
    /**
     * 任务ID
     */
    private final TaskId taskId;
    
    /**
     * 目标状态
     */
    private final TaskStatus newStatus;
    
    /**
     * 状态变更操作者ID
     */
    private final UserId changedBy;
    
    /**
     * 状态变更原因
     */
    private final String reason;
    
    /**
     * 是否强制变更（跳过某些业务规则检查）
     */
    @Builder.Default
    private final boolean forceChange = false;
    
    /**
     * TODO: 实现验证方法
     */
    private void validate() {
        // TODO: 实现状态变更命令验证逻辑
        throw new UnsupportedOperationException("请实现状态变更命令验证逻辑");
    }
}