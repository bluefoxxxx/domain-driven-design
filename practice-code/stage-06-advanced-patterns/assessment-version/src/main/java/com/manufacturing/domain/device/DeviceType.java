package com.manufacturing.domain.device;

/**
 * 设备类型枚举
 * 
 * 定义制造工厂中的各种设备类型，每种类型具有不同的特性和维护需求。
 */
public enum DeviceType {
    
    /**
     * 生产线 - 完整的生产流水线
     */
    PRODUCTION_LINE("生产线", "PROD_LINE", 24, true, 720),
    
    /**
     * 机械臂 - 自动化操作设备
     */
    ROBOT_ARM("机械臂", "ROBOT", 16, true, 168),
    
    /**
     * 传送带 - 物料传输设备
     */
    CONVEYOR("传送带", "CONVEYOR", 24, false, 168),
    
    /**
     * 质检设备 - 产品质量检测设备
     */
    QUALITY_CHECKER("质检设备", "QC", 8, true, 72),
    
    /**
     * 包装机 - 产品包装设备
     */
    PACKAGING_MACHINE("包装机", "PKG", 12, false, 168),
    
    /**
     * 传感器 - 数据采集设备
     */
    SENSOR("传感器", "SENSOR", 24, false, 2160),
    
    /**
     * 控制面板 - 设备控制系统
     */
    CONTROL_PANEL("控制面板", "CTRL", 24, true, 2160),
    
    /**
     * 加工中心 - 数控加工设备
     */
    MACHINING_CENTER("加工中心", "CNC", 16, true, 168),
    
    /**
     * 热处理炉 - 材料热处理设备
     */
    HEAT_TREATMENT("热处理炉", "HEAT", 24, true, 720),
    
    /**
     * 测量仪器 - 精密测量设备
     */
    MEASURING_INSTRUMENT("测量仪器", "MEASURE", 8, true, 72);
    
    private final String displayName;
    private final String code;
    private final int maxDailyWorkHours; // 最大日工作时长
    private final boolean requiresOperator; // 是否需要操作员
    private final int maintenanceIntervalHours; // 维护间隔（小时）
    
    DeviceType(String displayName, String code, int maxDailyWorkHours, 
               boolean requiresOperator, int maintenanceIntervalHours) {
        this.displayName = displayName;
        this.code = code;
        this.maxDailyWorkHours = maxDailyWorkHours;
        this.requiresOperator = requiresOperator;
        this.maintenanceIntervalHours = maintenanceIntervalHours;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getCode() {
        return code;
    }
    
    public int getMaxDailyWorkHours() {
        return maxDailyWorkHours;
    }
    
    public boolean requiresOperator() {
        return requiresOperator;
    }
    
    public int getMaintenanceIntervalHours() {
        return maintenanceIntervalHours;
    }
    
    /**
     * 检查设备类型是否为关键设备
     * 关键设备故障会影响整个生产流程
     */
    public boolean isCritical() {
        return switch (this) {
            case PRODUCTION_LINE, MACHINING_CENTER, HEAT_TREATMENT -> true;
            default -> false;
        };
    }
    
    /**
     * 获取设备类型的复杂程度
     */
    public ComplexityLevel getComplexityLevel() {
        return switch (this) {
            case PRODUCTION_LINE, MACHINING_CENTER, HEAT_TREATMENT -> ComplexityLevel.HIGH;
            case ROBOT_ARM, QUALITY_CHECKER, PACKAGING_MACHINE -> ComplexityLevel.MEDIUM;
            case CONVEYOR, SENSOR, CONTROL_PANEL, MEASURING_INSTRUMENT -> ComplexityLevel.LOW;
        };
    }
    
    /**
     * 获取默认的维护团队规模
     */
    public int getRequiredMaintenanceTeamSize() {
        return switch (getComplexityLevel()) {
            case HIGH -> 3;
            case MEDIUM -> 2;
            case LOW -> 1;
        };
    }
    
    /**
     * 检查是否支持远程监控
     */
    public boolean supportsRemoteMonitoring() {
        return switch (this) {
            case SENSOR, CONTROL_PANEL, PRODUCTION_LINE, MACHINING_CENTER -> true;
            default -> false;
        };
    }
    
    /**
     * 获取设备类型的能耗等级
     */
    public EnergyLevel getEnergyLevel() {
        return switch (this) {
            case PRODUCTION_LINE, MACHINING_CENTER, HEAT_TREATMENT -> EnergyLevel.HIGH;
            case ROBOT_ARM, PACKAGING_MACHINE -> EnergyLevel.MEDIUM;
            case CONVEYOR, QUALITY_CHECKER, MEASURING_INSTRUMENT -> EnergyLevel.LOW;
            case SENSOR, CONTROL_PANEL -> EnergyLevel.VERY_LOW;
        };
    }
    
    /**
     * 复杂程度枚举
     */
    public enum ComplexityLevel {
        LOW,    // 简单设备
        MEDIUM, // 中等复杂设备
        HIGH    // 高复杂度设备
    }
    
    /**
     * 能耗等级枚举
     */
    public enum EnergyLevel {
        VERY_LOW, // 极低能耗
        LOW,      // 低能耗
        MEDIUM,   // 中等能耗
        HIGH      // 高能耗
    }
}