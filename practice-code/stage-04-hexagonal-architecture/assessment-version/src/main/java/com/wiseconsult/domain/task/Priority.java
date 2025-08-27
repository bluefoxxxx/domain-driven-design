package com.wiseconsult.domain.task;

import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;

/**
 * 任务优先级枚举
 * 
 * 定义任务的优先级别，用于任务排序和资源分配决策。
 * 包含优先级的业务逻辑和显示规则。
 */
@Getter
public enum Priority {
    
    /**
     * 低优先级
     */
    LOW("low", "低", "可以延后处理的任务", 1, "#28a745"),
    
    /**
     * 普通优先级
     */
    MEDIUM("medium", "中", "常规优先级任务", 2, "#6c757d"),
    
    /**
     * 高优先级
     */
    HIGH("high", "高", "重要且紧急的任务", 3, "#fd7e14"),
    
    /**
     * 关键优先级
     */
    CRITICAL("critical", "关键", "极其重要，必须优先处理", 4, "#dc3545");
    
    /**
     * 优先级代码
     */
    private final String code;
    
    /**
     * 优先级显示名称
     */
    private final String displayName;
    
    /**
     * 优先级描述
     */
    private final String description;
    
    /**
     * 优先级权重（数值越大优先级越高）
     */
    private final int weight;
    
    /**
     * 优先级颜色代码
     */
    private final String colorCode;
    
    /**
     * 构造函数
     * 
     * @param code 优先级代码
     * @param displayName 显示名称
     * @param description 描述
     * @param weight 权重
     * @param colorCode 颜色代码
     */
    Priority(String code, String displayName, String description, int weight, String colorCode) {
        this.code = code;
        this.displayName = displayName;
        this.description = description;
        this.weight = weight;
        this.colorCode = colorCode;
    }
    
    /**
     * 根据代码查找优先级
     * 
     * @param code 优先级代码
     * @return 对应的优先级，如果未找到返回MEDIUM
     */
    public static Priority fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return MEDIUM;
        }
        
        return Arrays.stream(values())
            .filter(priority -> priority.code.equalsIgnoreCase(code.trim()))
            .findFirst()
            .orElse(MEDIUM);
    }
    
    /**
     * 根据显示名称查找优先级
     * 
     * @param displayName 显示名称
     * @return 对应的优先级，如果未找到返回MEDIUM
     */
    public static Priority fromDisplayName(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) {
            return MEDIUM;
        }
        
        return Arrays.stream(values())
            .filter(priority -> priority.displayName.equals(displayName.trim()))
            .findFirst()
            .orElse(MEDIUM);
    }
    
    /**
     * 根据权重查找优先级
     * 
     * @param weight 权重值
     * @return 对应的优先级，如果未找到返回MEDIUM
     */
    public static Priority fromWeight(int weight) {
        return Arrays.stream(values())
            .filter(priority -> priority.weight == weight)
            .findFirst()
            .orElse(MEDIUM);
    }
    
    /**
     * 获取默认优先级
     * 
     * @return 默认优先级（中等）
     */
    public static Priority getDefault() {
        return MEDIUM;
    }
    
    /**
     * 获取最高优先级
     * 
     * @return 最高优先级
     */
    public static Priority getHighest() {
        return CRITICAL;
    }
    
    /**
     * 获取最低优先级
     * 
     * @return 最低优先级
     */
    public static Priority getLowest() {
        return LOW;
    }
    
    /**
     * 检查是否为高优先级（高或关键）
     * 
     * @return 如果是高优先级返回true
     */
    public boolean isHigh() {
        return this == HIGH || this == CRITICAL;
    }
    
    /**
     * 检查是否为低优先级
     * 
     * @return 如果是低优先级返回true
     */
    public boolean isLow() {
        return this == LOW;
    }
    
    /**
     * 检查是否为关键优先级
     * 
     * @return 如果是关键优先级返回true
     */
    public boolean isCritical() {
        return this == CRITICAL;
    }
    
    /**
     * 比较优先级高低
     * 
     * @param other 要比较的优先级
     * @return 如果当前优先级更高返回正数，相等返回0，更低返回负数
     */
    public int compareTo(Priority other) {
        return Integer.compare(this.weight, other.weight);
    }
    
    /**
     * 检查是否比另一个优先级高
     * 
     * @param other 要比较的优先级
     * @return 如果当前优先级更高返回true
     */
    public boolean isHigherThan(Priority other) {
        return this.weight > other.weight;
    }
    
    /**
     * 检查是否比另一个优先级低
     * 
     * @param other 要比较的优先级
     * @return 如果当前优先级更低返回true
     */
    public boolean isLowerThan(Priority other) {
        return this.weight < other.weight;
    }
    
    /**
     * 获取优先级排序的比较器
     * 按优先级权重降序排列（高优先级在前）
     * 
     * @return 比较器
     */
    public static Comparator<Priority> getComparator() {
        return Comparator.comparingInt(Priority::getWeight).reversed();
    }
    
    /**
     * 计算紧急程度系数
     * 用于任务调度算法
     * 
     * @return 紧急程度系数（1.0-4.0）
     */
    public double getUrgencyFactor() {
        return switch (this) {
            case LOW -> 1.0;
            case MEDIUM -> 2.0;
            case HIGH -> 3.0;
            case CRITICAL -> 4.0;
        };
    }
    
    /**
     * 获取建议的处理时间范围（小时）
     * 
     * @return 建议处理时间范围的描述
     */
    public String getSuggestedTimeframe() {
        return switch (this) {
            case LOW -> "1-2周内处理";
            case MEDIUM -> "3-5天内处理";
            case HIGH -> "24小时内处理";
            case CRITICAL -> "立即处理";
        };
    }
    
    /**
     * 获取优先级图标
     * 
     * @return 图标名称
     */
    public String getIcon() {
        return switch (this) {
            case LOW -> "arrow-down";
            case MEDIUM -> "minus";
            case HIGH -> "arrow-up";
            case CRITICAL -> "alert-triangle";
        };
    }
    
    /**
     * 获取CSS样式类名
     * 
     * @return CSS类名
     */
    public String getCssClass() {
        return "priority-" + code;
    }
    
    /**
     * 获取优先级的徽章样式
     * 
     * @return 徽章CSS类名
     */
    public String getBadgeClass() {
        return switch (this) {
            case LOW -> "badge-success";
            case MEDIUM -> "badge-secondary";
            case HIGH -> "badge-warning";
            case CRITICAL -> "badge-danger";
        };
    }
}