package com.wiseconsult.domain.consultant;

/**
 * 技能类别枚举
 * 
 * 【业务背景】：
 * 数字化转型咨询需要多种技能类别的咨询师
 * 不同类别的技能在项目中承担不同的角色
 * 
 * TODO 1: 完成技能类别枚举设计
 * 
 * 建议的技能类别：
 * - TECHNICAL: 技术技能（编程、架构、系统设计等）
 * - BUSINESS: 业务技能（业务分析、流程设计、需求分析等）
 * - MANAGEMENT: 管理技能（项目管理、团队管理、变革管理等）
 * - COMMUNICATION: 沟通技能（演讲、培训、客户沟通等）
 * - ANALYTICAL: 分析技能（数据分析、业务建模、风险评估等）
 * - CREATIVE: 创新技能（设计思维、创新方法、用户体验等）
 * - DOMAIN_SPECIFIC: 特定领域技能（行业知识、特定工具等）
 */
public enum SkillCategory {
    
    // TODO: 定义枚举值
    // 格式：ENUM_VALUE(displayName, description, priority, marketDemand)
    
    ;
    
    // TODO 2: 定义私有属性
    // - displayName: String (显示名称)
    // - description: String (类别描述)
    // - priority: int (优先级，用于排序)
    // - marketDemand: MarketDemand (市场需求程度)
    
    /**
     * TODO 3: 实现构造函数
     */
    SkillCategory(String displayName, String description, int priority, MarketDemand marketDemand) {
        // TODO: 实现构造函数
    }
    
    // TODO 4: 实现getter方法
    // - getDisplayName()
    // - getDescription()
    // - getPriority()
    // - getMarketDemand()
    
    /**
     * TODO 5: 实现业务行为 - isHighDemand()
     * 
     * 判断是否为高需求技能类别
     * 
     * @return 如果是高需求类别返回true
     */
    public boolean isHighDemand() {
        // TODO: 实现高需求判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 6: 实现业务行为 - getRelatedCategories()
     * 
     * 获取相关的技能类别
     * 
     * @return 相关技能类别集合
     */
    public SkillCategory[] getRelatedCategories() {
        // TODO: 实现相关类别获取逻辑
        return new SkillCategory[0]; // 替换为实际实现
    }
    
    /**
     * TODO 7: 实现业务行为 - getRequiredExperienceLevel()
     * 
     * 获取该类别技能通常需要的经验水平
     * 
     * @return 推荐的最低经验水平
     */
    public ExperienceLevel getRequiredExperienceLevel() {
        // TODO: 实现经验水平要求逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 8: 实现静态工厂方法 - fromDisplayName()
     * 
     * @param displayName 显示名称
     * @return 对应的技能类别
     * @throws IllegalArgumentException 如果显示名称无效
     */
    public static SkillCategory fromDisplayName(String displayName) {
        // TODO: 实现从显示名称获取类别逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 9: 实现静态方法 - getHighDemandCategories()
     * 
     * 获取所有高需求的技能类别
     * 
     * @return 高需求技能类别数组
     */
    public static SkillCategory[] getHighDemandCategories() {
        // TODO: 实现高需求类别筛选逻辑
        return new SkillCategory[0]; // 替换为实际实现
    }
    
    /**
     * TODO 10: 重写toString方法
     */
    @Override
    public String toString() {
        // TODO: 实现toString方法
        return displayName; // 替换为实际实现
    }
}

/**
 * TODO 11: 定义市场需求程度枚举
 * 
 * 用于描述技能类别在市场上的需求程度
 */
enum MarketDemand {
    // TODO: 定义需求程度级别
    // LOW, MEDIUM, HIGH, CRITICAL
}