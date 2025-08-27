package com.wiseconsult.domain.task;

import com.wiseconsult.domain.shared.AggregateRoot;
import com.wiseconsult.domain.shared.Entity;
import com.wiseconsult.domain.user.UserId;
import com.wiseconsult.domain.project.ProjectId;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务聚合根
 * 
 * 任务是系统中的核心业务实体，管理任务的完整生命周期。
 * 作为聚合根，Task负责维护任务聚合内部的一致性边界。
 * 
 * 学习要点：
 * 1. 聚合根的设计原则和职责
 * 2. 领域事件的发布和处理
 * 3. 业务规则在聚合中的封装
 * 4. 不变量的维护和检查
 * 5. 富领域模型的设计思想
 * 
 * 业务不变量：
 * - 任务必须有标题和创建者
 * - 任务状态转换必须遵循业务规则
 * - 任务截止时间不能早于创建时间
 * - 已完成的任务不能再修改基本信息
 * - 任务评论只能由相关人员添加
 * 
 * TODO: 实现任务聚合根的完整业务逻辑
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
     * 任务优先级
     */
    private Priority priority;
    
    /**
     * 任务状态
     */
    private TaskStatus status;
    
    /**
     * 任务负责人ID
     */
    private UserId assigneeId;
    
    /**
     * 所属项目ID
     */
    private ProjectId projectId;
    
    /**
     * 任务截止时间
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
     * 任务标签列表
     */
    private final List<String> tags;
    
    /**
     * 预估工作时间（小时）
     */
    private Integer estimatedHours;
    
    /**
     * 实际工作时间（小时）
     */
    private Integer actualHours;
    
    /**
     * 完成时间
     */
    private Instant completedAt;
    
    /**
     * 私有构造函数 - 只能通过静态工厂方法创建
     */
    private Task(TaskId id, TaskTitle title, TaskDescription description,
                Priority priority, UserId assigneeId, ProjectId projectId,
                TaskDeadline deadline, UserId createdBy) {
        super(id);
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = TaskStatus.getInitialStatus();
        this.assigneeId = assigneeId;
        this.projectId = projectId;
        this.deadline = deadline;
        this.createdBy = createdBy;
        this.comments = new ArrayList<>();
        this.tags = new ArrayList<>();
        
        // 发布任务创建事件
        // TODO: 实现任务创建事件的发布
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建新任务
     * 
     * 提示：
     * 1. 验证必需参数不为null
     * 2. 创建新的任务ID
     * 3. 创建Task实例
     * 4. 发布TaskCreatedEvent领域事件
     * 5. 返回创建的任务实例
     * 
     * @param title 任务标题
     * @param description 任务描述
     * @param priority 任务优先级
     * @param assigneeId 负责人ID
     * @param projectId 项目ID
     * @param deadline 截止时间
     * @param createdBy 创建者ID
     * @return 新创建的任务
     * @throws IllegalArgumentException 如果必需参数为null
     */
    public static Task create(TaskTitle title, TaskDescription description,
                            Priority priority, UserId assigneeId, ProjectId projectId,
                            TaskDeadline deadline, UserId createdBy) {
        // TODO: 实现任务创建逻辑
        throw new UnsupportedOperationException("请实现任务创建逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 更改任务状态
     * 
     * 提示：
     * 1. 检查状态转换是否合法
     * 2. 检查用户是否有权限执行转换
     * 3. 更新状态和更新时间
     * 4. 如果转换为完成状态，设置完成时间
     * 5. 发布状态变更领域事件
     * 6. 检查并维护聚合不变量
     * 
     * @param newStatus 新状态
     * @param changedBy 状态变更操作者ID
     * @param reason 状态变更原因
     * @throws IllegalStateException 如果状态转换不合法
     * @throws IllegalArgumentException 如果参数无效
     */
    public void changeStatus(TaskStatus newStatus, UserId changedBy, String reason) {
        // TODO: 实现任务状态变更逻辑
        throw new UnsupportedOperationException("请实现任务状态变更逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 分配任务
     * 
     * 提示：
     * 1. 检查任务当前状态是否允许重新分配
     * 2. 验证新负责人ID的有效性
     * 3. 检查操作者是否有分配权限
     * 4. 更新负责人和更新时间
     * 5. 发布任务分配事件
     * 6. 添加分配操作的评论记录
     * 
     * @param newAssigneeId 新负责人ID
     * @param assignedBy 分配操作者ID
     * @param reason 分配原因
     * @throws IllegalStateException 如果任务状态不允许重新分配
     */
    public void assign(UserId newAssigneeId, UserId assignedBy, String reason) {
        // TODO: 实现任务分配逻辑
        throw new UnsupportedOperationException("请实现任务分配逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 更新任务信息
     * 
     * 只允许在特定状态下更新任务信息
     * 
     * 提示：
     * 1. 检查任务状态是否允许编辑
     * 2. 检查用户是否有编辑权限
     * 3. 更新可变字段（标题、描述、优先级、截止时间）
     * 4. 更新修改时间
     * 5. 发布任务更新事件
     * 6. 维护业务不变量
     * 
     * @param newTitle 新标题
     * @param newDescription 新描述
     * @param newPriority 新优先级
     * @param newDeadline 新截止时间
     * @param updatedBy 更新操作者ID
     * @throws IllegalStateException 如果任务状态不允许编辑
     */
    public void updateInfo(TaskTitle newTitle, TaskDescription newDescription,
                          Priority newPriority, TaskDeadline newDeadline,
                          UserId updatedBy) {
        // TODO: 实现任务信息更新逻辑
        throw new UnsupportedOperationException("请实现任务信息更新逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 添加任务评论
     * 
     * 提示：
     * 1. 验证评论内容的有效性
     * 2. 检查评论者是否有权限添加评论
     * 3. 创建TaskComment对象
     * 4. 添加到评论列表
     * 5. 更新修改时间
     * 6. 发布评论添加事件
     * 
     * @param content 评论内容
     * @param commentBy 评论者ID
     * @throws IllegalArgumentException 如果评论内容无效
     */
    public void addComment(String content, UserId commentBy) {
        // TODO: 实现添加评论逻辑
        throw new UnsupportedOperationException("请实现添加评论逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 添加标签
     * 
     * 提示：
     * 1. 验证标签名称的有效性
     * 2. 检查标签是否已存在（避免重复）
     * 3. 添加到标签列表
     * 4. 更新修改时间
     * 
     * @param tag 标签名称
     * @throws IllegalArgumentException 如果标签名称无效
     */
    public void addTag(String tag) {
        // TODO: 实现添加标签逻辑
        throw new UnsupportedOperationException("请实现添加标签逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 移除标签
     * 
     * @param tag 要移除的标签名称
     */
    public void removeTag(String tag) {
        // TODO: 实现移除标签逻辑
        throw new UnsupportedOperationException("请实现移除标签逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 设置预估工作时间
     * 
     * 提示：
     * 1. 验证预估时间的有效性（必须大于0）
     * 2. 检查任务状态是否允许设置预估时间
     * 3. 更新预估时间字段
     * 4. 更新修改时间
     * 
     * @param hours 预估工作时间（小时）
     * @throws IllegalArgumentException 如果时间无效
     */
    public void setEstimatedHours(Integer hours) {
        // TODO: 实现设置预估工作时间逻辑
        throw new UnsupportedOperationException("请实现设置预估工作时间逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 记录实际工作时间
     * 
     * 通常在任务完成时或定期更新
     * 
     * @param hours 实际工作时间（小时）
     * @throws IllegalArgumentException 如果时间无效
     */
    public void recordActualHours(Integer hours) {
        // TODO: 实现记录实际工作时间逻辑
        throw new UnsupportedOperationException("请实现记录实际工作时间逻辑");
    }
    
    /**
     * TODO: 实现查询方法 - 检查任务是否逾期
     * 
     * 提示：
     * 1. 检查截止时间是否已设置
     * 2. 比较当前时间与截止时间
     * 3. 考虑任务已完成的情况
     * 
     * @return 如果任务逾期返回true
     */
    public boolean isOverdue() {
        // TODO: 实现逾期检查逻辑
        throw new UnsupportedOperationException("请实现逾期检查逻辑");
    }
    
    /**
     * TODO: 实现查询方法 - 检查任务是否即将到期
     * 
     * 即将到期定义：距离截止时间不足24小时
     * 
     * @return 如果任务即将到期返回true
     */
    public boolean isDueSoon() {
        // TODO: 实现即将到期检查逻辑
        throw new UnsupportedOperationException("请实现即将到期检查逻辑");
    }
    
    /**
     * TODO: 实现查询方法 - 检查用户是否可以编辑任务
     * 
     * 编辑权限规则：
     * 1. 任务创建者始终可以编辑
     * 2. 任务负责人可以编辑
     * 3. 项目管理者可以编辑
     * 4. 任务状态必须允许编辑
     * 
     * @param userId 用户ID
     * @param userRole 用户角色（可能需要从其他聚合获取）
     * @return 如果用户可以编辑返回true
     */
    public boolean canBeEditedBy(UserId userId) {
        // TODO: 实现编辑权限检查逻辑
        throw new UnsupportedOperationException("请实现编辑权限检查逻辑");
    }
    
    /**
     * TODO: 实现查询方法 - 获取任务进度百分比
     * 
     * 进度计算规则：
     * 1. 主要基于任务状态
     * 2. 考虑实际工作时间与预估时间的比例
     * 3. 考虑子任务的完成情况（如果有）
     * 
     * @return 任务进度百分比（0-100）
     */
    public int getProgressPercentage() {
        // TODO: 实现进度百分比计算逻辑
        throw new UnsupportedOperationException("请实现进度百分比计算逻辑");
    }
    
    /**
     * TODO: 实现查询方法 - 获取任务工作量偏差
     * 
     * 偏差计算：(实际工作时间 - 预估工作时间) / 预估工作时间 * 100%
     * 
     * @return 工作量偏差百分比，正数表示超时，负数表示提前
     */
    public Double getEffortVariancePercentage() {
        // TODO: 实现工作量偏差计算逻辑
        throw new UnsupportedOperationException("请实现工作量偏差计算逻辑");
    }
    
    /**
     * TODO: 实现查询方法 - 获取任务相关人员列表
     * 
     * 相关人员包括：创建者、负责人、评论参与者
     * 
     * @return 相关人员ID列表
     */
    public List<UserId> getInvolvedUsers() {
        // TODO: 实现获取相关人员逻辑
        throw new UnsupportedOperationException("请实现获取相关人员逻辑");
    }
    
    /**
     * TODO: 实现私有方法 - 验证不变量
     * 
     * 需要检查的不变量：
     * 1. 任务标题不能为空
     * 2. 创建者不能为空
     * 3. 截止时间不能早于创建时间
     * 4. 已完成任务的完成时间不能为空
     * 5. 实际工作时间不能为负数
     * 
     * @throws IllegalStateException 如果不变量被违反
     */
    private void checkInvariants() {
        // TODO: 实现不变量检查逻辑
        throw new UnsupportedOperationException("请实现不变量检查逻辑");
    }
    
    /**
     * TODO: 实现私有方法 - 发布领域事件
     * 
     * 常见的任务领域事件：
     * - TaskCreatedEvent: 任务创建
     * - TaskStatusChangedEvent: 状态变更
     * - TaskAssignedEvent: 任务分配
     * - TaskUpdatedEvent: 任务更新
     * - TaskCommentAddedEvent: 添加评论
     * 
     * @param event 要发布的领域事件
     */
    private void publishEvent(Object event) {
        // TODO: 实现领域事件发布逻辑
        throw new UnsupportedOperationException("请实现领域事件发布逻辑");
    }
    
    /**
     * 获取评论的只读副本
     * 
     * @return 评论列表的只读视图
     */
    public List<TaskComment> getComments() {
        return List.copyOf(comments);
    }
    
    /**
     * 获取标签的只读副本
     * 
     * @return 标签列表的只读视图
     */
    public List<String> getTags() {
        return List.copyOf(tags);
    }
}