package com.wiseconsult.application.task;

import com.wiseconsult.application.shared.UseCase;
import com.wiseconsult.application.task.commands.CreateTaskCommand;
import com.wiseconsult.application.task.dto.TaskDto;
import com.wiseconsult.domain.shared.UserId;
import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.task.TaskStatus;

/**
 * 任务管理用例端口（入站端口）
 * 
 * 定义任务管理相关的所有业务用例。
 * 这是六边形架构中的入站端口，由Web适配器等调用。
 * 
 * 设计原则：
 * 1. 面向用例，而非CRUD操作
 * 2. 使用命令对象传递参数
 * 3. 返回DTO而非领域对象
 * 4. 接口方法名体现业务意图
 */
@UseCase(name = "TaskManagement", description = "任务管理核心用例")
public interface TaskManagementUseCase {
    
    // ==================== 任务创建和基本管理 ====================
    
    /**
     * 创建新任务
     * 
     * @param command 创建任务命令
     * @return 创建的任务信息
     * @throws IllegalArgumentException 如果命令参数无效
     * @throws RuntimeException 如果创建失败
     */
    TaskDto createTask(CreateTaskCommand command);
    
    /**
     * 更新任务标题
     * 
     * @param taskId 任务ID
     * @param newTitle 新标题
     * @param updatedBy 更新者ID
     * @return 更新后的任务信息
     * @throws IllegalArgumentException 如果参数无效
     * @throws RuntimeException 如果任务不存在或更新失败
     */
    TaskDto updateTaskTitle(TaskId taskId, String newTitle, UserId updatedBy);
    
    /**
     * 更新任务描述
     * 
     * @param taskId 任务ID
     * @param newDescription 新描述
     * @param updatedBy 更新者ID
     * @return 更新后的任务信息
     * @throws IllegalArgumentException 如果参数无效
     * @throws RuntimeException 如果任务不存在或更新失败
     */
    TaskDto updateTaskDescription(TaskId taskId, String newDescription, UserId updatedBy);
    
    /**
     * 设置任务优先级
     * 
     * @param taskId 任务ID
     * @param priority 新优先级
     * @param updatedBy 更新者ID
     * @return 更新后的任务信息
     */
    TaskDto setTaskPriority(TaskId taskId, Priority priority, UserId updatedBy);
    
    // ==================== 任务分配管理 ====================
    
    /**
     * 分配任务给用户
     * 
     * @param taskId 任务ID
     * @param assigneeId 分配用户ID
     * @param assignedBy 分配操作者ID
     * @param reason 分配原因
     * @return 更新后的任务信息
     */
    TaskDto assignTask(TaskId taskId, UserId assigneeId, UserId assignedBy, String reason);
    
    /**
     * 分配任务给用户（无原因）
     * 
     * @param taskId 任务ID
     * @param assigneeId 分配用户ID
     * @param assignedBy 分配操作者ID
     * @return 更新后的任务信息
     */
    default TaskDto assignTask(TaskId taskId, UserId assigneeId, UserId assignedBy) {
        return assignTask(taskId, assigneeId, assignedBy, null);
    }
    
    // ==================== 任务状态管理 ====================
    
    /**
     * 开始任务
     * 
     * @param taskId 任务ID
     * @param startedBy 开始操作者ID
     * @return 更新后的任务信息
     */
    TaskDto startTask(TaskId taskId, UserId startedBy);
    
    /**
     * 暂停任务
     * 
     * @param taskId 任务ID
     * @param pausedBy 暂停操作者ID
     * @param reason 暂停原因
     * @return 更新后的任务信息
     */
    TaskDto pauseTask(TaskId taskId, UserId pausedBy, String reason);
    
    /**
     * 恢复任务
     * 
     * @param taskId 任务ID
     * @param resumedBy 恢复操作者ID
     * @return 更新后的任务信息
     */
    TaskDto resumeTask(TaskId taskId, UserId resumedBy);
    
    /**
     * 完成任务
     * 
     * @param taskId 任务ID
     * @param completedBy 完成操作者ID
     * @return 更新后的任务信息
     */
    TaskDto completeTask(TaskId taskId, UserId completedBy);
    
    /**
     * 取消任务
     * 
     * @param taskId 任务ID
     * @param cancelledBy 取消操作者ID
     * @param reason 取消原因
     * @return 更新后的任务信息
     */
    TaskDto cancelTask(TaskId taskId, UserId cancelledBy, String reason);
    
    /**
     * 提交任务审核
     * 
     * @param taskId 任务ID
     * @param submittedBy 提交者ID
     * @return 更新后的任务信息
     */
    TaskDto submitTaskForReview(TaskId taskId, UserId submittedBy);
    
    /**
     * 审核通过任务
     * 
     * @param taskId 任务ID
     * @param approvedBy 审核者ID
     * @return 更新后的任务信息
     */
    TaskDto approveTask(TaskId taskId, UserId approvedBy);
    
    /**
     * 审核拒绝任务
     * 
     * @param taskId 任务ID
     * @param rejectedBy 审核者ID
     * @param reason 拒绝原因
     * @return 更新后的任务信息
     */
    TaskDto rejectTask(TaskId taskId, UserId rejectedBy, String reason);
    
    // ==================== 任务评论管理 ====================
    
    /**
     * 添加任务评论
     * 
     * @param taskId 任务ID
     * @param content 评论内容
     * @param authorId 评论作者ID
     * @return 更新后的任务信息
     */
    TaskDto addTaskComment(TaskId taskId, String content, UserId authorId);
    
    // ==================== 任务工作量管理 ====================
    
    /**
     * 设置任务估算工作量
     * 
     * @param taskId 任务ID
     * @param hours 估算小时数
     * @param updatedBy 更新者ID
     * @return 更新后的任务信息
     */
    TaskDto setEstimatedHours(TaskId taskId, Double hours, UserId updatedBy);
    
    /**
     * 记录实际工作量
     * 
     * @param taskId 任务ID
     * @param hours 实际小时数
     * @param recordedBy 记录者ID
     * @return 更新后的任务信息
     */
    TaskDto recordActualHours(TaskId taskId, Double hours, UserId recordedBy);
    
    // ==================== 任务时间管理 ====================
    
    /**
     * 设置任务截止时间
     * 
     * @param taskId 任务ID
     * @param deadline 截止时间
     * @param updatedBy 更新者ID
     * @return 更新后的任务信息
     */
    TaskDto setTaskDeadline(TaskId taskId, java.time.LocalDateTime deadline, UserId updatedBy);
    
    /**
     * 延期任务
     * 
     * @param taskId 任务ID
     * @param extensionHours 延期小时数
     * @param requestedBy 延期申请者ID
     * @param reason 延期原因
     * @return 更新后的任务信息
     */
    TaskDto extendTaskDeadline(TaskId taskId, int extensionHours, UserId requestedBy, String reason);
    
    // ==================== 任务删除 ====================
    
    /**
     * 删除任务
     * 注意：这是物理删除操作，应该谨慎使用
     * 通常情况下建议使用取消任务代替删除
     * 
     * @param taskId 任务ID
     * @param deletedBy 删除操作者ID
     * @param reason 删除原因
     * @throws IllegalStateException 如果任务状态不允许删除
     */
    void deleteTask(TaskId taskId, UserId deletedBy, String reason);
}