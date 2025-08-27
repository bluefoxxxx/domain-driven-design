package com.wiseconsult.domain.consultant;

/**
 * 咨询师状态枚举
 * 
 * 【业务背景】：
 * 咨询师在平台上有不同的状态，影响其是否可以接受项目分配
 * 状态转换需要遵循特定的业务规则和生命周期管理
 * 
 * TODO 1: 完成咨询师状态枚举设计
 * 
 * 状态定义：
 * - PENDING: 待激活（新注册，等待管理员审核）
 * - ACTIVE: 活跃（可接受新项目）
 * - INACTIVE: 非活跃（暂不接受新项目，但可完成现有项目）
 * - SUSPENDED: 暂停（违规处理，不能进行任何业务活动）
 * - TERMINATED: 终止（离职，账户关闭）
 */
public enum ConsultantStatus {
    
    // TODO: 定义枚举值
    // 格式：ENUM_VALUE(displayName, description, canAcceptProjects, canWorkOnProjects, isTerminal)
    
    ;
    
    // TODO 2: 定义私有属性
    // - displayName: String (显示名称)
    // - description: String (状态描述)
    // - canAcceptProjects: boolean (是否可接受新项目)
    // - canWorkOnProjects: boolean (是否可继续现有项目)
    // - isTerminal: boolean (是否为终态，终态不可转换)
    
    /**
     * TODO 3: 实现构造函数
     */
    ConsultantStatus(String displayName, String description, boolean canAcceptProjects, 
                    boolean canWorkOnProjects, boolean isTerminal) {
        // TODO: 实现构造函数
    }
    
    // TODO 4: 实现getter方法
    // - getDisplayName()
    // - getDescription()
    // - canAcceptProjects()
    // - canWorkOnProjects()
    // - isTerminal()
    
    /**
     * TODO 5: 实现业务行为 - canTransitionTo()
     * 
     * 检查是否可以转换到目标状态
     * 
     * @param targetStatus 目标状态
     * @return 如果可以转换返回true
     */
    public boolean canTransitionTo(ConsultantStatus targetStatus) {
        // TODO: 实现状态转换规则
        // 提示：定义状态转换矩阵，例如：
        // - PENDING -> ACTIVE, TERMINATED
        // - ACTIVE -> INACTIVE, SUSPENDED, TERMINATED
        // - INACTIVE -> ACTIVE, SUSPENDED, TERMINATED  
        // - SUSPENDED -> ACTIVE, TERMINATED
        // - TERMINATED -> 无（终态）
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 6: 实现业务行为 - getValidTransitions()
     * 
     * 获取当前状态可以转换到的所有有效状态
     * 
     * @return 有效目标状态数组
     */
    public ConsultantStatus[] getValidTransitions() {
        // TODO: 实现获取有效转换状态逻辑
        return new ConsultantStatus[0]; // 替换为实际实现
    }
    
    /**
     * TODO 7: 实现业务行为 - requiresApproval()
     * 
     * 检查转换到此状态是否需要管理员审批
     * 
     * @return 如果需要审批返回true
     */
    public boolean requiresApproval() {
        // TODO: 实现审批需求判断逻辑
        // 提示：SUSPENDED和TERMINATED状态通常需要审批
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 8: 实现业务行为 - isOperational()
     * 
     * 检查是否为可操作状态（可以进行业务活动）
     * 
     * @return 如果是可操作状态返回true
     */
    public boolean isOperational() {
        // TODO: 实现可操作状态判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 9: 实现静态方法 - getActiveStatuses()
     * 
     * 获取所有活跃状态（可以工作的状态）
     * 
     * @return 活跃状态数组
     */
    public static ConsultantStatus[] getActiveStatuses() {
        // TODO: 实现获取活跃状态逻辑
        return new ConsultantStatus[0]; // 替换为实际实现
    }
    
    /**
     * TODO 10: 实现静态方法 - getInitialStatus()
     * 
     * 获取新注册咨询师的初始状态
     * 
     * @return 初始状态
     */
    public static ConsultantStatus getInitialStatus() {
        // TODO: 实现获取初始状态逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 11: 重写toString方法
     */
    @Override
    public String toString() {
        // TODO: 实现toString方法
        return displayName; // 替换为实际实现
    }
}