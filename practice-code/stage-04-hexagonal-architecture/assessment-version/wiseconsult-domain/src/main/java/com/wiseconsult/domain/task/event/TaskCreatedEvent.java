package com.wiseconsult.domain.task.event;

import com.wiseconsult.domain.shared.DomainEvent;
import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.task.TaskTitle;
import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.user.UserId;
import com.wiseconsult.domain.project.ProjectId;
import lombok.Getter;

import java.time.Instant;

/**
 * 任务创建领域事件
 * 
 * 当新任务被创建时发布此事件。
 * 其他限界上下文可以订阅此事件来执行相应的业务逻辑。
 * 
 * 学习要点：
 * 1. 领域事件的设计原则
 * 2. 事件驱动架构在DDD中的应用
 * 3. 事件数据的选择和封装
 * 4. 事件的不可变性设计
 * 
 * 事件用途：
 * - 通知相关人员有新任务创建
 * - 更新项目统计信息
 * - 触发工作流程
 * - 记录操作日志
 * 
 * TODO: 实现任务创建事件的完整功能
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
     * 任务负责人ID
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
     * @param assigneeId 负责人ID
     * @param projectId 项目ID
     * @param createdBy 创建者ID
     */
    public TaskCreatedEvent(TaskId taskId, TaskTitle title, Priority priority,
                           UserId assigneeId, ProjectId projectId, UserId createdBy) {
        super();
        this.taskId = taskId;
        this.title = title;
        this.priority = priority;
        this.assigneeId = assigneeId;
        this.projectId = projectId;
        this.createdBy = createdBy;
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建任务创建事件
     * 
     * 提示：
     * 1. 验证必需参数不为null
     * 2. 创建事件实例
     * 3. 设置事件的基础属性（如事件ID、时间戳等）
     * 
     * @param taskId 任务ID
     * @param title 任务标题
     * @param priority 任务优先级
     * @param assigneeId 负责人ID
     * @param projectId 项目ID
     * @param createdBy 创建者ID
     * @return 任务创建事件
     */
    public static TaskCreatedEvent of(TaskId taskId, TaskTitle title, Priority priority,
                                     UserId assigneeId, ProjectId projectId, UserId createdBy) {
        // TODO: 实现任务创建事件创建逻辑
        throw new UnsupportedOperationException("请实现任务创建事件创建逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为高优先级任务创建事件
     * 
     * @return 如果是高优先级任务返回true
     */
    public boolean isHighPriorityTask() {
        // TODO: 实现高优先级检查逻辑
        throw new UnsupportedOperationException("请实现高优先级检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为自分配任务
     * 
     * 自分配：创建者和负责人是同一人
     * 
     * @return 如果是自分配任务返回true
     */
    public boolean isSelfAssigned() {
        // TODO: 实现自分配检查逻辑
        throw new UnsupportedOperationException("请实现自分配检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取事件摘要信息
     * 
     * 用于日志记录和通知显示
     * 
     * @return 事件摘要字符串
     */
    public String getSummary() {
        // TODO: 实现事件摘要生成逻辑
        throw new UnsupportedOperationException("请实现事件摘要生成逻辑");
    }
    
    /**
     * 获取事件类型
     * 
     * @return 事件类型
     */
    @Override
    public String getEventType() {
        return "TaskCreated";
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