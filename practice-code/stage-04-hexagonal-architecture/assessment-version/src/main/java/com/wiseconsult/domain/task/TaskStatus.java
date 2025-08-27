package com.wiseconsult.domain.task;

import lombok.Getter;

import java.util.Arrays;

/**
 * 任务状态枚举
 * 
 * 定义任务的生命周期状态，包含状态转换规则和业务逻辑。
 * 采用有限状态机的设计思想，确保状态转换的正确性。
 */
@Getter
public enum TaskStatus {
    
    /**
     * 待处理 - 任务刚创建，等待开始处理
     */
    TODO("todo", "待处理", "任务已创建，等待开始处理", 0),
    
    /**
     * 进行中 - 任务正在执行中
     */
    IN_PROGRESS("in_progress", "进行中", "任务正在积极执行中", 1),
    
    /**
     * 已暂停 - 任务暂时停止执行
     */
    PAUSED("paused", "已暂停", "任务暂时停止，等待恢复", 2),
    
    /**
     * 待审核 - 任务执行完成，等待审核确认
     */
    PENDING_REVIEW("pending_review", "待审核", "任务执行完成，等待审核确认", 3),
    
    /**
     * 审核未通过 - 任务审核不通过，需要返工
     */
    REVIEW_REJECTED("review_rejected", "审核未通过", "任务审核不通过，需要重新处理", 4),
    
    /**
     * 已完成 - 任务成功完成
     */
    COMPLETED("completed", "已完成", "任务已成功完成并通过审核", 5),
    
    /**
     * 已取消 - 任务被取消，不再执行
     */
    CANCELLED("cancelled", "已取消", "任务已取消，不再执行", -1);
    
    /**
     * 状态代码
     */
    private final String code;
    
    /**
     * 状态显示名称
     */
    private final String displayName;
    
    /**
     * 状态描述
     */
    private final String description;
    
    /**
     * 状态顺序（用于排序和进度计算）
     */
    private final int order;
    
    /**
     * 构造函数
     * 
     * @param code 状态代码
     * @param displayName 显示名称
     * @param description 状态描述
     * @param order 状态顺序
     */
    TaskStatus(String code, String displayName, String description, int order) {
        this.code = code;
        this.displayName = displayName;
        this.description = description;
        this.order = order;
    }
    
    /**
     * 根据代码查找状态
     * 
     * @param code 状态代码
     * @return 对应的任务状态，如果未找到返回null
     */
    public static TaskStatus fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        
        return Arrays.stream(values())
            .filter(status -> status.code.equalsIgnoreCase(code.trim()))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * 根据显示名称查找状态
     * 
     * @param displayName 显示名称
     * @return 对应的任务状态，如果未找到返回null
     */
    public static TaskStatus fromDisplayName(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) {
            return null;
        }
        
        return Arrays.stream(values())
            .filter(status -> status.displayName.equals(displayName.trim()))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * 检查是否为终止状态
     * 终止状态的任务不能再进行状态转换
     * 
     * @return 如果是终止状态返回true
     */
    public boolean isTerminalStatus() {
        return this == COMPLETED || this == CANCELLED;
    }
    
    /**
     * 检查是否为活跃状态
     * 活跃状态的任务正在被处理或等待处理
     * 
     * @return 如果是活跃状态返回true
     */
    public boolean isActiveStatus() {
        return this == TODO || this == IN_PROGRESS || this == PENDING_REVIEW || this == REVIEW_REJECTED;
    }
    
    /**
     * 检查是否为暂停状态
     * 
     * @return 如果是暂停状态返回true
     */
    public boolean isPaused() {
        return this == PAUSED;
    }
    
    /**
     * 检查是否为完成状态
     * 
     * @return 如果是完成状态返回true
     */
    public boolean isCompleted() {
        return this == COMPLETED;
    }
    
    /**
     * 检查是否为取消状态
     * 
     * @return 如果是取消状态返回true
     */
    public boolean isCancelled() {
        return this == CANCELLED;
    }
    
    /**
     * 检查是否可以转换到指定状态
     * 实现状态转换的业务规则
     * 
     * @param targetStatus 目标状态
     * @return 如果可以转换返回true
     */
    public boolean canTransitionTo(TaskStatus targetStatus) {
        if (targetStatus == null) {
            return false;
        }
        
        // 同状态转换无效
        if (this == targetStatus) {
            return false;
        }
        
        // 终止状态不能转换
        if (isTerminalStatus()) {
            return false;
        }
        
        // 定义允许的状态转换规则
        return switch (this) {
            case TODO -> targetStatus == IN_PROGRESS || targetStatus == CANCELLED;
            case IN_PROGRESS -> targetStatus == PAUSED || 
                               targetStatus == PENDING_REVIEW || 
                               targetStatus == CANCELLED || 
                               targetStatus == COMPLETED;
            case PAUSED -> targetStatus == IN_PROGRESS || targetStatus == CANCELLED;
            case PENDING_REVIEW -> targetStatus == COMPLETED || 
                                  targetStatus == REVIEW_REJECTED || 
                                  targetStatus == CANCELLED;
            case REVIEW_REJECTED -> targetStatus == IN_PROGRESS || 
                                   targetStatus == CANCELLED;
            default -> false;
        };
    }
    
    /**
     * 获取下一个可能的状态列表
     * 
     * @return 可转换的状态数组
     */
    public TaskStatus[] getNextPossibleStatuses() {
        return Arrays.stream(values())
            .filter(this::canTransitionTo)
            .toArray(TaskStatus[]::new);
    }
    
    /**
     * 计算任务进度百分比
     * 基于状态顺序计算完成度
     * 
     * @return 进度百分比（0-100）
     */
    public int getProgressPercentage() {
        return switch (this) {
            case TODO -> 0;
            case IN_PROGRESS -> 30;
            case PAUSED -> 30; // 与进行中相同
            case PENDING_REVIEW -> 90;
            case REVIEW_REJECTED -> 30; // 需要返工，回到进行中的程度
            case COMPLETED -> 100;
            case CANCELLED -> 0; // 取消的任务进度为0
        };
    }
    
    /**
     * 获取状态对应的颜色（用于UI显示）
     * 
     * @return CSS颜色类名
     */
    public String getColorClass() {
        return switch (this) {
            case TODO -> "status-todo";
            case IN_PROGRESS -> "status-in-progress";
            case PAUSED -> "status-paused";
            case PENDING_REVIEW -> "status-pending-review";
            case REVIEW_REJECTED -> "status-review-rejected";
            case COMPLETED -> "status-completed";
            case CANCELLED -> "status-cancelled";
        };
    }
    
    /**
     * 获取状态图标
     * 
     * @return 图标名称
     */
    public String getIcon() {
        return switch (this) {
            case TODO -> "circle";
            case IN_PROGRESS -> "play-circle";
            case PAUSED -> "pause-circle";
            case PENDING_REVIEW -> "clock";
            case REVIEW_REJECTED -> "x-circle";
            case COMPLETED -> "check-circle";
            case CANCELLED -> "minus-circle";
        };
    }
}