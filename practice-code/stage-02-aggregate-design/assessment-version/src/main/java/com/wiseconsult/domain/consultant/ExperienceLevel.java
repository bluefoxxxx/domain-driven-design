package com.wiseconsult.domain.consultant;

/**
 * 经验水平枚举
 * 
 * 【业务背景】：
 * 数字化转型项目对咨询师经验要求不同
 * 经验水平影响项目分配、薪资定价、能力评估等
 * 
 * TODO 1: 完成经验水平枚举设计
 * 
 * 建议的经验级别：
 * - JUNIOR: 初级（0-2年经验）
 * - INTERMEDIATE: 中级（3-5年经验）  
 * - SENIOR: 高级（6-10年经验）
 * - EXPERT: 专家级（10+年经验）
 * - MASTER: 大师级（15+年经验，行业权威）
 */
public enum ExperienceLevel {
    
    // TODO: 定义枚举值
    // 格式：ENUM_VALUE(displayName, minYears, maxYears, description, hourlyRateBase)
    
    ;
    
    // TODO 2: 定义私有属性
    // - displayName: String (显示名称)
    // - minYears: int (最低经验年限)
    // - maxYears: int (最高经验年限，可以为Integer.MAX_VALUE)
    // - description: String (级别描述)
    // - hourlyRateBase: double (基础时薪，用于定价参考)
    
    /**
     * TODO 3: 实现构造函数
     */
    ExperienceLevel(String displayName, int minYears, int maxYears, String description, double hourlyRateBase) {
        // TODO: 实现构造函数
    }
    
    // TODO 4: 实现getter方法
    // - getDisplayName()
    // - getMinYears()  
    // - getMaxYears()
    // - getDescription()
    // - getHourlyRateBase()
    
    /**
     * TODO 5: 实现业务行为 - canHandleComplexity()
     * 
     * 判断该经验级别是否能处理指定复杂度的项目
     * 
     * @param complexity 项目复杂度(1-10)
     * @return 如果能处理返回true
     */
    public boolean canHandleComplexity(int complexity) {
        // TODO: 实现复杂度处理能力判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 6: 实现业务行为 - getNextLevel()
     * 
     * 获取下一个经验级别
     * 
     * @return 下一级别，如果已是最高级别返回null
     */
    public ExperienceLevel getNextLevel() {
        // TODO: 实现获取下一级别逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 7: 实现业务行为 - isEligibleForPromotion()
     * 
     * 根据工作年限判断是否符合晋升条件
     * 
     * @param yearsOfExperience 实际工作年限
     * @return 如果符合晋升条件返回true
     */
    public boolean isEligibleForPromotion(int yearsOfExperience) {
        // TODO: 实现晋升条件判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 8: 实现静态工厂方法 - fromYears()
     * 
     * 根据经验年限获取对应的经验级别
     * 
     * @param years 经验年限
     * @return 对应的经验级别
     */
    public static ExperienceLevel fromYears(int years) {
        // TODO: 实现从年限获取级别逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 9: 实现静态方法 - getAllLevels()
     * 
     * 获取所有经验级别，按等级排序
     * 
     * @return 经验级别数组
     */
    public static ExperienceLevel[] getAllLevels() {
        // TODO: 实现获取所有级别逻辑
        return new ExperienceLevel[0]; // 替换为实际实现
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