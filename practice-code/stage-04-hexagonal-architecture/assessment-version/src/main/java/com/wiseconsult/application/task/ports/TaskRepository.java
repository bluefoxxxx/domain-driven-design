package com.wiseconsult.application.task.ports;

import com.wiseconsult.domain.shared.UserId;
import com.wiseconsult.domain.task.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 任务存储库出站端口
 * 
 * 定义任务持久化的抽象接口，由基础设施层的适配器实现。
 * 这是六边形架构中的出站端口，应用层通过此接口访问持久化存储。
 * 
 * 设计原则：
 * 1. 面向领域模型设计，参数和返回值使用领域对象
 * 2. 提供必要的查询方法支持业务用例
 * 3. 支持分页和排序
 * 4. 不包含具体的持久化技术细节
 */
public interface TaskRepository {
    
    // ==================== 基本CRUD操作 ====================
    
    /**
     * 保存任务
     * 
     * @param task 要保存的任务
     * @return 保存后的任务
     */
    Task save(Task task);
    
    /**
     * 根据ID查找任务
     * 
     * @param taskId 任务ID
     * @return 任务对象，如果不存在返回空
     */
    Optional<Task> findById(TaskId taskId);
    
    /**
     * 检查任务是否存在
     * 
     * @param taskId 任务ID
     * @return 如果存在返回true
     */
    boolean existsById(TaskId taskId);
    
    /**
     * 删除任务
     * 
     * @param taskId 任务ID
     */
    void deleteById(TaskId taskId);
    
    /**
     * 批量保存任务
     * 
     * @param tasks 任务列表
     * @return 保存后的任务列表
     */
    List<Task> saveAll(List<Task> tasks);
    
    // ==================== 用户相关查询 ====================
    
    /**
     * 查找用户分配的任务
     * 
     * @param assigneeId 分配用户ID
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findByAssigneeId(UserId assigneeId, Pageable pageable);
    
    /**
     * 查找用户创建的任务
     * 
     * @param createdBy 创建者ID
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findByCreatedBy(UserId createdBy, Pageable pageable);
    
    /**
     * 查找用户分配的指定状态任务
     * 
     * @param assigneeId 分配用户ID
     * @param status 任务状态
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findByAssigneeIdAndStatus(UserId assigneeId, TaskStatus status, Pageable pageable);
    
    /**
     * 查找用户的活跃任务（非终止状态）
     * 
     * @param assigneeId 分配用户ID
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findActiveTasksByAssigneeId(UserId assigneeId, Pageable pageable);
    
    // ==================== 项目相关查询 ====================
    
    /**
     * 查找项目的所有任务
     * 
     * @param projectId 项目ID
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findByProjectId(ProjectId projectId, Pageable pageable);
    
    /**
     * 查找项目的指定状态任务
     * 
     * @param projectId 项目ID
     * @param status 任务状态
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findByProjectIdAndStatus(ProjectId projectId, TaskStatus status, Pageable pageable);
    
    /**
     * 查找项目的高优先级任务
     * 
     * @param projectId 项目ID
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findHighPriorityTasksByProjectId(ProjectId projectId, Pageable pageable);
    
    // ==================== 状态和优先级查询 ====================
    
    /**
     * 按状态查找任务
     * 
     * @param status 任务状态
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findByStatus(TaskStatus status, Pageable pageable);
    
    /**
     * 按优先级查找任务
     * 
     * @param priority 任务优先级
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findByPriority(Priority priority, Pageable pageable);
    
    /**
     * 查找高优先级任务
     * 
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findHighPriorityTasks(Pageable pageable);
    
    // ==================== 时间相关查询 ====================
    
    /**
     * 查找即将到期的任务（24小时内）
     * 
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findTasksDueSoon(Pageable pageable);
    
    /**
     * 查找已过期的任务
     * 
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findOverdueTasks(Pageable pageable);
    
    /**
     * 查找指定日期范围内到期的任务
     * 
     * @param fromDate 开始日期
     * @param toDate 结束日期
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findTasksDueBetween(LocalDate fromDate, LocalDate toDate, Pageable pageable);
    
    /**
     * 查找今天到期的任务
     * 
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> findTasksDueToday(Pageable pageable);
    
    // ==================== 搜索查询 ====================
    
    /**
     * 按标题关键词搜索任务
     * 
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> searchByTitle(String keyword, Pageable pageable);
    
    /**
     * 按标题和描述关键词搜索任务
     * 
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> searchByTitleOrDescription(String keyword, Pageable pageable);
    
    /**
     * 组合条件搜索任务
     * 
     * @param assigneeId 分配用户ID（可选）
     * @param projectId 项目ID（可选）
     * @param status 任务状态（可选）
     * @param priority 任务优先级（可选）
     * @param keyword 关键词（可选）
     * @param pageable 分页参数
     * @return 任务分页列表
     */
    Page<Task> searchTasks(UserId assigneeId, ProjectId projectId, TaskStatus status,
                          Priority priority, String keyword, Pageable pageable);
    
    // ==================== 统计查询 ====================
    
    /**
     * 统计用户分配的任务数量
     * 
     * @param assigneeId 分配用户ID
     * @return 任务数量
     */
    long countByAssigneeId(UserId assigneeId);
    
    /**
     * 统计用户分配的指定状态任务数量
     * 
     * @param assigneeId 分配用户ID
     * @param status 任务状态
     * @return 任务数量
     */
    long countByAssigneeIdAndStatus(UserId assigneeId, TaskStatus status);
    
    /**
     * 统计项目的任务数量
     * 
     * @param projectId 项目ID
     * @return 任务数量
     */
    long countByProjectId(ProjectId projectId);
    
    /**
     * 统计项目的指定状态任务数量
     * 
     * @param projectId 项目ID
     * @param status 任务状态
     * @return 任务数量
     */
    long countByProjectIdAndStatus(ProjectId projectId, TaskStatus status);
    
    /**
     * 统计用户在项目中的任务数量
     * 
     * @param assigneeId 分配用户ID
     * @param projectId 项目ID
     * @return 任务数量
     */
    long countByAssigneeIdAndProjectId(UserId assigneeId, ProjectId projectId);
    
    /**
     * 统计指定状态的任务数量
     * 
     * @param status 任务状态
     * @return 任务数量
     */
    long countByStatus(TaskStatus status);
    
    // ==================== 工作量统计 ====================
    
    /**
     * 统计用户的总估算工作量
     * 
     * @param assigneeId 分配用户ID
     * @return 总估算小时数
     */
    Double sumEstimatedHoursByAssigneeId(UserId assigneeId);
    
    /**
     * 统计项目的总估算工作量
     * 
     * @param projectId 项目ID
     * @return 总估算小时数
     */
    Double sumEstimatedHoursByProjectId(ProjectId projectId);
    
    /**
     * 统计用户的总实际工作量
     * 
     * @param assigneeId 分配用户ID
     * @return 总实际小时数
     */
    Double sumActualHoursByAssigneeId(UserId assigneeId);
    
    /**
     * 统计项目的总实际工作量
     * 
     * @param projectId 项目ID
     * @return 总实际小时数
     */
    Double sumActualHoursByProjectId(ProjectId projectId);
    
    // ==================== 批量操作 ====================
    
    /**
     * 批量更新任务状态
     * 
     * @param taskIds 任务ID列表
     * @param newStatus 新状态
     * @param updatedBy 更新者ID
     * @return 更新的任务数量
     */
    int batchUpdateStatus(List<TaskId> taskIds, TaskStatus newStatus, UserId updatedBy);
    
    /**
     * 批量重新分配任务
     * 
     * @param taskIds 任务ID列表
     * @param newAssigneeId 新分配用户ID
     * @param assignedBy 分配操作者ID
     * @return 更新的任务数量
     */
    int batchReassign(List<TaskId> taskIds, UserId newAssigneeId, UserId assignedBy);
}