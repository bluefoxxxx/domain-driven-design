package com.wiseconsult.strangler.consistency;

import com.wiseconsult.legacy.entity.Order;
import com.wiseconsult.legacy.service.LegacyOrderService;
import com.wiseconsult.refactored.application.service.OrderApplicationService;
import com.wiseconsult.refactored.domain.model.OrderId;
import com.wiseconsult.strangler.monitoring.ConsistencyMetrics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * 数据一致性检查器 - 确保新老系统数据同步
 * 
 * TODO: 学生需要完成的实现内容：
 * 1. 实现订单数据的详细比较逻辑
 * 2. 完善数据不一致的修复机制
 * 3. 实现定时一致性检查任务
 * 4. 完成一致性报告生成功能
 * 5. 实现严重问题的告警机制
 * 
 * 一致性保证策略：
 * - 实时检查：在关键操作后立即检查数据一致性
 * - 定时检查：定期批量检查系统间数据差异
 * - 修复机制：发现不一致时自动或手动修复
 * - 监控告警：一致性问题及时通知相关人员
 */
@Service
public class DataConsistencyChecker {
    
    private static final Logger log = LoggerFactory.getLogger(DataConsistencyChecker.class);
    
    private final LegacyOrderService legacyOrderService;
    private final OrderApplicationService newOrderService;
    private final ConsistencyMetrics consistencyMetrics;
    
    // 一致性检查配置
    private final ConsistencyConfig config = new ConsistencyConfig();
    
    public DataConsistencyChecker(LegacyOrderService legacyOrderService,
                                OrderApplicationService newOrderService,
                                ConsistencyMetrics consistencyMetrics) {
        this.legacyOrderService = legacyOrderService;
        this.newOrderService = newOrderService;
        this.consistencyMetrics = consistencyMetrics;
    }
    
    /**
     * TODO: 学生实现 - 检查指定订单的数据一致性
     * 
     * 实现要点：
     * 1. 从两个系统获取相同订单数据
     * 2. 逐字段比较数据差异
     * 3. 生成详细的比较报告
     * 4. 根据差异严重程度分类处理
     */
    @Async
    public CompletableFuture<ConsistencyCheckResult> checkOrderConsistency(String orderId) {
        log.debug("开始检查订单数据一致性，订单ID：{}", orderId);
        
        try {
            // TODO: 学生实现 - 从两个系统获取数据
            var legacyOrderResult = legacyOrderService.getOrderById(orderId);
            var newOrderResult = newOrderService.findOrderById(OrderId.of(orderId));
            
            // TODO: 学生实现 - 检查数据存在性
            if (legacyOrderResult.isFailure() && newOrderResult.isEmpty()) {
                // 两个系统都没有数据，一致但可能有问题
                ConsistencyCheckResult result = ConsistencyCheckResult.consistent(orderId);
                result.addNote("两个系统都没有找到订单数据");
                return CompletableFuture.completedFuture(result);
            }
            
            if (legacyOrderResult.isFailure()) {
                // 只有新系统有数据
                ConsistencyCheckResult result = ConsistencyCheckResult.inconsistent(orderId);
                result.addIssue("遗留系统缺少订单数据");
                result.setSuggestedAction("考虑将新系统数据同步到遗留系统");
                recordInconsistency(result);
                return CompletableFuture.completedFuture(result);
            }
            
            if (newOrderResult.isEmpty()) {
                // 只有遗留系统有数据
                ConsistencyCheckResult result = ConsistencyCheckResult.inconsistent(orderId);
                result.addIssue("新系统缺少订单数据");
                result.setSuggestedAction("考虑将遗留系统数据同步到新系统");
                recordInconsistency(result);
                return CompletableFuture.completedFuture(result);
            }
            
            // TODO: 学生实现 - 两个系统都有数据，进行详细比较
            Order legacyOrder = legacyOrderResult.getData();
            OrderDto newOrder = newOrderResult.get();
            
            ConsistencyCheckResult result = compareOrderData(legacyOrder, newOrder);
            
            if (result.isConsistent()) {
                consistencyMetrics.recordConsistentCheck(orderId);
                log.debug("订单数据一致性检查通过，订单ID：{}", orderId);
            } else {
                recordInconsistency(result);
                log.warn("订单数据不一致，订单ID：{}，问题：{}", orderId, result.getIssues());
            }
            
            return CompletableFuture.completedFuture(result);
            
        } catch (Exception e) {
            log.error("订单一致性检查失败，订单ID：{}", orderId, e);
            consistencyMetrics.recordCheckFailure(orderId, e);
            
            ConsistencyCheckResult result = ConsistencyCheckResult.failed(orderId);
            result.setException(e);
            return CompletableFuture.completedFuture(result);
        }
    }
    
    /**
     * TODO: 学生实现 - 比较两个系统的订单数据
     * 
     * 实现要点：
     * 1. 比较基本字段（用户ID、地址等）
     * 2. 比较业务字段（状态、金额等）
     * 3. 比较时间戳字段
     * 4. 处理数据类型差异和精度问题
     */
    private ConsistencyCheckResult compareOrderData(Order legacyOrder, OrderDto newOrder) {
        String orderId = legacyOrder.getId();
        ConsistencyCheckResult result = new ConsistencyCheckResult(orderId);
        
        // TODO: 学生实现各种字段比较
        compareBasicFields(legacyOrder, newOrder, result);
        compareOrderStatus(legacyOrder, newOrder, result);
        compareOrderAmount(legacyOrder, newOrder, result);
        compareTimestamps(legacyOrder, newOrder, result);
        
        // 判断整体一致性
        result.setConsistent(result.getIssues().isEmpty());
        
        return result;
    }
    
    /**
     * TODO: 学生实现 - 比较基本字段
     */
    private void compareBasicFields(Order legacyOrder, OrderDto newOrder, ConsistencyCheckResult result) {
        // TODO: 学生实现用户ID比较
        if (!legacyOrder.getUserId().equals(newOrder.getUserId())) {
            result.addIssue(String.format("用户ID不一致：遗留系统=%s，新系统=%s", 
                legacyOrder.getUserId(), newOrder.getUserId()));
        }
        
        // TODO: 学生实现收货地址比较
        if (!Objects.equals(legacyOrder.getShippingAddress(), newOrder.getShippingAddress())) {
            result.addIssue(String.format("收货地址不一致：遗留系统=%s，新系统=%s",
                legacyOrder.getShippingAddress(), newOrder.getShippingAddress()));
        }
    }
    
    /**
     * TODO: 学生实现 - 比较订单状态
     */
    private void compareOrderStatus(Order legacyOrder, OrderDto newOrder, ConsistencyCheckResult result) {
        // TODO: 学生实现状态转换和比较逻辑
        String legacyStatus = convertLegacyStatusToString(legacyOrder.getStatus());
        String newStatus = newOrder.getStatus();
        
        if (!legacyStatus.equals(newStatus)) {
            result.addIssue(String.format("订单状态不一致：遗留系统=%s(%d)，新系统=%s",
                legacyStatus, legacyOrder.getStatus(), newStatus));
            result.setSeverity(ConsistencyCheckResult.Severity.HIGH);
        }
    }
    
    /**
     * TODO: 学生实现 - 比较订单金额
     */
    private void compareOrderAmount(Order legacyOrder, OrderDto newOrder, ConsistencyCheckResult result) {
        BigDecimal legacyAmount = legacyOrder.getTotalAmount();
        BigDecimal newAmount = newOrder.getTotalAmount();
        
        // TODO: 学生实现BigDecimal精确比较
        if (legacyAmount.compareTo(newAmount) != 0) {
            result.addIssue(String.format("订单金额不一致：遗留系统=%s，新系统=%s",
                legacyAmount, newAmount));
            result.setSeverity(ConsistencyCheckResult.Severity.CRITICAL);
        }
    }
    
    /**
     * TODO: 学生实现 - 比较时间戳
     */
    private void compareTimestamps(Order legacyOrder, OrderDto newOrder, ConsistencyCheckResult result) {
        // TODO: 学生实现创建时间比较（允许合理的时间差）
        if (Math.abs(Duration.between(legacyOrder.getCreatedAt(), newOrder.getCreatedAt()).toSeconds()) > 1) {
            result.addIssue(String.format("创建时间不一致：遗留系统=%s，新系统=%s",
                legacyOrder.getCreatedAt(), newOrder.getCreatedAt()));
            result.setSeverity(ConsistencyCheckResult.Severity.MEDIUM);
        }
    }
    
    /**
     * TODO: 学生实现 - 定时一致性检查
     * 
     * 实现要点：
     * 1. 获取需要检查的订单列表
     * 2. 批量执行一致性检查
     * 3. 生成汇总报告
     * 4. 处理检查失败的情况
     */
    @Scheduled(cron = "0 0 * * * *") // 每小时执行一次
    public void scheduledConsistencyCheck() {
        if (!config.enableScheduledCheck) {
            return;
        }
        
        log.info("开始定时一致性检查");
        
        try {
            // TODO: 学生实现获取最近创建的订单进行检查
            List<String> recentOrderIds = getRecentOrderIds();
            
            List<CompletableFuture<ConsistencyCheckResult>> checkTasks = recentOrderIds.stream()
                .map(this::checkOrderConsistency)
                .toList();
            
            // 等待所有检查完成
            CompletableFuture<Void> allChecks = CompletableFuture.allOf(
                checkTasks.toArray(new CompletableFuture[0])
            );
            
            allChecks.thenRun(() -> {
                log.info("定时一致性检查完成，共检查{}个订单", recentOrderIds.size());
                generateConsistencyReport(recentOrderIds);
            });
            
        } catch (Exception e) {
            log.error("定时一致性检查失败", e);
        }
    }
    
    /**
     * TODO: 学生实现 - 获取最近的订单ID列表
     */
    private List<String> getRecentOrderIds() {
        // TODO: 学生实现从数据库查询最近创建的订单
        // 这里简化实现，返回模拟数据
        return List.of("ORD-001", "ORD-002", "ORD-003");
    }
    
    /**
     * TODO: 学生实现 - 生成一致性检查报告
     */
    private void generateConsistencyReport(List<String> orderIds) {
        // TODO: 学生实现生成详细的一致性检查报告
        log.info("一致性检查报告：检查了{}个订单", orderIds.size());
    }
    
    /**
     * 记录不一致问题
     */
    private void recordInconsistency(ConsistencyCheckResult result) {
        consistencyMetrics.recordInconsistency(result);
        
        // 严重问题发送告警
        if (result.getSeverity() == ConsistencyCheckResult.Severity.CRITICAL) {
            sendCriticalAlert(result);
        }
    }
    
    /**
     * TODO: 学生实现 - 发送严重问题告警
     */
    private void sendCriticalAlert(ConsistencyCheckResult result) {
        log.error("发现严重数据不一致问题：{}", result);
        // TODO: 学生实现发送邮件、短信或其他形式的告警
    }
    
    /**
     * 转换遗留系统状态码为字符串
     */
    private String convertLegacyStatusToString(Integer status) {
        return switch (status) {
            case 1 -> "PENDING";
            case 2 -> "PAID";
            case 3 -> "SHIPPED";
            case 4 -> "COMPLETED";
            case 5 -> "CANCELLED";
            case 6 -> "REFUNDED";
            default -> "UNKNOWN";
        };
    }
    
    // ============================================
    // 配置类和结果类
    // ============================================
    
    /**
     * 一致性检查配置
     */
    public static class ConsistencyConfig {
        public boolean enableScheduledCheck = true;
        public int checkIntervalHours = 1;
        public int maxCheckBatchSize = 100;
        public boolean autoRepair = false;
        public boolean sendAlerts = true;
    }
    
    /**
     * 一致性检查结果
     */
    public static class ConsistencyCheckResult {
        
        public enum Severity {
            LOW, MEDIUM, HIGH, CRITICAL
        }
        
        private final String orderId;
        private boolean consistent;
        private Severity severity = Severity.LOW;
        private List<String> issues = new ArrayList<>();
        private List<String> notes = new ArrayList<>();
        private String suggestedAction;
        private Exception exception;
        private LocalDateTime checkTime = LocalDateTime.now();
        
        public ConsistencyCheckResult(String orderId) {
            this.orderId = orderId;
        }
        
        public static ConsistencyCheckResult consistent(String orderId) {
            ConsistencyCheckResult result = new ConsistencyCheckResult(orderId);
            result.consistent = true;
            return result;
        }
        
        public static ConsistencyCheckResult inconsistent(String orderId) {
            ConsistencyCheckResult result = new ConsistencyCheckResult(orderId);
            result.consistent = false;
            return result;
        }
        
        public static ConsistencyCheckResult failed(String orderId) {
            ConsistencyCheckResult result = new ConsistencyCheckResult(orderId);
            result.consistent = false;
            result.severity = Severity.CRITICAL;
            return result;
        }
        
        public void addIssue(String issue) {
            this.issues.add(issue);
        }
        
        public void addNote(String note) {
            this.notes.add(note);
        }
        
        // Getters and setters
        public String getOrderId() { return orderId; }
        public boolean isConsistent() { return consistent; }
        public void setConsistent(boolean consistent) { this.consistent = consistent; }
        public Severity getSeverity() { return severity; }
        public void setSeverity(Severity severity) { this.severity = severity; }
        public List<String> getIssues() { return issues; }
        public String getSuggestedAction() { return suggestedAction; }
        public void setSuggestedAction(String suggestedAction) { this.suggestedAction = suggestedAction; }
        public void setException(Exception exception) { this.exception = exception; }
        
        @Override
        public String toString() {
            return String.format("ConsistencyCheckResult{orderId='%s', consistent=%s, severity=%s, issues=%s}",
                orderId, consistent, severity, issues);
        }
    }
}