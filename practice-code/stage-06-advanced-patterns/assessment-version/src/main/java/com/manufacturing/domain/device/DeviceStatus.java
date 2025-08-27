package com.manufacturing.domain.device;

/**
 * 设备状态枚举
 * 
 * 定义设备的各种运行状态，包含状态转换规则。
 * 这是一个重要的业务规则载体，确保设备状态转换的合理性。
 */
public enum DeviceStatus {
    
    /**
     * 已注册 - 设备信息已录入系统，但尚未投入使用
     */
    REGISTERED("已注册", 0),
    
    /**
     * 运行中 - 设备正在执行生产任务
     */
    RUNNING("运行中", 10),
    
    /**
     * 空闲 - 设备可用但未分配任务
     */
    IDLE("空闲", 8),
    
    /**
     * 维护中 - 设备正在进行计划性维护
     */
    MAINTENANCE("维护中", 5),
    
    /**
     * 故障 - 设备发生故障，无法正常工作
     */
    ERROR("故障", 2),
    
    /**
     * 停机 - 设备已停止，不参与生产
     */
    STOPPED("停机", 1),
    
    /**
     * 已报废 - 设备已到使用寿命，不再使用
     */
    SCRAPPED("已报废", 0);
    
    private final String displayName;
    private final int priority; // 优先级，数值越大优先级越高
    
    DeviceStatus(String displayName, int priority) {
        this.displayName = displayName;
        this.priority = priority;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public int getPriority() {
        return priority;
    }
    
    /**
     * 检查是否可以转换到目标状态
     * 
     * TODO：完善状态转换规则
     * 当前简化规则：
     * - 已报废状态不能转换到其他状态
     * - 其他状态转换基本允许（实际业务中会有更复杂的规则）
     * 
     * 业务规则示例：
     * - RUNNING -> IDLE: 允许（任务完成）
     * - RUNNING -> ERROR: 允许（设备故障）
     * - ERROR -> MAINTENANCE: 允许（安排维修）
     * - MAINTENANCE -> IDLE: 允许（维修完成）
     * 
     * @param targetStatus 目标状态
     * @return 是否可以转换
     */
    public boolean canTransitionTo(DeviceStatus targetStatus) {
        // 已报废的设备不能转换到其他状态
        if (this == SCRAPPED) {
            return false;
        }
        
        // 简化的状态转换规则
        // TODO: 根据实际业务需求完善状态转换矩阵
        return switch (this) {
            case REGISTERED -> targetStatus == IDLE || targetStatus == MAINTENANCE;
            case RUNNING -> targetStatus == IDLE || targetStatus == ERROR || targetStatus == MAINTENANCE;
            case IDLE -> targetStatus == RUNNING || targetStatus == MAINTENANCE || targetStatus == STOPPED;
            case MAINTENANCE -> targetStatus == IDLE || targetStatus == RUNNING || targetStatus == ERROR;
            case ERROR -> targetStatus == MAINTENANCE || targetStatus == SCRAPPED;
            case STOPPED -> targetStatus == IDLE || targetStatus == MAINTENANCE || targetStatus == SCRAPPED;
            case SCRAPPED -> false; // 已报废不能转换
        };
    }
    
    /**
     * 检查设备是否可用于生产
     */
    public boolean isAvailableForProduction() {
        return this == RUNNING || this == IDLE;
    }
    
    /**
     * 检查设备是否需要关注
     */
    public boolean requiresAttention() {
        return this == ERROR || this == MAINTENANCE;
    }
    
    /**
     * 获取状态的严重程度
     */
    public StatusSeverity getSeverity() {
        return switch (this) {
            case ERROR -> StatusSeverity.CRITICAL;
            case MAINTENANCE, STOPPED -> StatusSeverity.WARNING;
            case RUNNING, IDLE -> StatusSeverity.NORMAL;
            case REGISTERED, SCRAPPED -> StatusSeverity.INFO;
        };
    }
    
    /**
     * 状态严重程度
     */
    public enum StatusSeverity {
        CRITICAL, // 关键：需要立即处理
        WARNING,  // 警告：需要关注
        NORMAL,   // 正常：正常工作状态
        INFO      // 信息：仅提供信息
    }
}