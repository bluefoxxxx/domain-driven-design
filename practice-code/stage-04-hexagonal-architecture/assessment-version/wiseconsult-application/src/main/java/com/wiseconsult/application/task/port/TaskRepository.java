package com.wiseconsult.application.task.port;

import com.wiseconsult.domain.task.Task;
import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.task.TaskStatus;
import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.user.UserId;
import com.wiseconsult.domain.project.ProjectId;
import com.wiseconsult.application.task.query.TaskSearchQuery;
import com.wiseconsult.application.common.PageRequest;
import com.wiseconsult.application.common.PagedResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 任务仓储接口（输出端口）
 * 
 * 定义任务持久化的契约，由基础设施层实现。
 * 这是六边形架构中的输出端口，应用层通过此接口与外部存储交互。
 * 
 * 学习要点：
 * 1. 仓储模式的设计原则
 * 2. 输出端口在六边形架构中的作用
 * 3. 领域驱动设计中的仓储概念
 * 4. 接口隔离和依赖倒置原则
 * 5. 查询方法的分层设计
 * 
 * 设计原则：
 * - 面向领域对象设计，而非数据库表
 * - 提供丰富的查询方法支持业务场景
 * - 保持接口的稳定性和向后兼容性
 * - 支持事务边界的控制
 * - 考虑性能优化的可能性
 * 
 * TODO: 实现任务仓储接口的完整定义
 */
public interface TaskRepository {
    
    /**
     * TODO: 定义保存任务方法
     * 
     * 保存任务到存储系统。支持新增和更新操作。
     * 
     * @param task 要保存的任务聚合
     * @return 保存后的任务聚合
     * @throws RepositoryException 如果保存操作失败
     */
    Task save(Task task);
    
    /**
     * TODO: 定义根据ID查找任务方法
     * 
     * @param taskId 任务ID
     * @return 任务聚合，如果不存在则返回空
     */
    Optional<Task> findById(TaskId taskId);
    
    /**
     * TODO: 定义根据ID删除任务方法
     * 
     * 物理删除任务（慎用），通常建议使用状态标记软删除
     * 
     * @param taskId 任务ID
     * @return 如果删除成功返回true
     */
    boolean deleteById(TaskId taskId);
    
    /**
     * TODO: 定义检查任务存在性方法
     * 
     * 轻量级检查，不加载完整的任务数据
     * 
     * @param taskId 任务ID
     * @return 如果任务存在返回true
     */
    boolean existsById(TaskId taskId);
    
    /**
     * TODO: 定义查找用户任务方法
     * 
     * 查找指定用户相关的任务（创建或负责）
     * 
     * @param userId 用户ID
     * @param pageRequest 分页请求
     * @return 分页的任务列表
     */
    PagedResult<Task> findByUser(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查找项目任务方法
     * 
     * @param projectId 项目ID
     * @param status 任务状态（可选）
     * @param priority 任务优先级（可选）
     * @param pageRequest 分页请求
     * @return 分页的任务列表
     */
    PagedResult<Task> findByProject(ProjectId projectId, TaskStatus status, 
                                   Priority priority, PageRequest pageRequest);
    
    /**
     * TODO: 定义搜索任务方法
     * 
     * 根据复合条件搜索任务
     * 
     * @param query 搜索查询条件
     * @param pageRequest 分页请求
     * @return 分页的搜索结果
     */
    PagedResult<Task> search(TaskSearchQuery query, PageRequest pageRequest);
    
    /**
     * TODO: 定义查找逾期任务方法
     * 
     * @param userId 用户ID（可选）
     * @param pageRequest 分页请求
     * @return 逾期任务列表
     */
    PagedResult<Task> findOverdueTasks(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查找即将到期任务方法
     * 
     * @param userId 用户ID（可选）
     * @param hoursThreshold 提前小时数阈值
     * @param pageRequest 分页请求
     * @return 即将到期的任务列表
     */
    PagedResult<Task> findDueSoonTasks(UserId userId, int hoursThreshold, PageRequest pageRequest);
    
    /**
     * TODO: 定义查找高优先级任务方法
     * 
     * @param userId 用户ID（可选）
     * @param pageRequest 分页请求
     * @return 高优先级任务列表
     */
    PagedResult<Task> findHighPriorityTasks(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查找用户待办任务方法
     * 
     * 查找分配给用户且未完成的任务
     * 
     * @param userId 用户ID
     * @param pageRequest 分页请求
     * @return 待办任务列表
     */
    PagedResult<Task> findUserTodoTasks(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查找用户创建的任务方法
     * 
     * @param userId 用户ID
     * @param pageRequest 分页请求
     * @return 用户创建的任务列表
     */
    PagedResult<Task> findUserCreatedTasks(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查找最近更新任务方法
     * 
     * @param userId 用户ID（可选）
     * @param since 起始时间
     * @param pageRequest 分页请求
     * @return 最近更新的任务列表
     */
    PagedResult<Task> findRecentlyUpdated(UserId userId, LocalDateTime since, PageRequest pageRequest);
    
    /**
     * TODO: 定义查找相关任务方法
     * 
     * 基于项目、标签、负责人等关联关系查找相关任务
     * 
     * @param taskId 基准任务ID
     * @param limit 返回数量限制
     * @return 相关任务列表
     */
    List<Task> findRelatedTasks(TaskId taskId, int limit);
    
    /**
     * TODO: 定义批量查找方法
     * 
     * @param taskIds 任务ID列表
     * @return 任务列表
     */
    List<Task> findByIds(List<TaskId> taskIds);
    
    /**
     * TODO: 定义统计方法
     * 
     * 获取任务统计信息，支持按项目和用户分组
     * 
     * @param projectId 项目ID（可选）
     * @param userId 用户ID（可选）
     * @return 统计信息
     */
    TaskStatistics getStatistics(ProjectId projectId, UserId userId);
    
    /**
     * TODO: 定义计数方法
     * 
     * 根据查询条件计算任务总数
     * 
     * @param query 查询条件
     * @return 任务总数
     */
    long count(TaskSearchQuery query);
    
    /**
     * TODO: 定义批量更新状态方法
     * 
     * 批量更新多个任务的状态
     * 
     * @param taskIds 任务ID列表
     * @param newStatus 新状态
     * @return 成功更新的任务数量
     */
    int batchUpdateStatus(List<TaskId> taskIds, TaskStatus newStatus);
    
    /**
     * TODO: 定义任务统计信息内部类
     */
    public static class TaskStatistics {
        private final long totalTasks;
        private final long completedTasks;
        private final long inProgressTasks;
        private final long overdueTasks;
        private final long highPriorityTasks;
        
        public TaskStatistics(long totalTasks, long completedTasks, long inProgressTasks,
                            long overdueTasks, long highPriorityTasks) {
            this.totalTasks = totalTasks;
            this.completedTasks = completedTasks;
            this.inProgressTasks = inProgressTasks;
            this.overdueTasks = overdueTasks;
            this.highPriorityTasks = highPriorityTasks;
        }
        
        // TODO: 实现getter方法和计算方法
        public long getTotalTasks() { return totalTasks; }
        public long getCompletedTasks() { return completedTasks; }
        public long getInProgressTasks() { return inProgressTasks; }
        public long getOverdueTasks() { return overdueTasks; }
        public long getHighPriorityTasks() { return highPriorityTasks; }
        
        public double getCompletionRate() {
            return totalTasks > 0 ? (double) completedTasks / totalTasks * 100 : 0.0;
        }
    }
    
    /**
     * TODO: 定义仓储异常类
     */
    class RepositoryException extends RuntimeException {
        public RepositoryException(String message) {
            super(message);
        }
        
        public RepositoryException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}