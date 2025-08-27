package com.wiseconsult.domain.task;

import com.wiseconsult.domain.shared.ValueObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * 任务截止时间值对象
 * 
 * 封装任务截止时间的业务逻辑和计算规则。
 * 截止时间是任务管理中的关键信息，影响任务优先级和执行计划。
 * 
 * 学习要点：
 * 1. 时间处理在领域模型中的最佳实践
 * 2. 值对象中复杂业务计算的封装
 * 3. 时区处理和时间格式化
 * 4. 业务规则在时间相关值对象中的体现
 * 5. 不可变时间对象的设计模式
 * 
 * 业务规则：
 * - 截止时间不能是过去的时间（创建时）
 * - 截止时间必须有明确的时区信息
 * - 支持可选的截止时间（某些任务可能没有硬性截止时间）
 * - 提供灵活的逾期和即将到期判断逻辑
 * 
 * TODO: 实现任务截止时间的完整业务逻辑
 */
@Getter
@EqualsAndHashCode(callSuper = true)
public final class TaskDeadline extends ValueObject {
    
    /**
     * 默认时区
     */
    private static final ZoneId DEFAULT_ZONE = ZoneId.systemDefault();
    
    /**
     * 即将到期的提前预警时间（小时）
     */
    private static final int DUE_SOON_HOURS = 24;
    
    /**
     * 无截止时间的单例实例
     */
    private static final TaskDeadline NO_DEADLINE = new TaskDeadline(null, false);
    
    /**
     * 截止时间点
     */
    private final Instant deadline;
    
    /**
     * 是否为硬性截止时间
     * true: 硬性截止，必须在此时间前完成
     * false: 软性截止，建议在此时间前完成
     */
    private final boolean isHard;
    
    /**
     * 私有构造函数
     * 
     * @param deadline 截止时间
     * @param isHard 是否为硬性截止时间
     */
    private TaskDeadline(Instant deadline, boolean isHard) {
        this.deadline = deadline;
        this.isHard = isHard;
        if (deadline != null) {
            validate();
        }
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建硬性截止时间
     * 
     * 提示：
     * 1. 验证截止时间不为null
     * 2. 可以选择验证截止时间不在过去（根据业务需要）
     * 3. 创建TaskDeadline实例，isHard设为true
     * 
     * @param deadline 截止时间
     * @return 硬性截止时间对象
     * @throws IllegalArgumentException 如果截止时间无效
     */
    public static TaskDeadline hard(Instant deadline) {
        // TODO: 实现创建硬性截止时间逻辑
        throw new UnsupportedOperationException("请实现创建硬性截止时间逻辑");
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建软性截止时间
     * 
     * @param deadline 截止时间
     * @return 软性截止时间对象
     * @throws IllegalArgumentException 如果截止时间无效
     */
    public static TaskDeadline soft(Instant deadline) {
        // TODO: 实现创建软性截止时间逻辑
        throw new UnsupportedOperationException("请实现创建软性截止时间逻辑");
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建从LocalDateTime的截止时间
     * 
     * 使用系统默认时区转换LocalDateTime为Instant
     * 
     * @param localDateTime 本地时间
     * @param isHard 是否为硬性截止时间
     * @return 截止时间对象
     */
    public static TaskDeadline of(LocalDateTime localDateTime, boolean isHard) {
        // TODO: 实现从LocalDateTime创建截止时间逻辑
        throw new UnsupportedOperationException("请实现从LocalDateTime创建截止时间逻辑");
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建从ZonedDateTime的截止时间
     * 
     * @param zonedDateTime 带时区的时间
     * @param isHard 是否为硬性截止时间
     * @return 截止时间对象
     */
    public static TaskDeadline of(ZonedDateTime zonedDateTime, boolean isHard) {
        // TODO: 实现从ZonedDateTime创建截止时间逻辑
        throw new UnsupportedOperationException("请实现从ZonedDateTime创建截止时间逻辑");
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建无截止时间
     * 
     * @return 无截止时间的单例对象
     */
    public static TaskDeadline none() {
        // TODO: 返回无截止时间单例
        throw new UnsupportedOperationException("请实现创建无截止时间逻辑");
    }
    
    /**
     * TODO: 实现静态工厂方法 - 创建相对截止时间
     * 
     * 从当前时间开始，加上指定的小时数作为截止时间
     * 
     * @param hoursFromNow 从现在开始的小时数
     * @param isHard 是否为硬性截止时间
     * @return 截止时间对象
     */
    public static TaskDeadline fromNow(int hoursFromNow, boolean isHard) {
        // TODO: 实现创建相对截止时间逻辑
        throw new UnsupportedOperationException("请实现创建相对截止时间逻辑");
    }
    
    /**
     * TODO: 实现验证方法
     * 
     * 验证规则：
     * 1. 如果有截止时间，时间不能为null
     * 2. 可以根据业务需要检查是否为过去时间
     * 3. 验证时间的合理性（不能太远的未来）
     * 
     * @throws IllegalArgumentException 如果截止时间无效
     */
    @Override
    protected void validate() {
        // TODO: 实现截止时间验证逻辑
        throw new UnsupportedOperationException("请实现截止时间验证逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否有截止时间
     * 
     * @return 如果有截止时间返回true
     */
    public boolean hasDeadline() {
        // TODO: 实现截止时间存在检查逻辑
        throw new UnsupportedOperationException("请实现截止时间存在检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否已逾期
     * 
     * 提示：
     * 1. 如果没有截止时间，返回false
     * 2. 比较当前时间与截止时间
     * 3. 当前时间晚于截止时间则为逾期
     * 
     * @return 如果已逾期返回true
     */
    public boolean isOverdue() {
        // TODO: 实现逾期检查逻辑
        throw new UnsupportedOperationException("请实现逾期检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否即将到期
     * 
     * 即将到期定义：距离截止时间不足DUE_SOON_HOURS小时
     * 
     * @return 如果即将到期返回true
     */
    public boolean isDueSoon() {
        // TODO: 实现即将到期检查逻辑
        throw new UnsupportedOperationException("请实现即将到期检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否在指定时间范围内到期
     * 
     * @param hours 小时数
     * @return 如果在指定时间内到期返回true
     */
    public boolean isDueWithin(int hours) {
        // TODO: 实现指定时间范围到期检查逻辑
        throw new UnsupportedOperationException("请实现指定时间范围到期检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 计算距离截止时间的剩余时间
     * 
     * @param unit 时间单位
     * @return 剩余时间，负数表示已逾期
     */
    public long getRemainingTime(ChronoUnit unit) {
        // TODO: 实现剩余时间计算逻辑
        throw new UnsupportedOperationException("请实现剩余时间计算逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取逾期时间
     * 
     * @param unit 时间单位
     * @return 逾期时间，如果未逾期返回0
     */
    public long getOverdueTime(ChronoUnit unit) {
        // TODO: 实现逾期时间计算逻辑
        throw new UnsupportedOperationException("请实现逾期时间计算逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取人性化的时间描述
     * 
     * 返回形如"2小时后到期"、"已逾期3天"、"明天到期"的描述
     * 
     * @return 人性化的时间描述
     */
    public String getHumanReadableDescription() {
        // TODO: 实现人性化时间描述逻辑
        throw new UnsupportedOperationException("请实现人性化时间描述逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取紧急程度级别
     * 
     * 紧急程度级别：
     * - 非常紧急：已逾期或1小时内到期
     * - 紧急：24小时内到期
     * - 普通：一周内到期
     * - 宽松：超过一周或无截止时间
     * 
     * @return 紧急程度级别
     */
    public UrgencyLevel getUrgencyLevel() {
        // TODO: 实现紧急程度级别计算逻辑
        throw new UnsupportedOperationException("请实现紧急程度级别计算逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 创建延期后的新截止时间
     * 
     * 返回一个新的TaskDeadline对象，时间延后指定的小时数
     * 
     * @param hours 延期小时数
     * @return 延期后的新截止时间对象
     */
    public TaskDeadline extend(int hours) {
        // TODO: 实现截止时间延期逻辑
        throw new UnsupportedOperationException("请实现截止时间延期逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 转换为指定时区的本地时间
     * 
     * @param zoneId 目标时区
     * @return 指定时区的本地时间
     */
    public LocalDateTime toLocalDateTime(ZoneId zoneId) {
        // TODO: 实现时区转换逻辑
        throw new UnsupportedOperationException("请实现时区转换逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 格式化截止时间
     * 
     * @param formatter 时间格式化器
     * @param zoneId 时区
     * @return 格式化后的时间字符串
     */
    public String format(DateTimeFormatter formatter, ZoneId zoneId) {
        // TODO: 实现时间格式化逻辑
        throw new UnsupportedOperationException("请实现时间格式化逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 比较两个截止时间的先后
     * 
     * @param other 要比较的截止时间
     * @return 如果当前截止时间更早返回负数，相等返回0，更晚返回正数
     */
    public int compareTo(TaskDeadline other) {
        // TODO: 实现截止时间比较逻辑
        throw new UnsupportedOperationException("请实现截止时间比较逻辑");
    }
    
    /**
     * 紧急程度级别枚举
     */
    public enum UrgencyLevel {
        CRITICAL("非常紧急", "#dc3545"),
        HIGH("紧急", "#fd7e14"),
        MEDIUM("普通", "#ffc107"),
        LOW("宽松", "#28a745");
        
        private final String displayName;
        private final String colorCode;
        
        UrgencyLevel(String displayName, String colorCode) {
            this.displayName = displayName;
            this.colorCode = colorCode;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public String getColorCode() {
            return colorCode;
        }
    }
    
    /**
     * 获取字符串表示
     * 
     * @return 截止时间的字符串形式
     */
    @Override
    public String toString() {
        if (!hasDeadline()) {
            return "无截止时间";
        }
        return String.format("%s截止时间: %s", 
                           isHard ? "硬性" : "软性", 
                           deadline.toString());
    }
    
    /**
     * 获取值对象的字符串表示内容
     * 
     * @return 截止时间详细信息
     */
    @Override
    protected String getStringRepresentation() {
        if (!hasDeadline()) {
            return "no deadline";
        }
        return String.format("deadline=%s, hard=%s", deadline, isHard);
    }
}