package com.wiseconsult.domain.task;

import com.wiseconsult.domain.shared.AggregateRoot;
import com.wiseconsult.domain.shared.Entity;
import com.wiseconsult.domain.shared.UserId;
import com.wiseconsult.domain.task.events.TaskAssignedEvent;
import com.wiseconsult.domain.task.events.TaskCreatedEvent;
import com.wiseconsult.domain.task.events.TaskStatusChangedEvent;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 任务聚合根
 * 
 * 代表咨询平台中的一个任务，包含任务的完整生命周期管理。
 * 作为聚合根，负责维护任务内部的一致性边界和业务规则。
 */
@Getter
@AggregateRoot(name = "Task", description = "任务聚合根，管理任务的完整生命周期")
public class Task extends Entity<TaskId> {
    
    /**
     * 任务标题
     */
    private TaskTitle title;
    
    /**
     * 任务描述
     */
    private TaskDescription description;
    
    /**
     * 任务状态
     */
    private TaskStatus status;
    
    /**
     * 任务优先级
     */
    private Priority priority;
    
    /**
     * 分配给的用户ID
     */
    private UserId assigneeId;
    
    /**
     * 所属项目ID
     */
    private final ProjectId projectId;
    
    /**
     * 任务截止时间（可选）
     */
    private TaskDeadline deadline;
    
    /**
     * 任务创建者ID
     */
    private final UserId createdBy;
    
    /**
     * 任务评论列表
     */
    private final List<TaskComment> comments;
    
    /**
     * 估算工作量（小时）
     */
    private Double estimatedHours;
    
    /**
     * 实际工作量（小时）
     */
    private Double actualHours;
    
    /**
     * 构造函数 - 创建新任务
     * 
     * @param taskId 任务ID
     * @param title 任务标题
     * @param description 任务描述
     * @param priority 任务优先级
     * @param assigneeId 分配用户ID
     * @param projectId 项目ID
     * @param deadline 截止时间
     * @param createdBy 创建者ID
     */
    public Task(TaskId taskId, TaskTitle title, TaskDescription description,
                Priority priority, UserId assigneeId, ProjectId projectId,
                TaskDeadline deadline, UserId createdBy) {
        super(taskId);
        this.title = title;
        this.description = description;
        this.status = TaskStatus.TODO;
        this.priority = priority;
        this.assigneeId = assigneeId;
        this.projectId = projectId;
        this.deadline = deadline;
        this.createdBy = createdBy;
        this.comments = new ArrayList<>();
        
        // 发布任务创建事件
        addDomainEvent(new TaskCreatedEvent(
            taskId, title, priority, assigneeId, projectId, createdBy
        ));
    }
    
    /**
     * 静态工厂方法：创建新任务
     * 
     * @param title 任务标题
     * @param description 任务描述
     * @param priority 任务优先级
     * @param assigneeId 分配用户ID
     * @param projectId 项目ID
     * @param deadline 截止时间
     * @param createdBy 创建者ID
     * @return 新的任务实例
     */
    public static Task create(TaskTitle title, TaskDescription description,
                            Priority priority, UserId assigneeId, ProjectId projectId,
                            TaskDeadline deadline, UserId createdBy) {
        return new Task(
            TaskId.generate(), title, description, priority,
            assigneeId, projectId, deadline, createdBy
        );
    }
    
    /**
     * 更改任务状态
     * 
     * @param newStatus 新状态
     * @param changedBy 操作者ID
     * @param reason 变更原因
     * @throws IllegalStateException 如果状态转换不被允许
     */
    public void changeStatus(TaskStatus newStatus, UserId changedBy, String reason) {
        if (newStatus == null) {
            throw new IllegalArgumentException("新状态不能为空");
        }
        
        if (changedBy == null) {
            throw new IllegalArgumentException("操作者ID不能为空");
        }
        
        // 检查状态转换是否被允许
        if (!status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                String.format("不能从状态'%s'转换到状态'%s'", 
                    status.getDisplayName(), newStatus.getDisplayName())
            );
        }
        
        TaskStatus oldStatus = this.status;
        this.status = newStatus;
        markAsUpdated();
        
        // 发布状态变更事件
        addDomainEvent(new TaskStatusChangedEvent(
            id, oldStatus, newStatus, changedBy, reason
        ));
    }
    
    /**
     * 重新分配任务
     * 
     * @param newAssigneeId 新的分配用户ID
     * @param assignedBy 分配操作者ID
     * @param reason 分配原因
     */
    public void reassign(UserId newAssigneeId, UserId assignedBy, String reason) {
        if (newAssigneeId == null) {
            throw new IllegalArgumentException("新分配用户ID不能为空");
        }
        
        if (assignedBy == null) {
            throw new IllegalArgumentException("分配操作者ID不能为空");
        }
        
        // 检查是否为终止状态
        if (status.isTerminalStatus()) {
            throw new IllegalStateException("已完成或已取消的任务不能重新分配");
        }
        
        // 检查是否真的需要重新分配
        if (assigneeId.equals(newAssigneeId)) {
            return; // 相同用户，无需处理
        }
        
        UserId oldAssigneeId = this.assigneeId;
        this.assigneeId = newAssigneeId;
        markAsUpdated();
        
        // 发布任务分配事件
        addDomainEvent(new TaskAssignedEvent(
            id, oldAssigneeId, newAssigneeId, assignedBy, reason
        ));
    }
    
    /**
     * 更新任务标题
     * 
     * @param newTitle 新标题
     * @param updatedBy 更新操作者ID
     */
    public void updateTitle(TaskTitle newTitle, UserId updatedBy) {
        if (newTitle == null) {
            throw new IllegalArgumentException("新标题不能为空");
        }
        
        if (updatedBy == null) {
            throw new IllegalArgumentException("更新操作者ID不能为空");
        }
        
        // 检查是否为终止状态
        if (status.isTerminalStatus()) {
            throw new IllegalStateException("已完成或已取消的任务不能修改标题");
        }
        
        this.title = newTitle;
        markAsUpdated();
    }
    
    /**
     * 更新任务描述
     * 
     * @param newDescription 新描述
     * @param updatedBy 更新操作者ID
     */
    public void updateDescription(TaskDescription newDescription, UserId updatedBy) {
        if (newDescription == null) {
            throw new IllegalArgumentException("新描述不能为空");
        }
        
        if (updatedBy == null) {
            throw new IllegalArgumentException("更新操作者ID不能为空");
        }
        
        // 检查是否为终止状态
        if (status.isTerminalStatus()) {
            throw new IllegalStateException("已完成或已取消的任务不能修改描述");
        }
        
        this.description = newDescription;
        markAsUpdated();
    }
    
    /**
     * 设置任务优先级
     * 
     * @param newPriority 新优先级
     * @param updatedBy 更新操作者ID
     */
    public void setPriority(Priority newPriority, UserId updatedBy) {
        if (newPriority == null) {
            throw new IllegalArgumentException("新优先级不能为空");
        }
        
        if (updatedBy == null) {
            throw new IllegalArgumentException("更新操作者ID不能为空");
        }
        
        this.priority = newPriority;
        markAsUpdated();
    }
    
    /**
     * 设置截止时间
     * 
     * @param newDeadline 新截止时间
     * @param updatedBy 更新操作者ID
     */
    public void setDeadline(TaskDeadline newDeadline, UserId updatedBy) {
        if (updatedBy == null) {
            throw new IllegalArgumentException("更新操作者ID不能为空");
        }
        
        this.deadline = newDeadline;
        markAsUpdated();
    }
    
    /**
     * 添加评论
     * 
     * @param content 评论内容
     * @param authorId 评论作者ID
     * @return 新添加的评论
     */
    public TaskComment addComment(String content, UserId authorId) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        
        if (authorId == null) {
            throw new IllegalArgumentException("评论作者ID不能为空");
        }
        
        TaskComment comment = TaskComment.create(content, authorId);
        this.comments.add(comment);
        markAsUpdated();
        
        return comment;
    }
    
    /**
     * 设置估算工作量
     * 
     * @param hours 估算小时数
     * @param updatedBy 更新操作者ID
     */
    public void setEstimatedHours(Double hours, UserId updatedBy) {
        if (hours != null && hours < 0) {
            throw new IllegalArgumentException("估算工作量不能为负数");
        }
        
        if (updatedBy == null) {
            throw new IllegalArgumentException("更新操作者ID不能为空");
        }
        
        this.estimatedHours = hours;
        markAsUpdated();
    }
    
    /**
     * 设置实际工作量
     * 
     * @param hours 实际小时数
     * @param updatedBy 更新操作者ID
     */
    public void setActualHours(Double hours, UserId updatedBy) {
        if (hours != null && hours < 0) {
            throw new IllegalArgumentException("实际工作量不能为负数");
        }
        
        if (updatedBy == null) {
            throw new IllegalArgumentException("更新操作者ID不能为空");
        }
        
        this.actualHours = hours;
        markAsUpdated();
    }
    
    /**
     * 开始任务
     * 
     * @param startedBy 开始操作者ID
     */
    public void start(UserId startedBy) {
        changeStatus(TaskStatus.IN_PROGRESS, startedBy, "任务开始执行");
    }
    
    /**
     * 暂停任务
     * 
     * @param pausedBy 暂停操作者ID
     * @param reason 暂停原因
     */
    public void pause(UserId pausedBy, String reason) {
        changeStatus(TaskStatus.PAUSED, pausedBy, reason);
    }
    
    /**
     * 恢复任务
     * 
     * @param resumedBy 恢复操作者ID
     */
    public void resume(UserId resumedBy) {
        changeStatus(TaskStatus.IN_PROGRESS, resumedBy, "任务恢复执行");
    }
    
    /**
     * 完成任务
     * 
     * @param completedBy 完成操作者ID
     */
    public void complete(UserId completedBy) {
        changeStatus(TaskStatus.COMPLETED, completedBy, "任务执行完成");
    }
    
    /**
     * 取消任务
     * 
     * @param cancelledBy 取消操作者ID
     * @param reason 取消原因
     */
    public void cancel(UserId cancelledBy, String reason) {
        changeStatus(TaskStatus.CANCELLED, cancelledBy, reason);
    }
    
    /**
     * 提交审核
     * 
     * @param submittedBy 提交操作者ID
     */
    public void submitForReview(UserId submittedBy) {
        changeStatus(TaskStatus.PENDING_REVIEW, submittedBy, "提交审核");
    }
    
    /**
     * 审核通过
     * 
     * @param approvedBy 审核者ID
     */
    public void approve(UserId approvedBy) {
        changeStatus(TaskStatus.COMPLETED, approvedBy, "审核通过");
    }
    
    /**
     * 审核拒绝
     * 
     * @param rejectedBy 审核者ID
     * @param reason 拒绝原因
     */
    public void reject(UserId rejectedBy, String reason) {
        changeStatus(TaskStatus.REVIEW_REJECTED, rejectedBy, reason);
    }
    
    // 查询方法
    
    /**
     * 检查是否已过期
     * 
     * @return 如果已过期返回true
     */
    public boolean isOverdue() {
        return deadline != null && deadline.isExpired() && !status.isTerminalStatus();
    }
    
    /**
     * 检查是否接近截止时间
     * 
     * @return 如果接近截止时间返回true
     */
    public boolean isDueSoon() {
        return deadline != null && deadline.isDueWithin24Hours() && !status.isTerminalStatus();
    }
    
    /**
     * 检查是否分配给指定用户
     * 
     * @param userId 用户ID
     * @return 如果分配给指定用户返回true
     */
    public boolean isAssignedTo(UserId userId) {
        return assigneeId.equals(userId);
    }
    
    /**
     * 检查是否由指定用户创建
     * 
     * @param userId 用户ID
     * @return 如果由指定用户创建返回true
     */
    public boolean isCreatedBy(UserId userId) {
        return createdBy.equals(userId);
    }
    
    /**
     * 获取任务进度百分比
     * 
     * @return 进度百分比（0-100）
     */
    public int getProgressPercentage() {
        return status.getProgressPercentage();
    }
    
    /**
     * 获取所有评论的不可变视图
     * 
     * @return 评论列表的不可变副本
     */
    public List<TaskComment> getComments() {
        return Collections.unmodifiableList(comments);
    }
    
    /**
     * 获取评论数量
     * 
     * @return 评论总数
     */
    public int getCommentCount() {
        return comments.size();
    }
    
    /**
     * 计算工作量偏差
     * 
     * @return 实际工作量与估算工作量的差值，如果数据不完整返回null
     */
    public Double getHoursVariance() {
        if (estimatedHours == null || actualHours == null) {
            return null;
        }
        return actualHours - estimatedHours;
    }
    
    /**
     * 计算工作量偏差率
     * 
     * @return 偏差率（百分比），如果数据不完整返回null
     */
    public Double getHoursVariancePercentage() {
        if (estimatedHours == null || actualHours == null || estimatedHours == 0) {
            return null;
        }
        return (getHoursVariance() / estimatedHours) * 100;
    }
    
    /**
     * 检查任务是否超时（实际工作量超过估算）
     * 
     * @return 如果超时返回true
     */
    public boolean isOverEstimated() {
        Double variance = getHoursVariance();
        return variance != null && variance > 0;
    }
    
    /**
     * 获取任务摘要信息
     * 
     * @return 任务摘要字符串
     */
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("任务[%s]: %s", id.asString(), title.getValue()));
        sb.append(String.format(" | 状态: %s", status.getDisplayName()));
        sb.append(String.format(" | 优先级: %s", priority.getDisplayName()));
        sb.append(String.format(" | 分配给: %s", assigneeId.asString()));
        
        if (deadline != null) {
            sb.append(String.format(" | 截止: %s", deadline.toFriendlyString()));
        }
        
        return sb.toString();
    }
}