package com.wiseconsult.application.task.query;

import com.wiseconsult.domain.task.TaskStatus;
import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.user.UserId;
import com.wiseconsult.domain.project.ProjectId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 任务搜索查询对象
 * 
 * 封装任务搜索的复合条件。
 * 支持多种搜索条件的组合。
 * 
 * 学习要点：
 * 1. 查询对象的设计模式
 * 2. 复杂搜索条件的封装
 * 3. 可选参数的处理
 * 4. 查询性能的考虑
 * 
 * TODO: 实现任务搜索查询的完整功能
 */
@Getter
@Builder
public final class TaskSearchQuery {
    
    /**
     * 关键词搜索（标题和描述）
     */
    private final String keyword;
    
    /**
     * 任务状态列表
     */
    private final Set<TaskStatus> statuses;
    
    /**
     * 优先级列表
     */
    private final Set<Priority> priorities;
    
    /**
     * 负责人ID列表
     */
    private final Set<UserId> assigneeIds;
    
    /**
     * 创建者ID列表
     */
    private final Set<UserId> creatorIds;
    
    /**
     * 项目ID列表
     */
    private final Set<ProjectId> projectIds;
    
    /**
     * 标签列表（AND关系：任务必须包含所有指定标签）
     */
    private final List<String> tags;
    
    /**
     * 创建时间范围 - 开始时间
     */
    private final LocalDateTime createdAfter;
    
    /**
     * 创建时间范围 - 结束时间
     */
    private final LocalDateTime createdBefore;
    
    /**
     * 截止时间范围 - 开始时间
     */
    private final LocalDateTime dueAfter;
    
    /**
     * 截止时间范围 - 结束时间
     */
    private final LocalDateTime dueBefore;
    
    /**
     * 是否只查询逾期任务
     */
    @Builder.Default
    private final boolean overdueOnly = false;
    
    /**
     * 是否只查询即将到期任务
     */
    @Builder.Default
    private final boolean dueSoonOnly = false;
    
    /**
     * 是否只查询高优先级任务
     */
    @Builder.Default
    private final boolean highPriorityOnly = false;
    
    /**
     * 预估工作时间范围 - 最小值
     */
    private final Integer minEstimatedHours;
    
    /**
     * 预估工作时间范围 - 最大值
     */
    private final Integer maxEstimatedHours;
    
    /**
     * TODO: 实现业务方法 - 检查是否有关键词搜索
     * 
     * @return 如果有关键词搜索返回true
     */
    public boolean hasKeyword() {
        // TODO: 实现关键词搜索检查逻辑
        throw new UnsupportedOperationException("请实现关键词搜索检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否有状态过滤
     * 
     * @return 如果有状态过滤返回true
     */
    public boolean hasStatusFilter() {
        // TODO: 实现状态过滤检查逻辑
        throw new UnsupportedOperationException("请实现状态过滤检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否有时间范围过滤
     * 
     * @return 如果有时间范围过滤返回true
     */
    public boolean hasTimeRangeFilter() {
        // TODO: 实现时间范围过滤检查逻辑
        throw new UnsupportedOperationException("请实现时间范围过滤检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为空查询
     * 
     * 空查询：所有搜索条件都为空
     * 
     * @return 如果是空查询返回true
     */
    public boolean isEmpty() {
        // TODO: 实现空查询检查逻辑
        throw new UnsupportedOperationException("请实现空查询检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取查询复杂度
     * 
     * 根据查询条件的数量和类型评估查询复杂度
     * 
     * @return 查询复杂度级别
     */
    public QueryComplexity getComplexity() {
        // TODO: 实现查询复杂度评估逻辑
        throw new UnsupportedOperationException("请实现查询复杂度评估逻辑");
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建简单关键词搜索
     * 
     * @param keyword 搜索关键词
     * @return 搜索查询对象
     */
    public static TaskSearchQuery keyword(String keyword) {
        // TODO: 实现简单关键词搜索创建逻辑
        throw new UnsupportedOperationException("请实现简单关键词搜索创建逻辑");
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建用户任务搜索
     * 
     * @param userId 用户ID
     * @return 搜索查询对象
     */
    public static TaskSearchQuery byUser(UserId userId) {
        // TODO: 实现用户任务搜索创建逻辑
        throw new UnsupportedOperationException("请实现用户任务搜索创建逻辑");
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建项目任务搜索
     * 
     * @param projectId 项目ID
     * @return 搜索查询对象
     */
    public static TaskSearchQuery byProject(ProjectId projectId) {
        // TODO: 实现项目任务搜索创建逻辑
        throw new UnsupportedOperationException("请实现项目任务搜索创建逻辑");
    }
    
    /**
     * 查询复杂度枚举
     */
    public enum QueryComplexity {
        SIMPLE("简单"),
        MODERATE("中等"),
        COMPLEX("复杂"),
        VERY_COMPLEX("非常复杂");
        
        private final String displayName;
        
        QueryComplexity(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
}