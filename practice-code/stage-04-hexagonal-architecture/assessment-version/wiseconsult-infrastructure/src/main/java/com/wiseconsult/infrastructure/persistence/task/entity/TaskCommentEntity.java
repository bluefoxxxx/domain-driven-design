package com.wiseconsult.infrastructure.persistence.task.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.time.Instant;

/**
 * 任务评论JPA实体
 * 
 * TODO: 实现任务评论实体的完整定义
 */
@Entity
@Table(name = "task_comments")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TaskCommentEntity {
    
    @Id
    @EqualsAndHashCode.Include
    private String id;
    
    @Column(name = "content", nullable = false, length = 1000)
    private String content;
    
    @Column(name = "author_id", nullable = false, length = 50)
    private String authorId;
    
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    @Column(name = "comment_type", length = 20)
    @Enumerated(EnumType.STRING)
    private String type;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private TaskEntity task;
    
    // TODO: 实现JPA生命周期方法和便利方法
}