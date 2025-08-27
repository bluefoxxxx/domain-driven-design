package com.wiseconsult.infrastructure.persistence.task.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务JPA实体
 * 
 * 任务数据的JPA映射实体，用于数据库持久化。
 * 与领域对象分离，专注于数据持久化的需求。
 * 
 * 学习要点：
 * 1. JPA实体的设计原则
 * 2. 领域对象与持久化对象的分离
 * 3. JPA注解的使用
 * 4. 关联关系的映射
 * 5. 数据库表结构设计
 * 
 * 设计原则：
 * - 贫血模型：只包含数据，不包含业务逻辑
 * - 数据库优先：优化数据库访问性能
 * - 版本控制：支持乐观锁
 * - 审计字段：记录创建和更新信息
 * 
 * TODO: 实现任务JPA实体的完整定义
 */
@Entity
@Table(name = "tasks")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TaskEntity {
    
    /**
     * 主键ID
     */
    @Id
    @EqualsAndHashCode.Include
    private String id;
    
    /**
     * 任务标题
     */
    @Column(name = "title", nullable = false, length = 100)
    private String title;
    
    /**
     * 任务描述
     */
    @Column(name = "description", length = 2000)
    private String description;
    
    /**
     * 任务优先级
     */
    @Column(name = "priority", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private String priority;
    
    /**
     * 任务状态
     */
    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private String status;
    
    /**
     * 任务负责人ID
     */
    @Column(name = "assignee_id", length = 50)
    private String assigneeId;
    
    /**
     * 所属项目ID
     */
    @Column(name = "project_id", nullable = false, length = 50)
    private String projectId;
    
    /**
     * 任务截止时间
     */
    @Column(name = "deadline")
    private LocalDateTime deadline;
    
    /**
     * 是否为硬性截止时间
     */
    @Column(name = "is_hard_deadline", nullable = false)
    private boolean isHardDeadline = false;
    
    /**
     * 任务创建者ID
     */
    @Column(name = "created_by", nullable = false, length = 50)
    private String createdBy;
    
    /**
     * 任务创建时间
     */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    /**
     * 任务更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    
    /**
     * 任务完成时间
     */
    @Column(name = "completed_at")
    private Instant completedAt;
    
    /**
     * 预估工作时间（小时）
     */
    @Column(name = "estimated_hours")
    private Integer estimatedHours;
    
    /**
     * 实际工作时间（小时）
     */
    @Column(name = "actual_hours")
    private Integer actualHours;
    
    /**
     * 版本号（乐观锁）
     */
    @Version
    @Column(name = "version")
    private Long version;
    
    /**
     * TODO: 任务评论一对多关系
     * 
     * 使用@OneToMany注解建立一对多关系
     * 配置级联操作和懒加载
     */
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TaskCommentEntity> comments;
    
    /**
     * TODO: 任务标签多对多关系
     * 
     * 使用@ManyToMany注解建立多对多关系
     * 配置中间表和级联操作
     */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
        name = "task_tags",
        joinColumns = @JoinColumn(name = "task_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private List<TaskTagEntity> tags;
    
    /**
     * TODO: 实现JPA生命周期方法
     * 
     * 在保存前自动设置创建时间和更新时间
     */
    @PrePersist
    public void prePersist() {
        // TODO: 实现保存前处理逻辑
        throw new UnsupportedOperationException("请实现JPA保存前处理逻辑");
    }
    
    /**
     * TODO: 实现JPA生命周期方法
     * 
     * 在更新前自动设置更新时间
     */
    @PreUpdate
    public void preUpdate() {
        // TODO: 实现更新前处理逻辑
        throw new UnsupportedOperationException("请实现JPA更新前处理逻辑");
    }
    
    /**
     * TODO: 实现便利方法 - 添加评论
     * 
     * @param comment 评论实体
     */
    public void addComment(TaskCommentEntity comment) {
        // TODO: 实现添加评论逻辑
        throw new UnsupportedOperationException("请实现添加评论逻辑");
    }
    
    /**
     * TODO: 实现便利方法 - 添加标签
     * 
     * @param tag 标签实体
     */
    public void addTag(TaskTagEntity tag) {
        // TODO: 实现添加标签逻辑
        throw new UnsupportedOperationException("请实现添加标签逻辑");
    }
    
    /**
     * TODO: 实现便利方法 - 移除标签
     * 
     * @param tag 标签实体
     */
    public void removeTag(TaskTagEntity tag) {
        // TODO: 实现移除标签逻辑
        throw new UnsupportedOperationException("请实现移除标签逻辑");
    }
}