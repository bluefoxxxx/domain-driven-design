package com.wiseconsult.domain.project;

/**
 * 项目状态枚举
 * 
 * 【业务背景】：
 * 项目在生命周期中有不同状态，影响资源分配、进度跟踪、结算等业务流程
 * 状态转换遵循特定的业务规则和工作流程
 * 
 * TODO 1: 完成项目状态枚举设计
 * 
 * 状态定义：
 * - DRAFT: 草稿（项目创建，待完善需求）
 * - PROPOSAL_SUBMITTED: 方案已提交（待客户确认）
 * - APPROVED: 已批准（客户确认，待分配资源）
 * - IN_PROGRESS: 进行中（已分配咨询师，正在执行）
 * - ON_HOLD: 暂停（客户要求或其他原因暂停）
 * - COMPLETED: 已完成（项目交付完成）
 * - CANCELLED: 已取消（项目取消）
 * - CLOSED: 已关闭（完成后续工作，项目归档）
 */
public enum ProjectStatus {
    
    // TODO: 定义枚举值
    // 格式：ENUM_VALUE(displayName, description, canAssignConsultants, canModifyRequirements, 
    //                 allowsProgressUpdate, isTerminal, requiresApproval)
    
    ;
    
    // TODO 2: 定义私有属性
    // - displayName: String (显示名称)
    // - description: String (状态描述)
    // - canAssignConsultants: boolean (是否可分配咨询师)
    // - canModifyRequirements: boolean (是否可修改需求)
    // - allowsProgressUpdate: boolean (是否允许进度更新)
    // - isTerminal: boolean (是否为终态)
    // - requiresApproval: boolean (转换到此状态是否需要审批)
    
    /**
     * TODO 3: 实现构造函数
     */
    ProjectStatus(String displayName, String description, boolean canAssignConsultants, 
                 boolean canModifyRequirements, boolean allowsProgressUpdate, 
                 boolean isTerminal, boolean requiresApproval) {
        // TODO: 实现构造函数
    }
    
    // TODO 4: 实现getter方法
    // - getDisplayName()
    // - getDescription()
    // - canAssignConsultants()
    // - canModifyRequirements()
    // - allowsProgressUpdate()
    // - isTerminal()
    // - requiresApproval()
    
    /**
     * TODO 5: 实现业务行为 - canTransitionTo()
     * 
     * 检查是否可以转换到目标状态
     * 
     * @param targetStatus 目标状态
     * @return 如果可以转换返回true
     */
    public boolean canTransitionTo(ProjectStatus targetStatus) {
        // TODO: 实现状态转换规则
        // 提示：定义状态转换矩阵，例如：
        // - DRAFT -> PROPOSAL_SUBMITTED, CANCELLED
        // - PROPOSAL_SUBMITTED -> APPROVED, DRAFT, CANCELLED
        // - APPROVED -> IN_PROGRESS, ON_HOLD, CANCELLED
        // - IN_PROGRESS -> COMPLETED, ON_HOLD, CANCELLED
        // - ON_HOLD -> IN_PROGRESS, CANCELLED
        // - COMPLETED -> CLOSED
        // - CANCELLED -> 无（终态）
        // - CLOSED -> 无（终态）
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 6: 实现业务行为 - getValidTransitions()
     * 
     * 获取当前状态可以转换到的所有有效状态
     * 
     * @return 有效目标状态数组
     */
    public ProjectStatus[] getValidTransitions() {
        // TODO: 实现获取有效转换状态逻辑
        return new ProjectStatus[0]; // 替换为实际实现
    }
    
    /**
     * TODO 7: 实现业务行为 - isActive()
     * 
     * 检查是否为活跃状态（正在进行的项目）
     * 
     * @return 如果是活跃状态返回true
     */
    public boolean isActive() {
        // TODO: 实现活跃状态判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 8: 实现业务行为 - isPreExecution()
     * 
     * 检查是否为执行前状态（还未开始实施）
     * 
     * @return 如果是执行前状态返回true
     */
    public boolean isPreExecution() {
        // TODO: 实现执行前状态判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 9: 实现业务行为 - isPostExecution()
     * 
     * 检查是否为执行后状态（已完成或终止）
     * 
     * @return 如果是执行后状态返回true
     */
    public boolean isPostExecution() {
        // TODO: 实现执行后状态判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 10: 实现业务行为 - canGenerateInvoice()
     * 
     * 检查是否可以生成账单
     * 
     * @return 如果可以生成账单返回true
     */
    public boolean canGenerateInvoice() {
        // TODO: 实现账单生成权限判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 11: 实现静态方法 - getInitialStatus()
     * 
     * 获取项目的初始状态
     * 
     * @return 初始状态
     */
    public static ProjectStatus getInitialStatus() {
        // TODO: 实现获取初始状态逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 12: 实现静态方法 - getActiveStatuses()
     * 
     * 获取所有活跃状态
     * 
     * @return 活跃状态数组
     */
    public static ProjectStatus[] getActiveStatuses() {
        // TODO: 实现获取活跃状态逻辑
        return new ProjectStatus[0]; // 替换为实际实现
    }
    
    /**
     * TODO 13: 重写toString方法
     */
    @Override
    public String toString() {
        // TODO: 实现toString方法
        return displayName; // 替换为实际实现
    }
}