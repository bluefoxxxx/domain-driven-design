package com.wiseconsult.domain.customer;

/**
 * 客户优先级枚举 - 已完成的参考实现
 * 
 * 业务背景：
 * WiseConsult作为咨询平台需要对不同价值的客户提供差异化服务，
 * 优先级高的客户享受更快的响应时间和更优质的咨询师资源。
 * 
 * 优先级规则：
 * - NORMAL: 标准客户，基础服务保障
 * - HIGH: 高价值客户，优先资源分配
 * - VIP: 顶级客户，专属服务和定制化支持
 * 
 * 优先级评定标准：
 * 1. 企业规模（员工数量）
 * 2. 数字化成熟度等级
 * 3. 历史项目数量和满意度
 * 4. 续费金额和合作时长
 */
public enum CustomerPriority {
    
    /**
     * 普通优先级
     * - 标准响应时间：24-48小时
     * - 基础咨询师匹配
     * - 标准服务支持
     */
    NORMAL(1, "普通", "标准客户，享受基础服务保障"),
    
    /**
     * 高优先级  
     * - 优先响应时间：4-12小时
     * - 高级咨询师优先匹配
     * - 优先技术支持
     */
    HIGH(2, "高级", "高价值客户，享受优先服务和资源配置"),
    
    /**
     * VIP优先级
     * - 极速响应时间：1-4小时
     * - 专家级咨询师专属服务
     * - 7x24专属客服支持
     * - 定制化解决方案
     */
    VIP(3, "VIP", "顶级客户，享受专属服务和定制化支持");
    
    private final int level;
    private final String displayName;
    private final String description;
    
    /**
     * 构造函数
     * 
     * @param level 优先级数值（数字越大优先级越高）
     * @param displayName 显示名称
     * @param description 优先级描述
     */
    CustomerPriority(int level, String displayName, String description) {
        this.level = level;
        this.displayName = displayName;
        this.description = description;
    }
    
    /**
     * 获取优先级数值
     * 
     * @return 优先级数值
     */
    public int getLevel() {
        return level;
    }
    
    /**
     * 获取显示名称
     * 
     * @return 优先级显示名称
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * 获取优先级描述
     * 
     * @return 优先级详细描述
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * 业务行为：检查是否比另一个优先级更高
     * 
     * @param other 另一个客户优先级
     * @return 如果当前优先级更高返回true
     */
    public boolean isHigherThan(CustomerPriority other) {
        return this.level > other.level;
    }
    
    /**
     * 业务行为：检查是否比另一个优先级更低
     * 
     * @param other 另一个客户优先级
     * @return 如果当前优先级更低返回true
     */
    public boolean isLowerThan(CustomerPriority other) {
        return this.level < other.level;
    }
    
    /**
     * 业务行为：获取响应时间承诺
     * 
     * @return 响应时间承诺描述
     */
    public String getResponseTimeCommitment() {
        return switch (this) {
            case NORMAL -> "24-48小时内响应";
            case HIGH -> "4-12小时内响应";
            case VIP -> "1-4小时内响应";
        };
    }
    
    /**
     * 业务行为：获取服务级别描述
     * 
     * @return 服务级别详细描述
     */
    public String getServiceLevel() {
        return switch (this) {
            case NORMAL -> "基础服务：标准咨询师匹配，工作时间支持";
            case HIGH -> "高级服务：高级咨询师优先，优先技术支持，业务时间快速响应";
            case VIP -> "专属服务：专家咨询师专属，7x24客服，定制化解决方案，专属客户经理";
        };
    }
    
    /**
     * 业务行为：计算服务权重
     * 
     * 用于资源分配算法中的权重计算
     * 
     * @return 服务权重值
     */
    public double getServiceWeight() {
        return switch (this) {
            case NORMAL -> 1.0;
            case HIGH -> 2.0;
            case VIP -> 3.5;
        };
    }
    
    /**
     * 业务行为：检查是否享有专属服务
     * 
     * @return 如果享有专属服务返回true
     */
    public boolean hasExclusiveService() {
        return this == VIP;
    }
    
    /**
     * 业务行为：检查是否有优先资源分配权
     * 
     * @return 如果有优先分配权返回true
     */
    public boolean hasPriorityResourceAllocation() {
        return this == HIGH || this == VIP;
    }
    
    /**
     * 业务行为：获取最大并发咨询项目数量
     * 
     * 不同优先级客户可以同时进行的咨询项目数量限制
     * 
     * @return 最大并发项目数量
     */
    public int getMaxConcurrentProjects() {
        return switch (this) {
            case NORMAL -> 2;
            case HIGH -> 5;
            case VIP -> 10;
        };
    }
    
    /**
     * 业务行为：计算优先级升级所需条件
     * 
     * @param targetPriority 目标优先级
     * @return 升级条件描述
     */
    public String getUpgradeRequirements(CustomerPriority targetPriority) {
        if (!targetPriority.isHigherThan(this)) {
            return "目标优先级不高于当前优先级，无需升级";
        }
        
        return switch (targetPriority) {
            case HIGH -> switch (this) {
                case NORMAL -> "需要满足以下条件之一：员工数量≥500，完成项目≥3个，数字化成熟度≥中级";
                default -> "已满足升级条件";
            };
            case VIP -> switch (this) {
                case NORMAL, HIGH -> "需要满足：员工数量≥5000，完成项目≥5个，平均满意度≥4.5，合作时长≥1年";
                default -> "已满足升级条件";
            };
            default -> "无效的目标优先级";
        };
    }
    
    /**
     * 静态工厂方法：根据数值获取优先级
     * 
     * @param level 优先级数值
     * @return 对应的客户优先级
     * @throws IllegalArgumentException 如果数值无效
     */
    public static CustomerPriority fromLevel(int level) {
        for (CustomerPriority priority : values()) {
            if (priority.level == level) {
                return priority;
            }
        }
        throw new IllegalArgumentException("无效的客户优先级数值：" + level);
    }
    
    /**
     * 静态工厂方法：根据显示名称获取优先级
     * 
     * @param displayName 显示名称
     * @return 对应的客户优先级
     * @throws IllegalArgumentException 如果显示名称无效
     */
    public static CustomerPriority fromDisplayName(String displayName) {
        for (CustomerPriority priority : values()) {
            if (priority.displayName.equals(displayName)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("无效的客户优先级显示名称：" + displayName);
    }
    
    /**
     * 静态业务方法：根据客户特征评估优先级
     * 
     * 这是一个业务规则的实现，体现了DDD中的领域服务概念
     * 
     * @param employeeCount 员工数量
     * @param completedProjects 完成项目数
     * @param averageSatisfaction 平均满意度
     * @param maturityLevel 数字化成熟度等级
     * @return 建议的客户优先级
     */
    public static CustomerPriority assessPriority(int employeeCount, int completedProjects, 
                                                 double averageSatisfaction, int maturityLevel) {
        // VIP客户条件：大企业+多项目+高满意度+高成熟度
        if (employeeCount >= 5000 && completedProjects >= 5 && 
            averageSatisfaction >= 4.5 && maturityLevel >= 4) {
            return VIP;
        }
        
        // HIGH客户条件：中大企业或多项目或高成熟度
        if (employeeCount >= 500 || completedProjects >= 3 || maturityLevel >= 3) {
            return HIGH;
        }
        
        // 默认普通优先级
        return NORMAL;
    }
    
    /**
     * 获取格式化的优先级信息
     * 
     * @return 格式化的优先级信息字符串
     */
    @Override
    public String toString() {
        return String.format("%s(L%d) - %s", displayName, level, description);
    }
}