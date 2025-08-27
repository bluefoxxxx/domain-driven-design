package com.wiseconsult.infrastructure.persistence.task.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.util.List;

/**
 * 任务标签JPA实体
 * 
 * TODO: 实现任务标签实体的完整定义
 */
@Entity
@Table(name = "task_tags")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TaskTagEntity {
    
    @Id
    @EqualsAndHashCode.Include
    private String id;
    
    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;
    
    @Column(name = "color", length = 7)
    private String color;
    
    @ManyToMany(mappedBy = "tags", fetch = FetchType.LAZY)
    private List<TaskEntity> tasks;
    
    // TODO: 实现便利方法
}