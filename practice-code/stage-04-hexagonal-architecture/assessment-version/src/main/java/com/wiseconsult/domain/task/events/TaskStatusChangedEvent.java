package com.wiseconsult.domain.task.events;

import com.wiseconsult.domain.shared.DomainEvent;
import com.wiseconsult.domain.shared.UserId;
import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.task.TaskStatus;
import lombok.Getter;

/**
 * 任务状态变更事件
 * 
 * 当任务状态发生变化时发布此事件。
 * 支持状态变更的审计和业务流程触发。
 */
@Getter
public final class TaskStatusChangedEvent extends DomainEvent {
    
    /**
     * 任务ID
     */
    private final TaskId taskId;
    
    /**
     * 原状态
     */
    private final TaskStatus fromStatus;
    
    /**
     * 新状态
     */
    private final TaskStatus toStatus;
    
    /**
     * 状态变更操作者ID
     */
    private final UserId changedBy;
    
    /**
     * 变更原因
     */
    private final String reason;
    
    /**
     * 构造函数
     * 
     * @param taskId 任务ID
     * @param fromStatus 原状态
     * @param toStatus 新状态
     * @param changedBy 操作者ID
     * @param reason 变更原因
     */
    public TaskStatusChangedEvent(TaskId taskId, TaskStatus fromStatus, TaskStatus toStatus,
                                 UserId changedBy, String reason) {
        super(1);
        this.taskId = taskId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.reason = reason;
    }
    
    /**
     * 构造函数（无变更原因）
     * 
     * @param taskId 任务ID
     * @param fromStatus 原状态
     * @param toStatus 新状态
     * @param changedBy 操作者ID
     */
    public TaskStatusChangedEvent(TaskId taskId, TaskStatus fromStatus, TaskStatus toStatus,
                                 UserId changedBy) {
        this(taskId, fromStatus, toStatus, changedBy, null);
    }
    
    /**
     * 检查是否为任务完成事件
     * 
     * @return 如果任务变为完成状态返回true
     */
    public boolean isTaskCompleted() {
        return toStatus == TaskStatus.COMPLETED;
    }
    
    /**
     * 检查是否为任务取消事件
     * 
     * @return 如果任务变为取消状态返回true
     */
    public boolean isTaskCancelled() {
        return toStatus == TaskStatus.CANCELLED;
    }
    
    /**
     * 检查是否为任务开始事件
     * 
     * @return 如果任务从待处理变为进行中返回true
     */
    public boolean isTaskStarted() {
        return fromStatus == TaskStatus.TODO && toStatus == TaskStatus.IN_PROGRESS;
    }
    
    /**
     * 检查是否为任务暂停事件
     * 
     * @return 如果任务变为暂停状态返回true
     */
    public boolean isTaskPaused() {
        return toStatus == TaskStatus.PAUSED;
    }
    
    /**
     * 检查是否为任务恢复事件
     * 
     * @return 如果任务从暂停状态恢复返回true
     */
    public boolean isTaskResumed() {
        return fromStatus == TaskStatus.PAUSED && toStatus == TaskStatus.IN_PROGRESS;
    }
    
    /**
     * 检查是否为提交审核事件
     * 
     * @return 如果任务提交审核返回true
     */
    public boolean isTaskSubmittedForReview() {
        return toStatus == TaskStatus.PENDING_REVIEW;
    }
    
    /**
     * 检查是否为审核拒绝事件
     * 
     * @return 如果任务审核被拒绝返回true
     */
    public boolean isTaskRejected() {
        return toStatus == TaskStatus.REVIEW_REJECTED;
    }
    
    /**
     * 检查是否为终止状态转换
     * 
     * @return 如果转换到终止状态返回true
     */
    public boolean isTerminalTransition() {
        return toStatus.isTerminalStatus();
    }
    
    /**
     * 检查是否有变更原因
     * 
     * @return 如果有变更原因返回true
     */
    public boolean hasReason() {
        return reason != null && !reason.trim().isEmpty();
    }
    
    /**
     * 获取状态变更的进度变化
     * 
     * @return 进度变化量（百分比）
     */
    public int getProgressChange() {
        return toStatus.getProgressPercentage() - fromStatus.getProgressPercentage();
    }
    
    /**
     * 检查是否为进度提升
     * 
     * @return 如果进度提升返回true
     */
    public boolean isProgressImprovement() {
        return getProgressChange() > 0;
    }
    
    /**
     * 检查是否为进度倒退
     * 
     * @return 如果进度倒退返回true
     */
    public boolean isProgressRegression() {
        return getProgressChange() < 0;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("TaskStatusChangedEvent[taskId=%s, from=%s, to=%s, changedBy=%s",
            taskId.asString(), fromStatus.getDisplayName(), toStatus.getDisplayName(), 
            changedBy.asString()));
        
        if (hasReason()) {
            sb.append(", reason=").append(reason);
        }
        
        sb.append("]");
        return sb.toString();
    }
}