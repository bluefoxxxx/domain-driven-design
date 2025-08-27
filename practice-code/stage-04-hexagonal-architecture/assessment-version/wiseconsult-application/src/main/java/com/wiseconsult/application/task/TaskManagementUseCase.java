package com.wiseconsult.application.task;

import com.wiseconsult.application.task.command.CreateTaskCommand;
import com.wiseconsult.application.task.command.UpdateTaskCommand;
import com.wiseconsult.application.task.command.ChangeTaskStatusCommand;
import com.wiseconsult.application.task.command.AssignTaskCommand;
import com.wiseconsult.application.task.command.AddTaskCommentCommand;
import com.wiseconsult.application.task.dto.TaskDto;
import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.user.UserId;

/**
 * 任务管理用例接口
 * 
 * 定义任务管理相关的所有用例操作。
 * 这是应用服务层的核心接口，封装了任务管理的业务流程。
 * 
 * 学习要点：
 * 1. 用例接口的设计原则
 * 2. 命令查询职责分离（CQRS）的应用
 * 3. 应用服务与领域服务的区别
 * 4. 端口与适配器模式的体现
 * 5. 事务边界的定义
 * 
 * 设计原则：
 * - 每个方法代表一个完整的业务用例
 * - 使用命令对象封装复杂的输入参数
 * - 返回DTO而不是领域对象
 * - 保持接口的简洁性和内聚性
 * 
 * TODO: 实现任务管理用例接口的完整定义
 */
public interface TaskManagementUseCase {
    
    /**
     * TODO: 定义创建任务用例方法
     * 
     * 用例描述：创建一个新的任务
     * 前置条件：用户有创建任务的权限
     * 后置条件：任务被创建并发布TaskCreatedEvent事件
     * 
     * 业务流程：
     * 1. 验证命令参数的有效性
     * 2. 检查用户权限
     * 3. 验证项目存在性和用户的项目访问权限
     * 4. 创建Task聚合
     * 5. 保存任务到仓储
     * 6. 发布领域事件
     * 7. 返回任务DTO
     * 
     * @param command 创建任务命令
     * @return 创建的任务DTO
     * @throws IllegalArgumentException 如果命令参数无效
     * @throws SecurityException 如果用户无权限
     * @throws BusinessException 如果业务规则验证失败
     */
    TaskDto createTask(CreateTaskCommand command);
    
    /**
     * TODO: 定义更新任务信息用例方法
     * 
     * 用例描述：更新任务的基本信息
     * 前置条件：任务存在且用户有编辑权限
     * 后置条件：任务信息被更新并发布TaskUpdatedEvent事件
     * 
     * @param command 更新任务命令
     * @return 更新后的任务DTO
     */
    TaskDto updateTask(UpdateTaskCommand command);
    
    /**
     * TODO: 定义变更任务状态用例方法
     * 
     * 用例描述：变更任务的状态
     * 前置条件：任务存在，用户有权限，状态转换合法
     * 后置条件：任务状态被更新并发布TaskStatusChangedEvent事件
     * 
     * 业务流程：
     * 1. 查找任务
     * 2. 检查用户权限
     * 3. 验证状态转换的合法性
     * 4. 调用任务聚合的状态变更方法
     * 5. 保存任务
     * 6. 发布事件
     * 7. 返回更新的任务DTO
     * 
     * @param command 状态变更命令
     * @return 更新后的任务DTO
     */
    TaskDto changeTaskStatus(ChangeTaskStatusCommand command);
    
    /**
     * TODO: 定义分配任务用例方法
     * 
     * 用例描述：将任务分配给指定用户
     * 前置条件：任务存在，用户有分配权限，被分配人存在
     * 后置条件：任务被重新分配并发布TaskAssignedEvent事件
     * 
     * @param command 任务分配命令
     * @return 更新后的任务DTO
     */
    TaskDto assignTask(AssignTaskCommand command);
    
    /**
     * TODO: 定义添加任务评论用例方法
     * 
     * 用例描述：为任务添加评论
     * 前置条件：任务存在，用户有评论权限
     * 后置条件：评论被添加到任务中并发布TaskCommentAddedEvent事件
     * 
     * @param command 添加评论命令
     * @return 更新后的任务DTO
     */
    TaskDto addTaskComment(AddTaskCommentCommand command);
    
    /**
     * TODO: 定义删除任务用例方法
     * 
     * 用例描述：删除（取消）任务
     * 前置条件：任务存在，用户有删除权限，任务状态允许删除
     * 后置条件：任务被标记为取消状态
     * 
     * 注意：通常不真正删除任务，而是将状态设置为CANCELLED
     * 
     * @param taskId 任务ID
     * @param deletedBy 删除操作者ID
     * @param reason 删除原因
     */
    void deleteTask(TaskId taskId, UserId deletedBy, String reason);
    
    /**
     * TODO: 定义批量操作方法
     * 
     * 用例描述：批量更新多个任务的状态
     * 适用场景：项目完成时批量关闭任务、批量分配任务等
     * 
     * @param taskIds 任务ID列表
     * @param newStatus 新状态
     * @param operatorId 操作者ID
     * @param reason 操作原因
     * @return 成功更新的任务数量
     */
    int batchUpdateTaskStatus(java.util.List<TaskId> taskIds, 
                             com.wiseconsult.domain.task.TaskStatus newStatus, 
                             UserId operatorId, String reason);
    
    /**
     * TODO: 定义任务归档用例方法
     * 
     * 用例描述：归档已完成的任务
     * 前置条件：任务处于完成状态，用户有归档权限
     * 后置条件：任务被归档，不再显示在活动任务列表中
     * 
     * @param taskId 任务ID
     * @param archivedBy 归档操作者ID
     */
    void archiveTask(TaskId taskId, UserId archivedBy);
    
    /**
     * TODO: 定义任务复制用例方法
     * 
     * 用例描述：基于现有任务创建新任务
     * 前置条件：源任务存在，用户有创建任务权限
     * 后置条件：创建新任务，复制源任务的基本信息
     * 
     * @param sourceTaskId 源任务ID
     * @param copyBy 复制操作者ID
     * @param newTitle 新任务标题（可选，如果为空则使用"复制-原标题"）
     * @return 新创建的任务DTO
     */
    TaskDto copyTask(TaskId sourceTaskId, UserId copyBy, String newTitle);
}