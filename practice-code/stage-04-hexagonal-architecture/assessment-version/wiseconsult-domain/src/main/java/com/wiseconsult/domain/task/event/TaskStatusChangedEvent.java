package com.wiseconsult.domain.task.event;

import com.wiseconsult.domain.shared.DomainEvent;
import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.task.TaskStatus;
import com.wiseconsult.domain.user.UserId;
import lombok.Getter;

/**
 * 任务状态变更领域事件
 * 
 * 当任务状态发生变更时发布此事件。
 * 状态变更是任务生命周期中的重要节点，需要通知相关系统和人员。
 * 
 * 学习要点：
 * 1. 状态变更事件的设计模式
 * 2. 事件中状态转换信息的封装
 * 3. 变更原因和操作者的记录
 * 4. 事件在状态机中的作用
 * 
 * 事件用途：
 * - 通知任务相关人员状态变更
 * - 触发状态变更后的业务逻辑
 * - 更新统计和报表数据
 * - 记录审计日志
 * 
 * TODO: 实现任务状态变更事件的完整功能
 */
@Getter
public final class TaskStatusChangedEvent extends DomainEvent {
    
    /**
     * 任务ID
     */
    private final TaskId taskId;
    
    /**
     * 变更前状态
     */
    private final TaskStatus fromStatus;
    
    /**
     * 变更后状态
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
     * @param fromStatus 变更前状态
     * @param toStatus 变更后状态
     * @param changedBy 变更操作者ID
     * @param reason 变更原因
     */
    public TaskStatusChangedEvent(TaskId taskId, TaskStatus fromStatus, TaskStatus toStatus,
                                 UserId changedBy, String reason) {
        super();
        this.taskId = taskId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.reason = reason;
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建状态变更事件
     * 
     * @param taskId 任务ID
     * @param fromStatus 变更前状态
     * @param toStatus 变更后状态
     * @param changedBy 变更操作者ID
     * @param reason 变更原因
     * @return 状态变更事件
     */
    public static TaskStatusChangedEvent of(TaskId taskId, TaskStatus fromStatus, TaskStatus toStatus,
                                           UserId changedBy, String reason) {
        // TODO: 实现状态变更事件创建逻辑
        throw new UnsupportedOperationException("请实现状态变更事件创建逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为任务完成事件
     * 
     * @return 如果任务变更为完成状态返回true
     */
    public boolean isTaskCompleted() {
        // TODO: 实现任务完成检查逻辑
        throw new UnsupportedOperationException("请实现任务完成检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为任务取消事件
     * 
     * @return 如果任务变更为取消状态返回true
     */
    public boolean isTaskCancelled() {
        // TODO: 实现任务取消检查逻辑
        throw new UnsupportedOperationException("请实现任务取消检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为任务开始执行事件
     * 
     * @return 如果任务变更为进行中状态返回true
     */
    public boolean isTaskStarted() {
        // TODO: 实现任务开始检查逻辑
        throw new UnsupportedOperationException("请实现任务开始检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为重要状态转换
     * 
     * 重要状态转换定义：
     * - 任何状态 -> COMPLETED
     * - 任何状态 -> CANCELLED  
     * - DRAFT -> OPEN (任务发布)
     * - OPEN -> IN_PROGRESS (任务开始)
     * 
     * @return 如果是重要状态转换返回true
     */
    public boolean isImportantTransition() {
        // TODO: 实现重要状态转换检查逻辑
        throw new UnsupportedOperationException("请实现重要状态转换检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取状态转换描述
     * 
     * @return 状态转换的文字描述
     */
    public String getTransitionDescription() {
        // TODO: 实现状态转换描述生成逻辑
        throw new UnsupportedOperationException("请实现状态转换描述生成逻辑");
    }
    
    /**
     * 获取事件类型
     * 
     * @return 事件类型
     */
    @Override
    public String getEventType() {
        return "TaskStatusChanged";
    }
    
    /**
     * 获取聚合ID
     * 
     * @return 任务ID字符串
     */
    @Override
    public String getAggregateId() {
        return taskId.asString();
    }
}