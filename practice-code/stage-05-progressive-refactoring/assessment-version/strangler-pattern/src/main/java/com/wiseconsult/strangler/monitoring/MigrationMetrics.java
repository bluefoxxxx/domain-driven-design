package com.wiseconsult.strangler.monitoring;

import io.micrometer.core.instrument.*;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 迁移指标收集器 - 绞杀者模式的监控核心
 * 
 * TODO: 学生需要完成的实现内容：
 * 1. 完善各种业务指标的收集逻辑
 * 2. 实现性能指标的统计和分析
 * 3. 完成异常和错误指标的跟踪
 * 4. 实现指标数据的持久化和报告生成
 * 5. 完善告警机制和阈值配置
 * 
 * 监控指标设计原理：
 * - 全面覆盖：涵盖性能、可用性、准确性、业务指标
 * - 实时监控：支持实时指标收集和告警
 * - 历史追踪：保存历史数据便于趋势分析
 * - 多维分析：支持按用户、时间、场景等维度分析
 */
@Service
public class MigrationMetrics {
    
    private static final Logger log = LoggerFactory.getLogger(MigrationMetrics.class);
    
    private final MeterRegistry meterRegistry;
    
    // 基础计数器
    private final Counter newSystemCallsCounter;
    private final Counter legacySystemCallsCounter;
    private final Counter routingDecisionsCounter;
    private final Counter errorsCounter;
    private final Counter fallbacksCounter;
    
    // 性能指标
    private final Timer newSystemLatencyTimer;
    private final Timer legacySystemLatencyTimer;
    private final Timer routingDecisionTimer;
    
    // 业务指标
    private final Gauge activeUsersGauge;
    private final Counter successfulOrdersCounter;
    private final Counter failedOrdersCounter;
    
    // 内存中的统计数据
    private final Map<String, UserMetrics> userMetricsMap = new ConcurrentHashMap<>();
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final AtomicLong activeUsers = new AtomicLong(0);
    
    public MigrationMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // TODO: 学生实现 - 初始化各种指标收集器
        this.newSystemCallsCounter = Counter.builder("migration.system.calls")
            .tag("system", "new")
            .description("新系统调用次数")
            .register(meterRegistry);
            
        this.legacySystemCallsCounter = Counter.builder("migration.system.calls")
            .tag("system", "legacy")
            .description("遗留系统调用次数")
            .register(meterRegistry);
            
        this.routingDecisionsCounter = Counter.builder("migration.routing.decisions")
            .description("路由决策次数")
            .register(meterRegistry);
            
        this.errorsCounter = Counter.builder("migration.errors")
            .description("系统错误次数")
            .register(meterRegistry);
            
        this.fallbacksCounter = Counter.builder("migration.fallbacks")
            .description("回退到遗留系统次数")
            .register(meterRegistry);
        
        // 性能计时器
        this.newSystemLatencyTimer = Timer.builder("migration.system.latency")
            .tag("system", "new")
            .description("新系统响应时间")
            .register(meterRegistry);
            
        this.legacySystemLatencyTimer = Timer.builder("migration.system.latency")
            .tag("system", "legacy")
            .description("遗留系统响应时间")
            .register(meterRegistry);
            
        this.routingDecisionTimer = Timer.builder("migration.routing.latency")
            .description("路由决策耗时")
            .register(meterRegistry);
        
        // 业务指标
        this.activeUsersGauge = Gauge.builder("migration.users.active")
            .description("当前活跃用户数")
            .register(meterRegistry, this, MigrationMetrics::getActiveUsersCount);
            
        this.successfulOrdersCounter = Counter.builder("migration.orders.successful")
            .description("成功处理的订单数")
            .register(meterRegistry);
            
        this.failedOrdersCounter = Counter.builder("migration.orders.failed")
            .description("处理失败的订单数")
            .register(meterRegistry);
    }
    
    /**
     * TODO: 学生实现 - 记录新系统调用
     * 
     * 实现要点：
     * 1. 区分成功和失败的调用
     * 2. 记录用户维度的统计信息
     * 3. 更新相关的业务指标
     * 4. 触发必要的告警检查
     */
    public void recordNewSystemCall(String userId, boolean success) {
        newSystemCallsCounter.increment(Tags.of("success", String.valueOf(success)));
        totalRequests.incrementAndGet();
        
        // TODO: 学生实现用户维度统计
        UserMetrics userMetrics = userMetricsMap.computeIfAbsent(userId, k -> new UserMetrics(userId));
        userMetrics.recordNewSystemCall(success);
        
        if (success) {
            successfulOrdersCounter.increment(Tags.of("system", "new"));
            log.debug("记录新系统成功调用，用户ID：{}", userId);
        } else {
            failedOrdersCounter.increment(Tags.of("system", "new"));
            log.warn("记录新系统失败调用，用户ID：{}", userId);
        }
        
        // TODO: 学生实现告警检查
        checkErrorRateAlert(userId);
    }
    
    /**
     * TODO: 学生实现 - 记录遗留系统调用
     */
    public void recordLegacySystemCall(String userId, boolean success) {
        legacySystemCallsCounter.increment(Tags.of("success", String.valueOf(success)));
        totalRequests.incrementAndGet();
        
        // TODO: 学生实现用户维度统计
        UserMetrics userMetrics = userMetricsMap.computeIfAbsent(userId, k -> new UserMetrics(userId));
        userMetrics.recordLegacySystemCall(success);
        
        if (success) {
            successfulOrdersCounter.increment(Tags.of("system", "legacy"));
            log.debug("记录遗留系统成功调用，用户ID：{}", userId);
        } else {
            failedOrdersCounter.increment(Tags.of("system", "legacy"));
            log.warn("记录遗留系统失败调用，用户ID：{}", userId);
        }
    }
    
    /**
     * TODO: 学生实现 - 记录路由决策
     * 
     * 实现要点：
     * 1. 记录路由决策的类型和原因
     * 2. 统计不同路由策略的使用频次
     * 3. 分析路由决策的准确性
     */
    public void recordRoutingDecision(String userId, boolean routedToNew, String reason) {
        routingDecisionsCounter.increment(
            Tags.of(
                "destination", routedToNew ? "new" : "legacy",
                "reason_type", classifyRoutingReason(reason)
            )
        );
        
        // TODO: 学生实现路由决策统计
        UserMetrics userMetrics = userMetricsMap.computeIfAbsent(userId, k -> new UserMetrics(userId));
        userMetrics.recordRoutingDecision(routedToNew, reason);
        
        log.debug("记录路由决策，用户ID：{}，路由到：{}，原因：{}", 
            userId, routedToNew ? "新系统" : "遗留系统", reason);
    }
    
    /**
     * TODO: 学生实现 - 记录响应时间
     * 
     * 实现要点：
     * 1. 分别统计新老系统的响应时间
     * 2. 计算响应时间的分布情况
     * 3. 识别性能异常和趋势变化
     */
    public void recordRequestLatency(String system, LocalDateTime startTime, LocalDateTime endTime) {
        Duration latency = Duration.between(startTime, endTime);
        
        if ("new".equals(system)) {
            newSystemLatencyTimer.record(latency);
        } else {
            legacySystemLatencyTimer.record(latency);
        }
        
        // TODO: 学生实现性能异常检测
        if (latency.toMillis() > 5000) { // 超过5秒认为是慢请求
            log.warn("检测到慢请求，系统：{}，耗时：{}ms", system, latency.toMillis());
        }
    }
    
    /**
     * TODO: 学生实现 - 记录系统错误
     * 
     * 实现要点：
     * 1. 分类记录不同类型的错误
     * 2. 统计错误频率和趋势
     * 3. 关联错误与用户行为
     */
    public void recordError(String userId, Exception error) {
        String errorType = error.getClass().getSimpleName();
        errorsCounter.increment(
            Tags.of(
                "error_type", errorType,
                "user_id", userId
            )
        );
        
        // TODO: 学生实现错误详细记录
        UserMetrics userMetrics = userMetricsMap.computeIfAbsent(userId, k -> new UserMetrics(userId));
        userMetrics.recordError(error);
        
        log.error("记录系统错误，用户ID：{}，错误类型：{}", userId, errorType, error);
        
        // TODO: 学生实现严重错误告警
        if (isCriticalError(error)) {
            triggerCriticalErrorAlert(userId, error);
        }
    }
    
    /**
     * TODO: 学生实现 - 记录回退操作
     */
    public void recordFallback(String userId) {
        fallbacksCounter.increment(Tags.of("user_id", userId));
        
        UserMetrics userMetrics = userMetricsMap.computeIfAbsent(userId, k -> new UserMetrics(userId));
        userMetrics.recordFallback();
        
        log.warn("记录回退操作，用户ID：{}", userId);
    }
    
    /**
     * TODO: 学生实现 - 记录严重故障
     */
    public void recordCriticalFailure(String userId) {
        errorsCounter.increment(
            Tags.of(
                "severity", "critical",
                "user_id", userId
            )
        );
        
        log.error("记录严重故障，用户ID：{}", userId);
        
        // TODO: 学生实现紧急告警
        triggerEmergencyAlert(userId);
    }
    
    /**
     * TODO: 学生实现 - 记录一致性检查结果
     */
    public void recordConsistentCheck(String orderId) {
        Counter consistencyCounter = Counter.builder("migration.consistency.checks")
            .tag("result", "consistent")
            .register(meterRegistry);
        consistencyCounter.increment();
        
        log.debug("记录一致性检查通过，订单ID：{}", orderId);
    }
    
    /**
     * TODO: 学生实现 - 记录不一致问题
     */
    public void recordInconsistency(DataConsistencyChecker.ConsistencyCheckResult result) {
        Counter inconsistencyCounter = Counter.builder("migration.consistency.checks")
            .tag("result", "inconsistent")
            .tag("severity", result.getSeverity().name().toLowerCase())
            .register(meterRegistry);
        inconsistencyCounter.increment();
        
        log.warn("记录数据不一致，订单ID：{}，严重程度：{}", 
            result.getOrderId(), result.getSeverity());
    }
    
    /**
     * TODO: 学生实现 - 记录检查失败
     */
    public void recordCheckFailure(String orderId, Exception error) {
        Counter failureCounter = Counter.builder("migration.consistency.failures")
            .tag("error_type", error.getClass().getSimpleName())
            .register(meterRegistry);
        failureCounter.increment();
        
        log.error("记录一致性检查失败，订单ID：{}", orderId, error);
    }
    
    // ============================================
    // 指标查询和分析方法
    // ============================================
    
    /**
     * TODO: 学生实现 - 获取系统迁移统计报告
     */
    public MigrationReport generateMigrationReport() {
        MigrationReport report = new MigrationReport();
        
        // TODO: 学生实现报告数据收集
        report.totalRequests = totalRequests.get();
        report.newSystemCalls = (long) newSystemCallsCounter.count();
        report.legacySystemCalls = (long) legacySystemCallsCounter.count();
        report.errorCount = (long) errorsCounter.count();
        report.fallbackCount = (long) fallbacksCounter.count();
        
        // 计算成功率
        if (report.totalRequests > 0) {
            report.successRate = (double) (report.totalRequests - report.errorCount) / report.totalRequests;
        }
        
        // 计算新系统采用率
        if (report.totalRequests > 0) {
            report.newSystemAdoptionRate = (double) report.newSystemCalls / report.totalRequests;
        }
        
        return report;
    }
    
    /**
     * TODO: 学生实现 - 获取用户维度的指标
     */
    public UserMetrics getUserMetrics(String userId) {
        return userMetricsMap.get(userId);
    }
    
    /**
     * 获取当前活跃用户数
     */
    public double getActiveUsersCount() {
        return activeUsers.get();
    }
    
    // ============================================
    // 私有辅助方法
    // ============================================
    
    /**
     * TODO: 学生实现 - 分类路由原因
     */
    private String classifyRoutingReason(String reason) {
        if (reason.contains("用户级别")) return "user_level";
        if (reason.contains("百分比")) return "percentage";
        if (reason.contains("场景")) return "scenario";
        if (reason.contains("时间窗口")) return "time_window";
        if (reason.contains("健康")) return "health_check";
        return "other";
    }
    
    /**
     * TODO: 学生实现 - 判断是否为严重错误
     */
    private boolean isCriticalError(Exception error) {
        // TODO: 学生定义严重错误的判断标准
        return error instanceof RuntimeException || 
               error.getMessage().contains("database") ||
               error.getMessage().contains("timeout");
    }
    
    /**
     * TODO: 学生实现 - 错误率告警检查
     */
    private void checkErrorRateAlert(String userId) {
        UserMetrics userMetrics = userMetricsMap.get(userId);
        if (userMetrics != null && userMetrics.getErrorRate() > 0.1) { // 错误率超过10%
            log.warn("用户错误率过高，用户ID：{}，错误率：{}", userId, userMetrics.getErrorRate());
        }
    }
    
    /**
     * TODO: 学生实现 - 触发严重错误告警
     */
    private void triggerCriticalErrorAlert(String userId, Exception error) {
        log.error("触发严重错误告警，用户ID：{}，错误：{}", userId, error.getMessage());
        // TODO: 集成告警系统（邮件、短信、企业微信等）
    }
    
    /**
     * TODO: 学生实现 - 触发紧急告警
     */
    private void triggerEmergencyAlert(String userId) {
        log.error("触发紧急告警，用户ID：{}", userId);
        // TODO: 集成紧急告警系统
    }
    
    // ============================================
    // 内部类定义
    // ============================================
    
    /**
     * 用户维度指标
     */
    public static class UserMetrics {
        private final String userId;
        private final AtomicLong totalRequests = new AtomicLong(0);
        private final AtomicLong newSystemCalls = new AtomicLong(0);
        private final AtomicLong legacySystemCalls = new AtomicLong(0);
        private final AtomicLong errors = new AtomicLong(0);
        private final AtomicLong fallbacks = new AtomicLong(0);
        
        public UserMetrics(String userId) {
            this.userId = userId;
        }
        
        public void recordNewSystemCall(boolean success) {
            totalRequests.incrementAndGet();
            newSystemCalls.incrementAndGet();
            if (!success) errors.incrementAndGet();
        }
        
        public void recordLegacySystemCall(boolean success) {
            totalRequests.incrementAndGet();
            legacySystemCalls.incrementAndGet();
            if (!success) errors.incrementAndGet();
        }
        
        public void recordRoutingDecision(boolean routedToNew, String reason) {
            // 可以记录路由决策的详细信息
        }
        
        public void recordError(Exception error) {
            errors.incrementAndGet();
        }
        
        public void recordFallback() {
            fallbacks.incrementAndGet();
        }
        
        public double getErrorRate() {
            long total = totalRequests.get();
            return total > 0 ? (double) errors.get() / total : 0.0;
        }
        
        // Getters
        public String getUserId() { return userId; }
        public long getTotalRequests() { return totalRequests.get(); }
        public long getNewSystemCalls() { return newSystemCalls.get(); }
        public long getLegacySystemCalls() { return legacySystemCalls.get(); }
        public long getErrors() { return errors.get(); }
        public long getFallbacks() { return fallbacks.get(); }
    }
    
    /**
     * 迁移报告
     */
    public static class MigrationReport {
        public long totalRequests;
        public long newSystemCalls;
        public long legacySystemCalls;
        public long errorCount;
        public long fallbackCount;
        public double successRate;
        public double newSystemAdoptionRate;
        public LocalDateTime generatedAt = LocalDateTime.now();
        
        @Override
        public String toString() {
            return String.format(
                "MigrationReport{totalRequests=%d, newSystemCalls=%d, legacySystemCalls=%d, " +
                "errorCount=%d, successRate=%.2f%%, newSystemAdoptionRate=%.2f%%}",
                totalRequests, newSystemCalls, legacySystemCalls, errorCount, 
                successRate * 100, newSystemAdoptionRate * 100
            );
        }
    }
}