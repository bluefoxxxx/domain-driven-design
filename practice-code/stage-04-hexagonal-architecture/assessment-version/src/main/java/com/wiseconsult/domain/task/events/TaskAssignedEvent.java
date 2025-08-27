package com.wiseconsult.domain.task.events;

import com.wiseconsult.domain.shared.DomainEvent;
import com.wiseconsult.domain.shared.UserId;
import com.wiseconsult.domain.task.TaskId;
import lombok.Getter;

/**
 * 任务分配事件
 * 
 * 当任务被重新分配给其他用户时发布此事件。
 * 支持通知系统和工作负载统计。
 */
@Getter
public final class TaskAssignedEvent extends DomainEvent {
    
    /**
     * 任务ID
     */
    private final TaskId taskId;
    
    /**
     * 原分配用户ID（可能为空，表示首次分配）
     */
    private final UserId fromAssigneeId;
    
    /**
     * 新分配用户ID
     */
    private final UserId toAssigneeId;
    
    /**
     * 分配操作者ID
     */
    private final UserId assignedBy;
    
    /**
     * 分配原因
     */
    private final String reason;
    
    /**
     * 构造函数
     * 
     * @param taskId 任务ID
     * @param fromAssigneeId 原分配用户ID
     * @param toAssigneeId 新分配用户ID
     * @param assignedBy 分配操作者ID
     * @param reason 分配原因
     */
    public TaskAssignedEvent(TaskId taskId, UserId fromAssigneeId, UserId toAssigneeId,
                            UserId assignedBy, String reason) {
        super(1);
        this.taskId = taskId;
        this.fromAssigneeId = fromAssigneeId;
        this.toAssigneeId = toAssigneeId;
        this.assignedBy = assignedBy;
        this.reason = reason;
    }
    
    /**
     * 构造函数（无分配原因）
     * 
     * @param taskId 任务ID
     * @param fromAssigneeId 原分配用户ID
     * @param toAssigneeId 新分配用户ID
     * @param assignedBy 分配操作者ID
     */
    public TaskAssignedEvent(TaskId taskId, UserId fromAssigneeId, UserId toAssigneeId,
                            UserId assignedBy) {
        this(taskId, fromAssigneeId, toAssigneeId, assignedBy, null);
    }
    
    /**
     * 检查是否为首次分配
     * 
     * @return 如果是首次分配返回true
     */
    public boolean isInitialAssignment() {
        return fromAssigneeId == null;
    }
    
    /**
     * 检查是否为重新分配
     * 
     * @return 如果是重新分配返回true
     */
    public boolean isReassignment() {
        return fromAssigneeId != null;
    }
    
    /**
     * 检查是否为自我分配
     * 
     * @return 如果分配给自己返回true
     */
    public boolean isSelfAssignment() {
        return toAssigneeId.equals(assignedBy);
    }
    
    /**
     * 检查是否分配给指定用户
     * 
     * @param userId 用户ID
     * @return 如果分配给指定用户返回true
     */
    public boolean isAssignedTo(UserId userId) {
        return toAssigneeId.equals(userId);
    }
    
    /**
     * 检查是否从指定用户处移除
     * 
     * @param userId 用户ID
     * @return 如果从指定用户处移除返回true
     */
    public boolean isRemovedFrom(UserId userId) {
        return fromAssigneeId != null && fromAssigneeId.equals(userId);
    }
    
    /**
     * 检查是否有分配原因
     * 
     * @return 如果有分配原因返回true
     */
    public boolean hasReason() {
        return reason != null && !reason.trim().isEmpty();
    }
    
    /**
     * 获取分配类型描述
     * 
     * @return 分配类型描述
     */
    public String getAssignmentType() {
        if (isInitialAssignment()) {
            return "首次分配";
        } else if (isSelfAssignment()) {
            return "自我分配";
        } else {
            return "重新分配";
        }
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("TaskAssignedEvent[taskId=%s, to=%s, by=%s, type=%s",
            taskId.asString(), toAssigneeId.asString(), assignedBy.asString(), 
            getAssignmentType()));
        
        if (fromAssigneeId != null) {
            sb.append(", from=").append(fromAssigneeId.asString());
        }
        
        if (hasReason()) {
            sb.append(", reason=").append(reason);
        }
        
        sb.append("]");
        return sb.toString();
    }
}