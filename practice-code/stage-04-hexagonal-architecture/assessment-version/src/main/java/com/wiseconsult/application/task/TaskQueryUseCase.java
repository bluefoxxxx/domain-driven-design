package com.wiseconsult.application.task;

import com.wiseconsult.application.shared.UseCase;
import com.wiseconsult.application.task.dto.TaskDto;
import com.wiseconsult.application.task.dto.TaskSummaryDto;
import com.wiseconsult.domain.shared.UserId;
import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.task.ProjectId;
import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.task.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 任务查询用例端口（入站端口）
 * 
 * 定义任务查询相关的所有用例。
 * 遵循CQRS模式，将查询操作与命令操作分离。
 * 
 * 设计原则：
 * 1. 只读操作，不修改系统状态
 * 2. 返回DTO，避免泄露领域模型
 * 3. 支持分页和过滤
 * 4. 提供不同粒度的查询方法
 */
@UseCase(name = "TaskQuery", description = "任务查询相关用例")
public interface TaskQueryUseCase {
    
    // ==================== 单个任务查询 ====================
    
    /**
     * 根据ID查找任务
     * 
     * @param taskId 任务ID
     * @return 任务信息，如果不存在返回空
     */
    Optional<TaskDto> findTaskById(TaskId taskId);
    
    /**
     * 获取任务（如果不存在抛出异常）
     * 
     * @param taskId 任务ID
     * @return 任务信息
     * @throws RuntimeException 如果任务不存在
     */
    TaskDto getTaskById(TaskId taskId);
    
    /**
     * 检查任务是否存在
     * 
     * @param taskId 任务ID
     * @return 如果存在返回true
     */
    boolean existsById(TaskId taskId);
    
    // ==================== 用户相关任务查询 ====================
    
    /**
     * 查找用户分配的任务（分页）
     * 
     * @param assigneeId 分配用户ID
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findTasksByAssignee(UserId assigneeId, Pageable pageable);
    
    /**
     * 查找用户创建的任务（分页）
     * 
     * @param createdBy 创建者ID
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findTasksByCreator(UserId createdBy, Pageable pageable);
    
    /**
     * 查找用户分配的指定状态任务
     * 
     * @param assigneeId 分配用户ID
     * @param status 任务状态
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findTasksByAssigneeAndStatus(UserId assigneeId, TaskStatus status, Pageable pageable);
    
    /**
     * 查找用户的活跃任务（非终止状态）
     * 
     * @param assigneeId 分配用户ID
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findActiveTasksByAssignee(UserId assigneeId, Pageable pageable);
    
    // ==================== 项目相关任务查询 ====================
    
    /**
     * 查找项目的所有任务（分页）
     * 
     * @param projectId 项目ID
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findTasksByProject(ProjectId projectId, Pageable pageable);
    
    /**
     * 查找项目的指定状态任务
     * 
     * @param projectId 项目ID
     * @param status 任务状态
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findTasksByProjectAndStatus(ProjectId projectId, TaskStatus status, Pageable pageable);
    
    /**
     * 查找项目的高优先级任务
     * 
     * @param projectId 项目ID
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findHighPriorityTasksByProject(ProjectId projectId, Pageable pageable);
    
    // ==================== 状态和优先级查询 ====================
    
    /**
     * 按状态查找任务（分页）
     * 
     * @param status 任务状态
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findTasksByStatus(TaskStatus status, Pageable pageable);
    
    /**
     * 按优先级查找任务（分页）
     * 
     * @param priority 任务优先级
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findTasksByPriority(Priority priority, Pageable pageable);
    
    /**
     * 查找高优先级任务
     * 
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findHighPriorityTasks(Pageable pageable);
    
    // ==================== 时间相关查询 ====================
    
    /**
     * 查找即将到期的任务（24小时内）
     * 
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findTasksDueSoon(Pageable pageable);
    
    /**
     * 查找已过期的任务
     * 
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findOverdueTasks(Pageable pageable);
    
    /**
     * 查找指定日期范围内到期的任务
     * 
     * @param fromDate 开始日期
     * @param toDate 结束日期
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findTasksDueBetween(LocalDate fromDate, LocalDate toDate, Pageable pageable);
    
    /**
     * 查找今天到期的任务
     * 
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> findTasksDueToday(Pageable pageable);
    
    // ==================== 搜索查询 ====================
    
    /**
     * 按标题关键词搜索任务
     * 
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> searchTasksByTitle(String keyword, Pageable pageable);
    
    /**
     * 按标题和描述关键词搜索任务
     * 
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> searchTasksByTitleOrDescription(String keyword, Pageable pageable);
    
    /**
     * 组合条件搜索任务
     * 
     * @param assigneeId 分配用户ID（可选）
     * @param projectId 项目ID（可选）
     * @param status 任务状态（可选）
     * @param priority 任务优先级（可选）
     * @param keyword 关键词（可选）
     * @param pageable 分页参数
     * @return 任务列表分页
     */
    Page<TaskDto> searchTasks(UserId assigneeId, ProjectId projectId, TaskStatus status,
                             Priority priority, String keyword, Pageable pageable);
    
    // ==================== 统计查询 ====================
    
    /**
     * 统计用户的任务数量（按状态分组）
     * 
     * @param assigneeId 分配用户ID
     * @return 任务统计摘要
     */
    TaskSummaryDto getTaskSummaryByAssignee(UserId assigneeId);
    
    /**
     * 统计项目的任务数量（按状态分组）
     * 
     * @param projectId 项目ID
     * @return 任务统计摘要
     */
    TaskSummaryDto getTaskSummaryByProject(ProjectId projectId);
    
    /**
     * 统计用户在项目中的任务数量
     * 
     * @param assigneeId 分配用户ID
     * @param projectId 项目ID
     * @return 任务统计摘要
     */
    TaskSummaryDto getTaskSummaryByAssigneeAndProject(UserId assigneeId, ProjectId projectId);
    
    /**
     * 统计所有任务数量（按状态分组）
     * 
     * @return 任务统计摘要
     */
    TaskSummaryDto getOverallTaskSummary();
    
    // ==================== 工作负载查询 ====================
    
    /**
     * 查找工作负载最重的用户
     * 
     * @param limit 返回数量限制
     * @return 用户ID和任务数量的映射
     */
    List<UserId> findUsersByWorkload(int limit);
    
    /**
     * 统计用户的工作量（以小时计）
     * 
     * @param assigneeId 分配用户ID
     * @return 总估算工作量
     */
    Double getTotalEstimatedHoursByAssignee(UserId assigneeId);
    
    /**
     * 统计项目的工作量（以小时计）
     * 
     * @param projectId 项目ID
     * @return 总估算工作量
     */
    Double getTotalEstimatedHoursByProject(ProjectId projectId);
}