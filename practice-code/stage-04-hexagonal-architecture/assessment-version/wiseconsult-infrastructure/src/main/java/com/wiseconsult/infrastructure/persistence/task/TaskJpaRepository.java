package com.wiseconsult.infrastructure.persistence.task;

import com.wiseconsult.infrastructure.persistence.task.entity.TaskEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 任务JPA仓储接口
 * 
 * 继承Spring Data JPA的标准仓储接口，提供基础的CRUD操作。
 * 同时添加自定义查询方法支持复杂的业务查询需求。
 * 
 * 学习要点：
 * 1. Spring Data JPA的使用
 * 2. 自定义查询方法的命名规则
 * 3. JPQL和原生SQL的使用
 * 4. 分页和排序的处理
 * 5. Specification模式的应用
 * 
 * TODO: 实现JPA仓储接口的完整定义
 */
@Repository
public interface TaskJpaRepository extends JpaRepository<TaskEntity, String>, 
                                           JpaSpecificationExecutor<TaskEntity> {
    
    /**
     * TODO: 根据用户ID查找任务
     * 
     * 查找用户创建的或分配给用户的任务
     * 
     * @param createdBy 创建者ID
     * @param assigneeId 负责人ID
     * @param pageable 分页参数
     * @return 分页的任务实体列表
     */
    @Query("SELECT t FROM TaskEntity t WHERE t.createdBy = :createdBy OR t.assigneeId = :assigneeId")
    Page<TaskEntity> findByUserRelated(@Param("createdBy") String createdBy, 
                                      @Param("assigneeId") String assigneeId, 
                                      Pageable pageable);
    
    /**
     * TODO: 根据项目ID查找任务
     * 
     * @param projectId 项目ID
     * @param pageable 分页参数
     * @return 分页的任务实体列表
     */
    Page<TaskEntity> findByProjectId(String projectId, Pageable pageable);
    
    /**
     * TODO: 根据项目ID和状态查找任务
     * 
     * @param projectId 项目ID
     * @param status 任务状态
     * @param pageable 分页参数
     * @return 分页的任务实体列表
     */
    Page<TaskEntity> findByProjectIdAndStatus(String projectId, String status, Pageable pageable);
    
    /**
     * TODO: 查找逾期任务
     * 
     * 查找截止时间早于当前时间且状态不为已完成或已取消的任务
     * 
     * @param currentTime 当前时间
     * @param pageable 分页参数
     * @return 分页的逾期任务列表
     */
    @Query("SELECT t FROM TaskEntity t WHERE t.deadline < :currentTime " +
           "AND t.status NOT IN ('COMPLETED', 'CANCELLED')")
    Page<TaskEntity> findOverdueTasks(@Param("currentTime") LocalDateTime currentTime, 
                                     Pageable pageable);
    
    /**
     * TODO: 查找用户相关的逾期任务
     * 
     * @param userId 用户ID
     * @param currentTime 当前时间
     * @param pageable 分页参数
     * @return 分页的逾期任务列表
     */
    @Query("SELECT t FROM TaskEntity t WHERE (t.createdBy = :userId OR t.assigneeId = :userId) " +
           "AND t.deadline < :currentTime AND t.status NOT IN ('COMPLETED', 'CANCELLED')")
    Page<TaskEntity> findOverdueTasksByUser(@Param("userId") String userId,
                                           @Param("currentTime") LocalDateTime currentTime,
                                           Pageable pageable);
    
    /**
     * TODO: 查找即将到期的任务
     * 
     * @param startTime 开始时间（当前时间）
     * @param endTime 结束时间（当前时间+阈值）
     * @param pageable 分页参数
     * @return 分页的即将到期任务列表
     */
    @Query("SELECT t FROM TaskEntity t WHERE t.deadline BETWEEN :startTime AND :endTime " +
           "AND t.status NOT IN ('COMPLETED', 'CANCELLED')")
    Page<TaskEntity> findDueSoonTasks(@Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime,
                                     Pageable pageable);
    
    /**
     * TODO: 查找高优先级任务
     * 
     * @param priorities 高优先级列表
     * @param pageable 分页参数
     * @return 分页的高优先级任务列表
     */
    Page<TaskEntity> findByPriorityIn(List<String> priorities, Pageable pageable);
    
    /**
     * TODO: 查找用户的待办任务
     * 
     * 查找分配给用户且状态为OPEN或IN_PROGRESS的任务
     * 
     * @param assigneeId 负责人ID
     * @param statuses 待办状态列表
     * @param pageable 分页参数
     * @return 分页的待办任务列表
     */
    Page<TaskEntity> findByAssigneeIdAndStatusIn(String assigneeId, List<String> statuses, Pageable pageable);
    
    /**
     * TODO: 查找用户创建的任务
     * 
     * @param createdBy 创建者ID
     * @param pageable 分页参数
     * @return 分页的任务列表
     */
    Page<TaskEntity> findByCreatedBy(String createdBy, Pageable pageable);
    
    /**
     * TODO: 查找最近更新的任务
     * 
     * @param since 起始时间
     * @param pageable 分页参数
     * @return 分页的最近更新任务列表
     */
    Page<TaskEntity> findByUpdatedAtAfter(LocalDateTime since, Pageable pageable);
    
    /**
     * TODO: 查找用户相关的最近更新任务
     * 
     * @param userId 用户ID
     * @param since 起始时间
     * @param pageable 分页参数
     * @return 分页的最近更新任务列表
     */
    @Query("SELECT t FROM TaskEntity t WHERE (t.createdBy = :userId OR t.assigneeId = :userId) " +
           "AND t.updatedAt > :since")
    Page<TaskEntity> findRecentlyUpdatedByUser(@Param("userId") String userId,
                                              @Param("since") LocalDateTime since,
                                              Pageable pageable);
    
    /**
     * TODO: 根据标题关键词搜索任务
     * 
     * @param keyword 搜索关键词
     * @param pageable 分页参数
     * @return 分页的搜索结果
     */
    @Query("SELECT t FROM TaskEntity t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<TaskEntity> findByTitleContainingIgnoreCase(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * TODO: 根据标题和描述关键词搜索任务
     * 
     * @param keyword 搜索关键词
     * @param pageable 分页参数
     * @return 分页的搜索结果
     */
    @Query("SELECT t FROM TaskEntity t WHERE " +
           "LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<TaskEntity> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * TODO: 获取任务统计信息
     * 
     * 返回各种状态的任务数量统计
     * 
     * @param projectId 项目ID（可选）
     * @return 统计信息的投影对象
     */
    @Query("SELECT " +
           "COUNT(t) as totalCount, " +
           "SUM(CASE WHEN t.status = 'COMPLETED' THEN 1 ELSE 0 END) as completedCount, " +
           "SUM(CASE WHEN t.status = 'IN_PROGRESS' THEN 1 ELSE 0 END) as inProgressCount, " +
           "SUM(CASE WHEN t.deadline < CURRENT_TIMESTAMP AND t.status NOT IN ('COMPLETED', 'CANCELLED') THEN 1 ELSE 0 END) as overdueCount, " +
           "SUM(CASE WHEN t.priority IN ('HIGH', 'URGENT') THEN 1 ELSE 0 END) as highPriorityCount " +
           "FROM TaskEntity t " +
           "WHERE (:projectId IS NULL OR t.projectId = :projectId)")
    TaskStatisticsProjection getStatistics(@Param("projectId") String projectId);
    
    /**
     * TODO: 获取用户相关的任务统计信息
     * 
     * @param userId 用户ID
     * @return 统计信息的投影对象
     */
    @Query("SELECT " +
           "COUNT(t) as totalCount, " +
           "SUM(CASE WHEN t.status = 'COMPLETED' THEN 1 ELSE 0 END) as completedCount, " +
           "SUM(CASE WHEN t.status = 'IN_PROGRESS' THEN 1 ELSE 0 END) as inProgressCount, " +
           "SUM(CASE WHEN t.deadline < CURRENT_TIMESTAMP AND t.status NOT IN ('COMPLETED', 'CANCELLED') THEN 1 ELSE 0 END) as overdueCount, " +
           "SUM(CASE WHEN t.priority IN ('HIGH', 'URGENT') THEN 1 ELSE 0 END) as highPriorityCount " +
           "FROM TaskEntity t " +
           "WHERE t.createdBy = :userId OR t.assigneeId = :userId")
    TaskStatisticsProjection getStatisticsByUser(@Param("userId") String userId);
    
    /**
     * TODO: 批量更新任务状态
     * 
     * @param taskIds 任务ID列表
     * @param newStatus 新状态
     * @param updateTime 更新时间
     * @return 影响的记录数
     */
    @Query("UPDATE TaskEntity t SET t.status = :newStatus, t.updatedAt = :updateTime WHERE t.id IN :taskIds")
    int batchUpdateStatus(@Param("taskIds") List<String> taskIds,
                         @Param("newStatus") String newStatus,
                         @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * TODO: 定义统计信息投影接口
     * 
     * 用于接收统计查询的结果
     */
    interface TaskStatisticsProjection {
        Long getTotalCount();
        Long getCompletedCount();
        Long getInProgressCount();
        Long getOverdueCount();
        Long getHighPriorityCount();
    }
}