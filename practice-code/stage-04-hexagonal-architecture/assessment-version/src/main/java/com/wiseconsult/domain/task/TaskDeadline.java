package com.wiseconsult.domain.task;

import com.wiseconsult.domain.shared.ValueObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * 任务截止时间值对象
 * 
 * 封装任务截止时间的业务逻辑，包括时间验证、提醒计算等功能。
 * 支持时区处理和灵活的时间格式。
 */
@Getter
@EqualsAndHashCode(callSuper = true)
public final class TaskDeadline extends ValueObject {
    
    /**
     * 默认时区（系统时区）
     */
    private static final ZoneId DEFAULT_ZONE = ZoneId.systemDefault();
    
    /**
     * 最大允许的未来时间（1年）
     */
    private static final Duration MAX_FUTURE_DURATION = Duration.ofDays(365);
    
    /**
     * 截止时间
     */
    private final LocalDateTime deadline;
    
    /**
     * 时区信息
     */
    private final ZoneId zoneId;
    
    /**
     * 私有构造函数，通过静态工厂方法创建
     * 
     * @param deadline 截止时间
     * @param zoneId 时区
     */
    private TaskDeadline(LocalDateTime deadline, ZoneId zoneId) {
        this.deadline = deadline;
        this.zoneId = zoneId != null ? zoneId : DEFAULT_ZONE;
        validate();
    }
    
    /**
     * 静态工厂方法：创建任务截止时间（使用默认时区）
     * 
     * @param deadline 截止时间
     * @return 任务截止时间对象
     * @throws IllegalArgumentException 如果截止时间无效
     */
    public static TaskDeadline of(LocalDateTime deadline) {
        return new TaskDeadline(deadline, DEFAULT_ZONE);
    }
    
    /**
     * 静态工厂方法：创建任务截止时间（指定时区）
     * 
     * @param deadline 截止时间
     * @param zoneId 时区
     * @return 任务截止时间对象
     * @throws IllegalArgumentException 如果截止时间无效
     */
    public static TaskDeadline of(LocalDateTime deadline, ZoneId zoneId) {
        return new TaskDeadline(deadline, zoneId);
    }
    
    /**
     * 静态工厂方法：从ZonedDateTime创建
     * 
     * @param zonedDateTime 带时区的日期时间
     * @return 任务截止时间对象
     */
    public static TaskDeadline of(ZonedDateTime zonedDateTime) {
        return new TaskDeadline(
            zonedDateTime.toLocalDateTime(),
            zonedDateTime.getZone()
        );
    }
    
    /**
     * 静态工厂方法：从Instant创建（使用默认时区）
     * 
     * @param instant 时间戳
     * @return 任务截止时间对象
     */
    public static TaskDeadline of(Instant instant) {
        return new TaskDeadline(
            LocalDateTime.ofInstant(instant, DEFAULT_ZONE),
            DEFAULT_ZONE
        );
    }
    
    /**
     * 静态工厂方法：创建相对截止时间
     * 
     * @param duration 从现在开始的持续时间
     * @return 任务截止时间对象
     */
    public static TaskDeadline fromNow(Duration duration) {
        return new TaskDeadline(
            LocalDateTime.now().plus(duration),
            DEFAULT_ZONE
        );
    }
    
    /**
     * 静态工厂方法：创建指定天数后的截止时间
     * 
     * @param days 天数
     * @return 任务截止时间对象
     */
    public static TaskDeadline inDays(int days) {
        return new TaskDeadline(
            LocalDateTime.now().plusDays(days),
            DEFAULT_ZONE
        );
    }
    
    /**
     * 静态工厂方法：创建指定小时后的截止时间
     * 
     * @param hours 小时数
     * @return 任务截止时间对象
     */
    public static TaskDeadline inHours(int hours) {
        return new TaskDeadline(
            LocalDateTime.now().plusHours(hours),
            DEFAULT_ZONE
        );
    }
    
    /**
     * 验证截止时间
     * 
     * @throws IllegalArgumentException 如果截止时间无效
     */
    @Override
    protected void validate() {
        if (deadline == null) {
            throw new IllegalArgumentException("截止时间不能为空");
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        // 检查是否为过去时间
        if (deadline.isBefore(now)) {
            throw new IllegalArgumentException("截止时间不能早于当前时间");
        }
        
        // 检查是否超过最大允许范围
        if (deadline.isAfter(now.plus(MAX_FUTURE_DURATION))) {
            throw new IllegalArgumentException("截止时间不能超过一年后");
        }
    }
    
    /**
     * 转换为ZonedDateTime
     * 
     * @return 带时区的日期时间
     */
    public ZonedDateTime toZonedDateTime() {
        return deadline.atZone(zoneId);
    }
    
    /**
     * 转换为Instant
     * 
     * @return 时间戳
     */
    public Instant toInstant() {
        return deadline.atZone(zoneId).toInstant();
    }
    
    /**
     * 检查是否已过期
     * 
     * @return 如果已过期返回true
     */
    public boolean isExpired() {
        return deadline.isBefore(LocalDateTime.now());
    }
    
    /**
     * 检查是否接近截止时间
     * 
     * @param threshold 阈值时间
     * @return 如果接近截止时间返回true
     */
    public boolean isApproaching(Duration threshold) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime warningTime = deadline.minus(threshold);
        return now.isAfter(warningTime) && now.isBefore(deadline);
    }
    
    /**
     * 检查是否在24小时内到期
     * 
     * @return 如果在24小时内到期返回true
     */
    public boolean isDueWithin24Hours() {
        return isApproaching(Duration.ofHours(24));
    }
    
    /**
     * 检查是否在一周内到期
     * 
     * @return 如果在一周内到期返回true
     */
    public boolean isDueWithinWeek() {
        return isApproaching(Duration.ofDays(7));
    }
    
    /**
     * 计算距离截止时间的剩余时间
     * 
     * @return 剩余时间，如果已过期返回负值
     */
    public Duration getRemainingTime() {
        return Duration.between(LocalDateTime.now(), deadline);
    }
    
    /**
     * 计算距离截止时间的剩余天数
     * 
     * @return 剩余天数，如果已过期返回负值
     */
    public long getRemainingDays() {
        return ChronoUnit.DAYS.between(LocalDateTime.now(), deadline);
    }
    
    /**
     * 计算距离截止时间的剩余小时数
     * 
     * @return 剩余小时数，如果已过期返回负值
     */
    public long getRemainingHours() {
        return ChronoUnit.HOURS.between(LocalDateTime.now(), deadline);
    }
    
    /**
     * 获取紧急程度等级
     * 
     * @return 紧急程度（0-4，0为已过期，4为充足时间）
     */
    public int getUrgencyLevel() {
        if (isExpired()) {
            return 0; // 已过期
        }
        
        long remainingHours = getRemainingHours();
        
        if (remainingHours <= 2) {
            return 1; // 极其紧急
        } else if (remainingHours <= 24) {
            return 2; // 非常紧急
        } else if (remainingHours <= 72) {
            return 3; // 紧急
        } else {
            return 4; // 充足时间
        }
    }
    
    /**
     * 获取提醒时间点列表
     * 
     * @return 建议的提醒时间列表
     */
    public java.util.List<LocalDateTime> getReminderTimes() {
        java.util.List<LocalDateTime> reminders = new java.util.ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        // 1周前提醒
        LocalDateTime oneWeekBefore = deadline.minusWeeks(1);
        if (oneWeekBefore.isAfter(now)) {
            reminders.add(oneWeekBefore);
        }
        
        // 3天前提醒
        LocalDateTime threeDaysBefore = deadline.minusDays(3);
        if (threeDaysBefore.isAfter(now)) {
            reminders.add(threeDaysBefore);
        }
        
        // 1天前提醒
        LocalDateTime oneDayBefore = deadline.minusDays(1);
        if (oneDayBefore.isAfter(now)) {
            reminders.add(oneDayBefore);
        }
        
        // 2小时前提醒
        LocalDateTime twoHoursBefore = deadline.minusHours(2);
        if (twoHoursBefore.isAfter(now)) {
            reminders.add(twoHoursBefore);
        }
        
        return reminders;
    }
    
    /**
     * 延期截止时间
     * 
     * @param duration 延期时长
     * @return 新的截止时间对象
     */
    public TaskDeadline extend(Duration duration) {
        return new TaskDeadline(deadline.plus(duration), zoneId);
    }
    
    /**
     * 提前截止时间
     * 
     * @param duration 提前时长
     * @return 新的截止时间对象
     */
    public TaskDeadline moveEarlier(Duration duration) {
        return new TaskDeadline(deadline.minus(duration), zoneId);
    }
    
    /**
     * 格式化显示
     * 
     * @param pattern 格式模式
     * @return 格式化后的时间字符串
     */
    public String format(String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return deadline.format(formatter);
    }
    
    /**
     * 获取友好的时间显示
     * 
     * @return 人性化的时间描述
     */
    public String toFriendlyString() {
        long remainingDays = getRemainingDays();
        long remainingHours = getRemainingHours();
        
        if (isExpired()) {
            return "已过期";
        }
        
        if (remainingDays > 7) {
            return String.format("%d天后", remainingDays);
        } else if (remainingDays > 0) {
            return String.format("%d天%d小时后", remainingDays, remainingHours % 24);
        } else if (remainingHours > 0) {
            return String.format("%d小时后", remainingHours);
        } else {
            long remainingMinutes = ChronoUnit.MINUTES.between(LocalDateTime.now(), deadline);
            return String.format("%d分钟后", Math.max(0, remainingMinutes));
        }
    }
    
    /**
     * 获取字符串表示
     * 
     * @return 截止时间的字符串表示
     */
    @Override
    public String toString() {
        return deadline.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
    
    /**
     * 获取值对象的字符串表示内容
     * 
     * @return 截止时间和友好显示
     */
    @Override
    protected String getStringRepresentation() {
        return toString() + " (" + toFriendlyString() + ")";
    }
}