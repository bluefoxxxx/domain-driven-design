package com.wiseconsult.domain.customer;

/**
 * 客户状态枚举 - 已完成的参考实现
 * 
 * 【DDD设计理念】：
 * 枚举是表示有限业务状态的理想选择，类型安全且表达清晰
 * 
 * 业务背景：
 * 客户在WiseConsult平台上有明确的生命周期状态，
 * 不同状态的客户享有不同的服务权限和业务规则。
 * 
 * 状态转换规则：
 * PROSPECTIVE -> ACTIVE: 通过激活流程
 * ACTIVE -> SUSPENDED: 暂停服务
 * SUSPENDED -> ACTIVE: 恢复服务
 * ACTIVE -> INACTIVE: 长期未活跃自动转换
 * ANY -> ARCHIVED: 客户要求注销或合规要求
 */
public enum CustomerStatus {
    
    /**
     * 潜在客户：已注册但未激活服务
     * - 可以浏览平台信息
     * - 不能创建咨询项目
     * - 需要完成激活流程
     */
    PROSPECTIVE("潜在客户", "已注册但未激活服务的客户"),
    
    /**
     * 激活客户：正常使用平台服务
     * - 可以创建咨询项目
     * - 享受完整平台服务
     * - 可以评估数字化成熟度
     */
    ACTIVE("激活客户", "正常使用平台服务的客户"),
    
    /**
     * 暂停客户：暂时停止服务
     * - 不能创建新的咨询项目
     * - 现有项目可以继续完成
     * - 保留历史数据和偏好设置
     */
    SUSPENDED("暂停客户", "暂时停止服务的客户"),
    
    /**
     * 非活跃客户：长期未使用服务
     * - 系统自动标记
     * - 限制部分功能访问
     * - 需要重新激活才能正常使用
     */
    INACTIVE("非活跃客户", "长期未使用服务的客户"),
    
    /**
     * 存档客户：已注销或合规存档
     * - 不能登录系统
     * - 数据按法规要求保留
     * - 不能恢复为其他状态
     */
    ARCHIVED("存档客户", "已注销或按合规要求存档的客户");
    
    private final String displayName;
    private final String description;
    
    /**
     * 构造函数
     * 
     * @param displayName 显示名称
     * @param description 状态描述
     */
    CustomerStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    /**
     * 获取显示名称
     * 
     * @return 状态的显示名称
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * 获取状态描述
     * 
     * @return 状态的详细描述
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * 业务行为：检查是否可以创建咨询项目
     * 
     * @return 如果可以创建咨询项目返回true
     */
    public boolean canCreateConsultingProject() {
        return this == ACTIVE;
    }
    
    /**
     * 业务行为：检查是否可以更新个人信息
     * 
     * @return 如果可以更新个人信息返回true
     */
    public boolean canUpdateProfile() {
        return this == PROSPECTIVE || this == ACTIVE || this == SUSPENDED;
    }
    
    /**
     * 业务行为：检查是否可以访问平台服务
     * 
     * @return 如果可以访问平台服务返回true
     */
    public boolean canAccessPlatform() {
        return this != ARCHIVED;
    }
    
    /**
     * 业务行为：检查状态转换是否有效
     * 
     * @param targetStatus 目标状态
     * @return 如果状态转换有效返回true
     */
    public boolean canTransitionTo(CustomerStatus targetStatus) {
        return switch (this) {
            case PROSPECTIVE -> targetStatus == ACTIVE || targetStatus == ARCHIVED;
            case ACTIVE -> targetStatus == SUSPENDED || targetStatus == INACTIVE || targetStatus == ARCHIVED;
            case SUSPENDED -> targetStatus == ACTIVE || targetStatus == INACTIVE || targetStatus == ARCHIVED;
            case INACTIVE -> targetStatus == ACTIVE || targetStatus == ARCHIVED;
            case ARCHIVED -> false; // 存档状态不能转换到其他状态
        };
    }
    
    /**
     * 业务行为：获取允许的下一状态列表
     * 
     * @return 允许转换的状态数组
     */
    public CustomerStatus[] getValidTransitions() {
        return switch (this) {
            case PROSPECTIVE -> new CustomerStatus[]{ACTIVE, ARCHIVED};
            case ACTIVE -> new CustomerStatus[]{SUSPENDED, INACTIVE, ARCHIVED};
            case SUSPENDED -> new CustomerStatus[]{ACTIVE, INACTIVE, ARCHIVED};
            case INACTIVE -> new CustomerStatus[]{ACTIVE, ARCHIVED};
            case ARCHIVED -> new CustomerStatus[]{}; // 不能转换到任何状态
        };
    }
    
    /**
     * 业务行为：获取状态优先级
     * 
     * 用于排序和显示顺序控制
     * 
     * @return 状态优先级（数字越小优先级越高）
     */
    public int getPriority() {
        return switch (this) {
            case ACTIVE -> 1;
            case PROSPECTIVE -> 2;
            case SUSPENDED -> 3;
            case INACTIVE -> 4;
            case ARCHIVED -> 5;
        };
    }
    
    /**
     * 静态工厂方法：根据显示名称获取状态
     * 
     * @param displayName 显示名称
     * @return 对应的客户状态
     * @throws IllegalArgumentException 如果显示名称无效
     */
    public static CustomerStatus fromDisplayName(String displayName) {
        for (CustomerStatus status : values()) {
            if (status.displayName.equals(displayName)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的客户状态显示名称：" + displayName);
    }
    
    /**
     * 获取格式化的状态信息
     * 
     * @return 格式化的状态信息字符串
     */
    @Override
    public String toString() {
        return String.format("%s - %s", displayName, description);
    }
}