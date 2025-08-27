package com.wiseconsult.domain.task;

/**
 * 任务优先级枚举
 * 
 * 定义任务的优先级等级，用于任务排序和资源分配。
 * 优先级影响任务的执行顺序和紧急程度。
 * 
 * 学习要点：
 * 1. 枚举作为值对象的最佳实践
 * 2. 富枚举模式（包含行为的枚举）
 * 3. 业务规则在枚举中的体现
 * 4. 枚举的比较和排序
 * 
 * 业务规则：
 * - 低优先级：一般性任务，可以延期处理
 * - 普通优先级：标准任务，按计划处理
 * - 高优先级：重要任务，需要优先处理
 * - 紧急优先级：关键任务，需要立即处理
 * 
 * TODO: 实现优先级的完整业务逻辑
 */
public enum Priority {
    
    /**
     * 低优先级 - 权重值：1
     * 适用于：优化改进、长期规划、非关键功能
     */
    LOW(1, "低优先级", "可以适当延期处理的任务"),
    
    /**
     * 普通优先级 - 权重值：2
     * 适用于：常规开发任务、计划内功能实现
     */
    NORMAL(2, "普通优先级", "按照正常计划处理的任务"),
    
    /**
     * 高优先级 - 权重值：3
     * 适用于：重要功能、客户需求、版本发布
     */
    HIGH(3, "高优先级", "需要优先处理的重要任务"),
    
    /**
     * 紧急优先级 - 权重值：4
     * 适用于：生产问题、严重bug、安全漏洞
     */
    URGENT(4, "紧急优先级", "需要立即处理的关键任务");
    
    /**
     * 优先级权重值（数值越大优先级越高）
     */
    private final int weight;
    
    /**
     * 优先级显示名称
     */
    private final String displayName;
    
    /**
     * 优先级描述
     */
    private final String description;
    
    /**
     * 构造函数
     * 
     * @param weight 权重值
     * @param displayName 显示名称
     * @param description 描述
     */
    Priority(int weight, String displayName, String description) {
        this.weight = weight;
        this.displayName = displayName;
        this.description = description;
    }
    
    /**
     * TODO: 实现静态方法 - 从权重值获取优先级
     * 
     * 提示：
     * 1. 遍历所有优先级枚举值
     * 2. 比较权重值是否匹配
     * 3. 如果找不到匹配的权重值，抛出异常或返回默认值
     * 
     * @param weight 权重值
     * @return 对应的优先级枚举
     * @throws IllegalArgumentException 如果权重值无效
     */
    public static Priority fromWeight(int weight) {
        // TODO: 实现从权重值获取优先级的逻辑
        throw new UnsupportedOperationException("请实现从权重值获取优先级的逻辑");
    }
    
    /**
     * TODO: 实现静态方法 - 从显示名称获取优先级
     * 
     * 提示：
     * 1. 实现不区分大小写的名称匹配
     * 2. 处理空字符串和null值
     * 3. 考虑支持英文名称（如"high", "low"等）
     * 
     * @param displayName 显示名称
     * @return 对应的优先级枚举
     * @throws IllegalArgumentException 如果名称无效
     */
    public static Priority fromDisplayName(String displayName) {
        // TODO: 实现从显示名称获取优先级的逻辑
        throw new UnsupportedOperationException("请实现从显示名称获取优先级的逻辑");
    }
    
    /**
     * TODO: 实现静态方法 - 获取默认优先级
     * 
     * 在创建任务时如果没有指定优先级，使用默认优先级
     * 
     * @return 默认优先级（通常是NORMAL）
     */
    public static Priority getDefault() {
        // TODO: 返回默认优先级
        throw new UnsupportedOperationException("请实现获取默认优先级的逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为高优先级
     * 
     * 高优先级定义：HIGH或URGENT级别
     * 
     * @return 如果是高优先级返回true
     */
    public boolean isHighPriority() {
        // TODO: 实现高优先级检查逻辑
        throw new UnsupportedOperationException("请实现高优先级检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为紧急优先级
     * 
     * @return 如果是紧急优先级返回true
     */
    public boolean isUrgent() {
        // TODO: 实现紧急优先级检查逻辑
        throw new UnsupportedOperationException("请实现紧急优先级检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 比较优先级高低
     * 
     * 提示：
     * 1. 比较权重值大小
     * 2. 权重值越大优先级越高
     * 
     * @param other 要比较的优先级
     * @return 如果当前优先级高于参数优先级返回true
     */
    public boolean isHigherThan(Priority other) {
        // TODO: 实现优先级比较逻辑
        throw new UnsupportedOperationException("请实现优先级比较逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取优先级对应的颜色代码
     * 
     * 用于UI显示时的颜色标识：
     * - LOW: 绿色 (#28a745)
     * - NORMAL: 蓝色 (#007bff)
     * - HIGH: 橙色 (#fd7e14)
     * - URGENT: 红色 (#dc3545)
     * 
     * @return 优先级对应的十六进制颜色代码
     */
    public String getColorCode() {
        // TODO: 实现优先级颜色代码获取逻辑
        throw new UnsupportedOperationException("请实现优先级颜色代码获取逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取下一个更高的优先级
     * 
     * 提示：
     * 1. 如果已经是最高优先级（URGENT），返回null或抛出异常
     * 2. 否则返回权重值更高的下一个优先级
     * 
     * @return 下一个更高的优先级，如果已是最高则返回null
     */
    public Priority getNextHigher() {
        // TODO: 实现获取更高优先级的逻辑
        throw new UnsupportedOperationException("请实现获取更高优先级的逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取下一个更低的优先级
     * 
     * 提示：
     * 1. 如果已经是最低优先级（LOW），返回null或抛出异常
     * 2. 否则返回权重值更低的下一个优先级
     * 
     * @return 下一个更低的优先级，如果已是最低则返回null
     */
    public Priority getNextLower() {
        // TODO: 实现获取更低优先级的逻辑
        throw new UnsupportedOperationException("请实现获取更低优先级的逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 计算优先级升级所需的条件
     * 
     * 业务规则：
     * - 任务逾期超过3天：自动提升一级优先级
     * - 客户投诉：提升到HIGH
     * - 生产环境问题：提升到URGENT
     * 
     * @param daysOverdue 逾期天数
     * @param hasCustomerComplaint 是否有客户投诉
     * @param isProductionIssue 是否为生产环境问题
     * @return 建议的新优先级
     */
    public Priority calculateEscalatedPriority(int daysOverdue, boolean hasCustomerComplaint, boolean isProductionIssue) {
        // TODO: 实现优先级升级计算逻辑
        throw new UnsupportedOperationException("请实现优先级升级计算逻辑");
    }
    
    /**
     * 获取权重值
     * 
     * @return 优先级权重值
     */
    public int getWeight() {
        return weight;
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
     * 获取描述
     * 
     * @return 优先级描述
     */
    public String getDescription() {
        return description;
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