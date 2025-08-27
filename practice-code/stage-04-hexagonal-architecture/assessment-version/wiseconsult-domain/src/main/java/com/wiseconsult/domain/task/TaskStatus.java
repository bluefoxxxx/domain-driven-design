package com.wiseconsult.domain.task;

import java.util.Set;

/**
 * 任务状态枚举
 * 
 * 定义任务在生命周期中的各种状态及其转换规则。
 * 任务状态转换遵循业务流程，确保状态变更的合理性。
 * 
 * 学习要点：
 * 1. 状态模式在枚举中的应用
 * 2. 状态转换的业务规则封装
 * 3. 有限状态机的设计思想
 * 4. 领域驱动设计中的状态管理
 * 
 * 状态转换规则：
 * DRAFT -> OPEN, CANCELLED
 * OPEN -> IN_PROGRESS, CANCELLED
 * IN_PROGRESS -> COMPLETED, CANCELLED, OPEN
 * COMPLETED -> (终态，不可转换)
 * CANCELLED -> OPEN (可重新激活)
 * 
 * TODO: 实现任务状态的完整业务逻辑
 */
public enum TaskStatus {
    
    /**
     * 草稿状态 - 任务刚创建，尚未正式开始
     */
    DRAFT("草稿", "任务处于草稿状态，尚未正式发布", false, true),
    
    /**
     * 开放状态 - 任务已发布，等待执行
     */
    OPEN("开放", "任务已发布，等待被认领或分配", false, true),
    
    /**
     * 进行中状态 - 任务正在执行
     */
    IN_PROGRESS("进行中", "任务正在执行中", false, true),
    
    /**
     * 已完成状态 - 任务已成功完成
     */
    COMPLETED("已完成", "任务已成功完成", true, false),
    
    /**
     * 已取消状态 - 任务被取消
     */
    CANCELLED("已取消", "任务已被取消", true, true);
    
    /**
     * 状态显示名称
     */
    private final String displayName;
    
    /**
     * 状态描述
     */
    private final String description;
    
    /**
     * 是否为终态（不可再转换）
     */
    private final boolean isFinal;
    
    /**
     * 是否可编辑任务内容
     */
    private final boolean canEdit;
    
    /**
     * 构造函数
     * 
     * @param displayName 显示名称
     * @param description 描述
     * @param isFinal 是否为终态
     * @param canEdit 是否可编辑
     */
    TaskStatus(String displayName, String description, boolean isFinal, boolean canEdit) {
        this.displayName = displayName;
        this.description = description;
        this.isFinal = isFinal;
        this.canEdit = canEdit;
    }
    
    /**
     * TODO: 实现静态方法 - 获取初始状态
     * 
     * 任务创建时的默认状态
     * 
     * @return 初始状态（通常是DRAFT）
     */
    public static TaskStatus getInitialStatus() {
        // TODO: 返回初始状态
        throw new UnsupportedOperationException("请实现获取初始状态的逻辑");
    }
    
    /**
     * TODO: 实现静态方法 - 从显示名称获取状态
     * 
     * 提示：
     * 1. 实现不区分大小写的匹配
     * 2. 支持英文状态名匹配
     * 3. 处理null和空字符串情况
     * 
     * @param displayName 显示名称
     * @return 对应的状态枚举
     * @throws IllegalArgumentException 如果名称无效
     */
    public static TaskStatus fromDisplayName(String displayName) {
        // TODO: 实现从显示名称获取状态的逻辑
        throw new UnsupportedOperationException("请实现从显示名称获取状态的逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否可以转换到目标状态
     * 
     * 状态转换规则：
     * - DRAFT -> OPEN, CANCELLED
     * - OPEN -> IN_PROGRESS, CANCELLED  
     * - IN_PROGRESS -> COMPLETED, CANCELLED, OPEN
     * - COMPLETED -> 无法转换（终态）
     * - CANCELLED -> OPEN（重新激活）
     * 
     * @param targetStatus 目标状态
     * @return 如果可以转换返回true
     */
    public boolean canTransitionTo(TaskStatus targetStatus) {
        // TODO: 实现状态转换检查逻辑
        throw new UnsupportedOperationException("请实现状态转换检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取可转换的状态列表
     * 
     * 提示：
     * 1. 根据当前状态，返回所有可转换的目标状态
     * 2. 使用Set集合确保唯一性
     * 3. 考虑业务规则的限制
     * 
     * @return 可转换的状态集合
     */
    public Set<TaskStatus> getAvailableTransitions() {
        // TODO: 实现获取可转换状态列表的逻辑
        throw new UnsupportedOperationException("请实现获取可转换状态列表的逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为活跃状态
     * 
     * 活跃状态定义：非终态且可编辑的状态
     * 
     * @return 如果是活跃状态返回true
     */
    public boolean isActive() {
        // TODO: 实现活跃状态检查逻辑
        throw new UnsupportedOperationException("请实现活跃状态检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为工作状态
     * 
     * 工作状态定义：任务正在被处理的状态（IN_PROGRESS）
     * 
     * @return 如果是工作状态返回true
     */
    public boolean isInWork() {
        // TODO: 实现工作状态检查逻辑
        throw new UnsupportedOperationException("请实现工作状态检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否需要关注
     * 
     * 需要关注的状态：OPEN（等待处理）和IN_PROGRESS（进行中）
     * 
     * @return 如果需要关注返回true
     */
    public boolean requiresAttention() {
        // TODO: 实现需要关注检查逻辑
        throw new UnsupportedOperationException("请实现需要关注检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取状态对应的进度百分比
     * 
     * 进度映射：
     * - DRAFT: 0%
     * - OPEN: 10%
     * - IN_PROGRESS: 50%
     * - COMPLETED: 100%
     * - CANCELLED: 0%
     * 
     * @return 状态对应的进度百分比（0-100）
     */
    public int getProgressPercentage() {
        // TODO: 实现进度百分比计算逻辑
        throw new UnsupportedOperationException("请实现进度百分比计算逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取状态对应的颜色代码
     * 
     * 颜色映射（用于UI显示）：
     * - DRAFT: 灰色 (#6c757d)
     * - OPEN: 蓝色 (#007bff)
     * - IN_PROGRESS: 橙色 (#fd7e14)
     * - COMPLETED: 绿色 (#28a745)
     * - CANCELLED: 红色 (#dc3545)
     * 
     * @return 状态对应的十六进制颜色代码
     */
    public String getColorCode() {
        // TODO: 实现状态颜色代码获取逻辑
        throw new UnsupportedOperationException("请实现状态颜色代码获取逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取状态图标
     * 
     * 图标映射（FontAwesome图标类名）：
     * - DRAFT: fa-file-text
     * - OPEN: fa-folder-open
     * - IN_PROGRESS: fa-spinner
     * - COMPLETED: fa-check-circle
     * - CANCELLED: fa-times-circle
     * 
     * @return 状态对应的图标类名
     */
    public String getIconClass() {
        // TODO: 实现状态图标获取逻辑
        throw new UnsupportedOperationException("请实现状态图标获取逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取状态转换所需的权限级别
     * 
     * 权限级别定义：
     * - 转换到OPEN: 普通权限
     * - 转换到IN_PROGRESS: 执行权限
     * - 转换到COMPLETED: 执行权限
     * - 转换到CANCELLED: 管理权限
     * - 从CANCELLED恢复: 管理权限
     * 
     * @param targetStatus 目标状态
     * @return 所需的权限级别枚举
     */
    public PermissionLevel getRequiredPermissionFor(TaskStatus targetStatus) {
        // TODO: 实现权限级别获取逻辑
        throw new UnsupportedOperationException("请实现权限级别获取逻辑");
    }
    
    /**
     * 权限级别枚举
     */
    public enum PermissionLevel {
        VIEWER("查看者", 1),
        CONTRIBUTOR("贡献者", 2),
        EXECUTOR("执行者", 3),
        MANAGER("管理者", 4),
        ADMIN("管理员", 5);
        
        private final String name;
        private final int level;
        
        PermissionLevel(String name, int level) {
            this.name = name;
            this.level = level;
        }
        
        public String getName() {
            return name;
        }
        
        public int getLevel() {
            return level;
        }
        
        public boolean hasPermission(PermissionLevel required) {
            return this.level >= required.level;
        }
    }
    
    /**
     * 获取显示名称
     * 
     * @return 状态显示名称
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * 获取描述
     * 
     * @return 状态描述
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * 是否为终态
     * 
     * @return 如果是终态返回true
     */
    public boolean isFinal() {
        return isFinal;
    }
    
    /**
     * 是否可编辑
     * 
     * @return 如果可编辑返回true
     */
    public boolean canEdit() {
        return canEdit;
    }
    
    /**
     * 获取字符串表示
     * 
     * @return 显示名称
     */
    @Override
    public String toString() {
        return displayName;
    }
}