package com.wiseconsult.domain.task.events;

import com.wiseconsult.domain.shared.DomainEvent;
import com.wiseconsult.domain.shared.UserId;
import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.task.ProjectId;
import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.task.TaskTitle;
import lombok.Getter;

/**
 * 任务创建事件
 * 
 * 当新任务被创建时发布此事件。
 * 其他限界上下文可以监听此事件来执行相应的业务逻辑。
 */
@Getter
public final class TaskCreatedEvent extends DomainEvent {
    
    /**
     * 任务ID
     */
    private final TaskId taskId;
    
    /**
     * 任务标题
     */
    private final TaskTitle title;
    
    /**
     * 任务优先级
     */
    private final Priority priority;
    
    /**
     * 分配给的用户ID
     */
    private final UserId assigneeId;
    
    /**
     * 所属项目ID
     */
    private final ProjectId projectId;
    
    /**
     * 任务创建者ID
     */
    private final UserId createdBy;
    
    /**
     * 构造函数
     * 
     * @param taskId 任务ID
     * @param title 任务标题
     * @param priority 任务优先级
     * @param assigneeId 分配给的用户ID
     * @param projectId 所属项目ID
     * @param createdBy 任务创建者ID
     */
    public TaskCreatedEvent(TaskId taskId, TaskTitle title, Priority priority, 
                           UserId assigneeId, ProjectId projectId, UserId createdBy) {
        super(1);
        this.taskId = taskId;
        this.title = title;
        this.priority = priority;
        this.assigneeId = assigneeId;
        this.projectId = projectId;
        this.createdBy = createdBy;
    }
    
    /**
     * 检查是否为高优先级任务
     * 
     * @return 如果是高优先级任务返回true
     */
    public boolean isHighPriorityTask() {
        return priority.isHigh();
    }
    
    /**
     * 检查任务是否分配给指定用户
     * 
     * @param userId 用户ID
     * @return 如果分配给指定用户返回true
     */
    public boolean isAssignedTo(UserId userId) {
        return assigneeId.equals(userId);
    }
    
    /**
     * 检查任务是否属于指定项目
     * 
     * @param projectId 项目ID
     * @return 如果属于指定项目返回true
     */
    public boolean belongsToProject(ProjectId projectId) {
        return this.projectId.equals(projectId);
    }
    
    @Override
    public String toString() {
        return String.format("TaskCreatedEvent[taskId=%s, title=%s, priority=%s, assignee=%s, project=%s]",
            taskId.asString(), title.getValue(), priority.getDisplayName(), 
            assigneeId.asString(), projectId.asString());
    }
}