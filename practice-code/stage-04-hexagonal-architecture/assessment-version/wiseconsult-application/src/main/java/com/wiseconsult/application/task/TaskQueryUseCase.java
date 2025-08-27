package com.wiseconsult.application.task;

import com.wiseconsult.application.task.dto.TaskDto;
import com.wiseconsult.application.task.dto.TaskSummaryDto;
import com.wiseconsult.application.task.query.TaskSearchQuery;
import com.wiseconsult.application.common.PageRequest;
import com.wiseconsult.application.common.PagedResult;
import com.wiseconsult.domain.task.TaskId;
import com.wiseconsult.domain.task.TaskStatus;
import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.user.UserId;
import com.wiseconsult.domain.project.ProjectId;

import java.util.List;
import java.util.Optional;

/**
 * 任务查询用例接口
 * 
 * 定义所有与任务查询相关的用例操作。
 * 遵循CQRS模式，将查询操作与命令操作分离。
 * 
 * 学习要点：
 * 1. CQRS模式在应用服务中的实现
 * 2. 查询对象和DTO的设计
 * 3. 分页查询的处理
 * 4. 复杂查询条件的封装
 * 5. 只读操作的优化设计
 * 
 * 设计原则：
 * - 查询方法不应该修改系统状态
 * - 使用专门的DTO返回查询结果
 * - 支持灵活的查询条件组合
 * - 考虑性能优化和缓存策略
 * - 提供不同粒度的查询方法
 * 
 * TODO: 实现任务查询用例接口的完整定义
 */
public interface TaskQueryUseCase {
    
    /**
     * TODO: 定义根据ID查询任务方法
     * 
     * 用例描述：通过任务ID查询单个任务的详细信息
     * 返回完整的任务信息，包括评论、标签等
     * 
     * @param taskId 任务ID
     * @return 任务DTO，如果任务不存在则返回空
     */
    Optional<TaskDto> getTaskById(TaskId taskId);
    
    /**
     * TODO: 定义根据ID查询任务摘要方法
     * 
     * 用例描述：查询任务的基本信息，不包括评论等详细数据
     * 适用于列表显示等场景，提高查询性能
     * 
     * @param taskId 任务ID
     * @return 任务摘要DTO
     */
    Optional<TaskSummaryDto> getTaskSummaryById(TaskId taskId);
    
    /**
     * TODO: 定义查询用户任务列表方法
     * 
     * 用例描述：查询指定用户相关的任务列表
     * 包括用户创建的任务和分配给用户的任务
     * 
     * @param userId 用户ID
     * @param pageRequest 分页请求
     * @return 分页的任务摘要列表
     */
    PagedResult<TaskSummaryDto> getTasksByUser(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查询项目任务列表方法
     * 
     * 用例描述：查询指定项目下的所有任务
     * 支持按状态、优先级等条件筛选
     * 
     * @param projectId 项目ID
     * @param status 任务状态（可选）
     * @param priority 任务优先级（可选）
     * @param pageRequest 分页请求
     * @return 分页的任务摘要列表
     */
    PagedResult<TaskSummaryDto> getTasksByProject(ProjectId projectId, 
                                                 TaskStatus status, 
                                                 Priority priority,
                                                 PageRequest pageRequest);
    
    /**
     * TODO: 定义搜索任务方法
     * 
     * 用例描述：根据复合条件搜索任务
     * 支持关键词搜索、多条件组合等复杂查询
     * 
     * @param query 搜索查询条件
     * @param pageRequest 分页请求
     * @return 分页的搜索结果
     */
    PagedResult<TaskSummaryDto> searchTasks(TaskSearchQuery query, PageRequest pageRequest);
    
    /**
     * TODO: 定义查询逾期任务方法
     * 
     * 用例描述：查询所有逾期的任务
     * 用于生成逾期任务报告和提醒
     * 
     * @param userId 用户ID（可选，如果指定则只查询该用户的逾期任务）
     * @param pageRequest 分页请求
     * @return 逾期任务列表
     */
    PagedResult<TaskSummaryDto> getOverdueTasks(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查询即将到期任务方法
     * 
     * 用例描述：查询即将到期的任务（24小时内）
     * 用于提前提醒和优先级调整
     * 
     * @param userId 用户ID（可选）
     * @param pageRequest 分页请求
     * @return 即将到期的任务列表
     */
    PagedResult<TaskSummaryDto> getDueSoonTasks(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查询高优先级任务方法
     * 
     * 用例描述：查询高优先级和紧急优先级的任务
     * 用于重点关注和资源分配
     * 
     * @param userId 用户ID（可选）
     * @param pageRequest 分页请求
     * @return 高优先级任务列表
     */
    PagedResult<TaskSummaryDto> getHighPriorityTasks(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查询我的待办任务方法
     * 
     * 用例描述：查询用户的待办任务（分配给用户且未完成）
     * 按优先级和截止时间排序
     * 
     * @param userId 用户ID
     * @param pageRequest 分页请求
     * @return 待办任务列表
     */
    PagedResult<TaskSummaryDto> getMyTodoTasks(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查询我创建的任务方法
     * 
     * 用例描述：查询用户创建的所有任务
     * 包括已完成和未完成的任务
     * 
     * @param userId 用户ID
     * @param pageRequest 分页请求
     * @return 用户创建的任务列表
     */
    PagedResult<TaskSummaryDto> getMyCreatedTasks(UserId userId, PageRequest pageRequest);
    
    /**
     * TODO: 定义查询任务统计信息方法
     * 
     * 用例描述：获取任务的统计信息
     * 包括各状态任务数量、优先级分布等
     * 
     * @param projectId 项目ID（可选，如果指定则统计该项目的任务）
     * @param userId 用户ID（可选，如果指定则统计该用户相关的任务）
     * @return 任务统计信息
     */
    TaskStatistics getTaskStatistics(ProjectId projectId, UserId userId);
    
    /**
     * TODO: 定义查询最近更新任务方法
     * 
     * 用例描述：查询最近更新的任务
     * 用于活动流和动态展示
     * 
     * @param userId 用户ID（可选，如果指定则只查询用户相关的任务）
     * @param days 最近天数
     * @param pageRequest 分页请求
     * @return 最近更新的任务列表
     */
    PagedResult<TaskSummaryDto> getRecentlyUpdatedTasks(UserId userId, int days, PageRequest pageRequest);
    
    /**
     * TODO: 定义查询相关任务方法
     * 
     * 用例描述：查询与指定任务相关的其他任务
     * 基于项目、标签、负责人等关联关系
     * 
     * @param taskId 任务ID
     * @param limit 返回数量限制
     * @return 相关任务列表
     */
    List<TaskSummaryDto> getRelatedTasks(TaskId taskId, int limit);
    
    /**
     * TODO: 定义检查任务存在性方法
     * 
     * 用例描述：检查任务是否存在
     * 轻量级查询，只返回布尔值
     * 
     * @param taskId 任务ID
     * @return 如果任务存在返回true
     */
    boolean existsTask(TaskId taskId);
    
    /**
     * TODO: 定义任务统计信息内部类
     * 
     * 封装任务的各种统计数据
     */
    public static class TaskStatistics {
        private final int totalTasks;
        private final int completedTasks;
        private final int inProgressTasks;
        private final int overdueTasks;
        private final int highPriorityTasks;
        
        // TODO: 添加构造函数、getter方法和其他统计字段
        
        public TaskStatistics(int totalTasks, int completedTasks, int inProgressTasks,
                            int overdueTasks, int highPriorityTasks) {
            this.totalTasks = totalTasks;
            this.completedTasks = completedTasks;
            this.inProgressTasks = inProgressTasks;
            this.overdueTasks = overdueTasks;
            this.highPriorityTasks = highPriorityTasks;
        }
        
        // TODO: 实现getter方法和计算方法（如完成率等）
        
        public int getTotalTasks() { return totalTasks; }
        public int getCompletedTasks() { return completedTasks; }
        public int getInProgressTasks() { return inProgressTasks; }
        public int getOverdueTasks() { return overdueTasks; }
        public int getHighPriorityTasks() { return highPriorityTasks; }
        
        public double getCompletionRate() {
            return totalTasks > 0 ? (double) completedTasks / totalTasks * 100 : 0.0;
        }
    }
}