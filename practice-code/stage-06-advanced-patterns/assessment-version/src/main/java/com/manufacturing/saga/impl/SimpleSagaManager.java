package com.manufacturing.saga.impl;

import com.manufacturing.saga.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;

/**
 * 简单Saga管理器实现
 * 
 * TODO: 学生需要完成的实现内容：
 * 1. 完善Saga状态机管理
 * 2. 实现Saga步骤的编排和执行
 * 3. 完善补偿机制的实现
 * 4. 实现Saga的持久化存储
 * 5. 完善超时和异常处理机制
 * 
 * Saga模式核心概念：
 * - 长事务分解：将长时间运行的事务分解为多个步骤
 * - 补偿机制：每个步骤都有对应的补偿操作
 * - 最终一致性：通过补偿确保系统最终达到一致状态
 * - 状态管理：精确跟踪Saga的执行状态和进度
 */
@Service
@Transactional
public class SimpleSagaManager implements SagaManager {
    
    private static final Logger log = LoggerFactory.getLogger(SimpleSagaManager.class);
    
    // Saga实例存储（生产环境应使用持久化存储）
    private final Map<SagaId, SagaInstance<?>> sagaInstances = new ConcurrentHashMap<>();
    
    // Saga定义注册表
    private final Map<String, SagaDefinition<?>> sagaDefinitions = new ConcurrentHashMap<>();
    
    // Saga监听器列表
    private final List<SagaListener> listeners = new ArrayList<>();
    
    // 定时任务执行器（用于超时处理）
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    
    // Saga统计信息
    private final SagaManagerStats stats = new SagaManagerStats();
    
    /**
     * TODO: 学生实现 - 启动Saga流程
     * 
     * 实现要点：
     * 1. 验证Saga定义的有效性
     * 2. 创建Saga实例并初始化状态
     * 3. 执行第一个步骤
     * 4. 设置超时监控
     * 5. 通知监听器
     */
    @Override
    public <T extends SagaData> SagaInstance<T> startSaga(SagaDefinition<T> sagaDefinition, T initialData) {
        log.info("启动Saga：{}", sagaDefinition.getSagaType());
        
        try {
            // TODO: 学生实现 - 验证Saga定义
            ValidationResult validation = sagaDefinition.validate();
            if (!validation.isValid()) {
                throw new SagaValidationException("Saga定义无效：" + validation.getErrors());
            }
            
            // TODO: 学生实现 - 创建Saga实例
            SagaId sagaId = SagaId.generate();
            SagaInstance<T> sagaInstance = new SagaInstance<>(
                sagaId,
                sagaDefinition.getSagaType(),
                sagaDefinition.getVersion(),
                initialData,
                LocalDateTime.now()
            );
            
            // TODO: 学生实现 - 设置初始状态
            sagaInstance.setStatus(SagaStatus.RUNNING);
            sagaInstance.setCurrentStep(sagaDefinition.getFirstStep());
            
            // TODO: 学生实现 - 存储Saga实例
            sagaInstances.put(sagaId, sagaInstance);
            
            // TODO: 学生实现 - 设置超时监控
            setupTimeoutMonitoring(sagaInstance, sagaDefinition);
            
            // TODO: 学生实现 - 通知监听器
            notifyListeners(listener -> listener.onSagaStarted(sagaInstance));
            
            // TODO: 学生实现 - 执行第一个步骤
            executeNextStep(sagaInstance, sagaDefinition);
            
            // 更新统计信息
            stats.incrementStartedSagas();
            
            log.info("Saga启动成功，ID：{}", sagaId);
            return sagaInstance;
            
        } catch (Exception e) {
            log.error("启动Saga失败：" + sagaDefinition.getSagaType(), e);
            stats.incrementFailedSagas();
            throw new SagaExecutionException("Saga启动失败", e);
        }
    }
    
    /**
     * TODO: 学生实现 - 异步启动Saga
     */
    @Override
    public <T extends SagaData> CompletableFuture<SagaInstance<T>> startSagaAsync(
            SagaDefinition<T> sagaDefinition, T initialData) {
        
        return CompletableFuture.supplyAsync(() -> startSaga(sagaDefinition, initialData));
    }
    
    /**
     * TODO: 学生实现 - 继续执行Saga
     * 
     * 实现要点：
     * 1. 验证步骤执行结果
     * 2. 更新Saga状态
     * 3. 决定下一步操作（继续、完成或补偿）
     * 4. 处理步骤间的数据传递
     */
    @Override
    public void continueExecution(SagaId sagaId, StepResult stepResult) {
        log.debug("继续执行Saga：{}，步骤结果：{}", sagaId, stepResult.isSuccess());
        
        try {
            // TODO: 学生实现 - 获取Saga实例
            SagaInstance<?> sagaInstance = getSagaInstance(sagaId);
            if (sagaInstance == null) {
                throw new SagaNotFoundException("Saga不存在：" + sagaId);
            }
            
            // TODO: 学生实现 - 获取Saga定义
            SagaDefinition<?> sagaDefinition = getSagaDefinition(sagaInstance.getSagaType());
            
            // TODO: 学生实现 - 处理步骤结果
            handleStepResult(sagaInstance, sagaDefinition, stepResult);
            
        } catch (Exception e) {
            log.error("继续执行Saga失败：" + sagaId, e);
            throw new SagaExecutionException("Saga执行失败", e);
        }
    }
    
    /**
     * TODO: 学生实现 - 暂停Saga执行
     */
    @Override
    public void pauseSaga(SagaId sagaId, String reason) {
        log.info("暂停Saga：{}，原因：{}", sagaId, reason);
        
        SagaInstance<?> sagaInstance = getSagaInstance(sagaId);
        if (sagaInstance != null) {
            sagaInstance.setStatus(SagaStatus.PAUSED);
            sagaInstance.setPauseReason(reason);
            sagaInstance.setPausedAt(LocalDateTime.now());
            
            // 通知监听器
            notifyListeners(listener -> listener.onSagaPaused(sagaInstance, reason));
            
            log.info("Saga暂停成功：{}", sagaId);
        }
    }
    
    /**
     * TODO: 学生实现 - 恢复Saga执行
     */
    @Override
    public void resumeSaga(SagaId sagaId) {
        log.info("恢复Saga执行：{}", sagaId);
        
        try {
            SagaInstance<?> sagaInstance = getSagaInstance(sagaId);
            if (sagaInstance != null && sagaInstance.getStatus() == SagaStatus.PAUSED) {
                
                sagaInstance.setStatus(SagaStatus.RUNNING);
                sagaInstance.setPauseReason(null);
                sagaInstance.setPausedAt(null);
                sagaInstance.setResumedAt(LocalDateTime.now());
                
                // TODO: 学生实现 - 继续执行当前步骤
                SagaDefinition<?> sagaDefinition = getSagaDefinition(sagaInstance.getSagaType());
                executeCurrentStep(sagaInstance, sagaDefinition);
                
                // 通知监听器
                notifyListeners(listener -> listener.onSagaResumed(sagaInstance));
                
                log.info("Saga恢复执行成功：{}", sagaId);
            }
            
        } catch (Exception e) {
            log.error("恢复Saga执行失败：" + sagaId, e);
            throw new SagaExecutionException("Saga恢复失败", e);
        }
    }
    
    /**
     * TODO: 学生实现 - 取消Saga执行
     * 
     * 实现要点：
     * 1. 停止当前步骤的执行
     * 2. 执行已完成步骤的补偿操作
     * 3. 更新Saga状态为已取消
     * 4. 清理相关资源
     */
    @Override
    public void cancelSaga(SagaId sagaId, String reason) {
        log.info("取消Saga：{}，原因：{}", sagaId, reason);
        
        try {
            SagaInstance<?> sagaInstance = getSagaInstance(sagaId);
            if (sagaInstance != null) {
                
                // TODO: 学生实现 - 设置取消状态
                sagaInstance.setStatus(SagaStatus.CANCELLING);
                sagaInstance.setCancellationReason(reason);
                
                // TODO: 学生实现 - 执行补偿操作
                SagaDefinition<?> sagaDefinition = getSagaDefinition(sagaInstance.getSagaType());
                executeCompensation(sagaInstance, sagaDefinition);
                
                // TODO: 学生实现 - 更新最终状态
                sagaInstance.setStatus(SagaStatus.CANCELLED);
                sagaInstance.setEndedAt(LocalDateTime.now());
                
                // 通知监听器
                notifyListeners(listener -> listener.onSagaCancelled(sagaInstance, reason));
                
                // 更新统计信息
                stats.incrementCancelledSagas();
                
                log.info("Saga取消成功：{}", sagaId);
            }
            
        } catch (Exception e) {
            log.error("取消Saga失败：" + sagaId, e);
            throw new SagaExecutionException("Saga取消失败", e);
        }
    }
    
    /**
     * TODO: 学生实现 - 强制完成Saga
     */
    @Override
    public void completeSaga(SagaId sagaId, String reason) {
        log.info("强制完成Saga：{}，原因：{}", sagaId, reason);
        
        SagaInstance<?> sagaInstance = getSagaInstance(sagaId);
        if (sagaInstance != null) {
            sagaInstance.setStatus(SagaStatus.COMPLETED);
            sagaInstance.setCompletionReason(reason);
            sagaInstance.setEndedAt(LocalDateTime.now());
            
            // 通知监听器
            notifyListeners(listener -> listener.onSagaCompleted(sagaInstance));
            
            // 更新统计信息
            stats.incrementCompletedSagas();
            
            log.info("Saga强制完成：{}", sagaId);
        }
    }
    
    /**
     * TODO: 学生实现 - 获取Saga实例
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T extends SagaData> Optional<SagaInstance<T>> getSaga(SagaId sagaId) {
        SagaInstance<?> instance = sagaInstances.get(sagaId);
        return Optional.ofNullable((SagaInstance<T>) instance);
    }
    
    /**
     * TODO: 学生实现 - 获取Saga状态
     */
    @Override
    public SagaStatus getSagaStatus(SagaId sagaId) {
        SagaInstance<?> instance = sagaInstances.get(sagaId);
        return instance != null ? instance.getStatus() : null;
    }
    
    /**
     * TODO: 学生实现 - 检查Saga是否存在
     */
    @Override
    public boolean sagaExists(SagaId sagaId) {
        return sagaInstances.containsKey(sagaId);
    }
    
    /**
     * TODO: 学生实现 - 设置Saga超时时间
     */
    @Override
    public void setSagaTimeout(SagaId sagaId, Duration timeout) {
        SagaInstance<?> sagaInstance = getSagaInstance(sagaId);
        if (sagaInstance != null) {
            sagaInstance.setTimeout(timeout);
            
            // TODO: 学生实现 - 重新设置超时监控
            scheduler.schedule(() -> handleSagaTimeout(sagaId), 
                timeout.toMillis(), TimeUnit.MILLISECONDS);
            
            log.info("设置Saga超时：{}，超时时间：{}秒", sagaId, timeout.getSeconds());
        }
    }
    
    /**
     * TODO: 学生实现 - 处理Saga超时
     */
    @Override
    public void handleSagaTimeout(SagaId sagaId) {
        log.warn("Saga超时：{}", sagaId);
        
        SagaInstance<?> sagaInstance = getSagaInstance(sagaId);
        if (sagaInstance != null && sagaInstance.getStatus() == SagaStatus.RUNNING) {
            
            sagaInstance.setStatus(SagaStatus.TIMEOUT);
            sagaInstance.setEndedAt(LocalDateTime.now());
            
            // TODO: 学生实现 - 执行超时处理逻辑
            // 可以选择补偿或者重试
            SagaDefinition<?> sagaDefinition = getSagaDefinition(sagaInstance.getSagaType());
            executeCompensation(sagaInstance, sagaDefinition);
            
            // 通知监听器
            notifyListeners(listener -> listener.onSagaTimeout(sagaInstance));
            
            // 更新统计信息
            stats.incrementTimeoutSagas();
        }
    }
    
    /**
     * TODO: 学生实现 - 获取统计信息
     */
    @Override
    public SagaManagerStats getStats() {
        return stats.copy();
    }
    
    /**
     * TODO: 学生实现 - 注册监听器
     */
    @Override
    public void registerListener(SagaListener listener) {
        listeners.add(listener);
        log.info("注册Saga监听器：{}", listener.getClass().getSimpleName());
    }
    
    /**
     * TODO: 学生实现 - 注销监听器
     */
    @Override
    public void unregisterListener(SagaListener listener) {
        listeners.remove(listener);
        log.info("注销Saga监听器：{}", listener.getClass().getSimpleName());
    }
    
    // ============================================
    // 管理方法
    // ============================================
    
    /**
     * TODO: 学生实现 - 注册Saga定义
     */
    public <T extends SagaData> void registerSagaDefinition(SagaDefinition<T> sagaDefinition) {
        sagaDefinitions.put(sagaDefinition.getSagaType(), sagaDefinition);
        log.info("注册Saga定义：{}", sagaDefinition.getSagaType());
    }
    
    /**
     * TODO: 学生实现 - 获取所有活跃的Saga
     */
    public List<SagaInstance<?>> getActiveSagas() {
        return sagaInstances.values().stream()
            .filter(saga -> saga.getStatus() == SagaStatus.RUNNING || saga.getStatus() == SagaStatus.PAUSED)
            .toList();
    }
    
    /**
     * TODO: 学生实现 - 清理已完成的Saga
     */
    public void cleanupCompletedSagas() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(7); // 保留7天
        
        sagaInstances.entrySet().removeIf(entry -> {
            SagaInstance<?> saga = entry.getValue();
            return (saga.getStatus() == SagaStatus.COMPLETED || 
                    saga.getStatus() == SagaStatus.CANCELLED ||
                    saga.getStatus() == SagaStatus.FAILED) &&
                   saga.getEndedAt() != null &&
                   saga.getEndedAt().isBefore(cutoffTime);
        });
        
        log.info("清理已完成的Saga实例");
    }
    
    // ============================================
    // 私有辅助方法
    // ============================================
    
    /**
     * TODO: 学生实现 - 获取Saga实例
     */
    private SagaInstance<?> getSagaInstance(SagaId sagaId) {
        return sagaInstances.get(sagaId);
    }
    
    /**
     * TODO: 学生实现 - 获取Saga定义
     */
    @SuppressWarnings("unchecked")
    private <T extends SagaData> SagaDefinition<T> getSagaDefinition(String sagaType) {
        return (SagaDefinition<T>) sagaDefinitions.get(sagaType);
    }
    
    /**
     * TODO: 学生实现 - 执行下一个步骤
     */
    private <T extends SagaData> void executeNextStep(SagaInstance<T> sagaInstance, SagaDefinition<T> sagaDefinition) {
        try {
            SagaStep<T> currentStep = sagaInstance.getCurrentStep();
            if (currentStep != null) {
                
                log.debug("执行Saga步骤：{}，步骤：{}", sagaInstance.getSagaId(), currentStep.getName());
                
                // TODO: 学生实现 - 异步执行步骤
                CompletableFuture.supplyAsync(() -> {
                    try {
                        return currentStep.execute(sagaInstance.getSagaData());
                    } catch (Exception e) {
                        log.error("步骤执行失败：" + currentStep.getName(), e);
                        return StepResult.failure(e.getMessage());
                    }
                }).thenAccept(result -> {
                    // 处理步骤执行结果
                    handleStepResult(sagaInstance, sagaDefinition, result);
                });
            }
            
        } catch (Exception e) {
            log.error("执行下一步失败", e);
            handleSagaFailure(sagaInstance, sagaDefinition, e);
        }
    }
    
    /**
     * TODO: 学生实现 - 执行当前步骤
     */
    private <T extends SagaData> void executeCurrentStep(SagaInstance<T> sagaInstance, SagaDefinition<T> sagaDefinition) {
        executeNextStep(sagaInstance, sagaDefinition);
    }
    
    /**
     * TODO: 学生实现 - 处理步骤结果
     */
    @SuppressWarnings("unchecked")
    private <T extends SagaData> void handleStepResult(SagaInstance<?> sagaInstance, 
                                                       SagaDefinition<?> sagaDefinition, 
                                                       StepResult stepResult) {
        try {
            SagaInstance<T> typedInstance = (SagaInstance<T>) sagaInstance;
            SagaDefinition<T> typedDefinition = (SagaDefinition<T>) sagaDefinition;
            
            if (stepResult.isSuccess()) {
                // TODO: 学生实现 - 步骤成功处理
                handleStepSuccess(typedInstance, typedDefinition, stepResult);
            } else {
                // TODO: 学生实现 - 步骤失败处理
                handleStepFailure(typedInstance, typedDefinition, stepResult);
            }
            
        } catch (Exception e) {
            log.error("处理步骤结果失败", e);
            handleSagaFailure(sagaInstance, sagaDefinition, e);
        }
    }
    
    /**
     * TODO: 学生实现 - 处理步骤成功
     */
    private <T extends SagaData> void handleStepSuccess(SagaInstance<T> sagaInstance, 
                                                        SagaDefinition<T> sagaDefinition, 
                                                        StepResult stepResult) {
        // 记录已完成的步骤
        sagaInstance.addCompletedStep(sagaInstance.getCurrentStep(), stepResult);
        
        // 获取下一个步骤
        SagaStep<T> nextStep = sagaDefinition.getNextStep(sagaInstance.getCurrentStep(), sagaInstance.getSagaData());
        
        if (nextStep != null) {
            // 继续执行下一个步骤
            sagaInstance.setCurrentStep(nextStep);
            executeNextStep(sagaInstance, sagaDefinition);
        } else {
            // Saga完成
            sagaInstance.setStatus(SagaStatus.COMPLETED);
            sagaInstance.setEndedAt(LocalDateTime.now());
            
            // 通知监听器
            notifyListeners(listener -> listener.onSagaCompleted(sagaInstance));
            
            // 更新统计信息
            stats.incrementCompletedSagas();
            
            log.info("Saga执行完成：{}", sagaInstance.getSagaId());
        }
    }
    
    /**
     * TODO: 学生实现 - 处理步骤失败
     */
    private <T extends SagaData> void handleStepFailure(SagaInstance<T> sagaInstance, 
                                                        SagaDefinition<T> sagaDefinition, 
                                                        StepResult stepResult) {
        log.warn("Saga步骤失败：{}，步骤：{}，错误：{}", 
            sagaInstance.getSagaId(), sagaInstance.getCurrentStep().getName(), stepResult.getErrorMessage());
        
        // TODO: 学生实现 - 检查是否可以重试
        if (shouldRetryStep(sagaInstance, sagaDefinition, stepResult)) {
            retryCurrentStep(sagaInstance, sagaDefinition);
            return;
        }
        
        // TODO: 学生实现 - 执行补偿
        sagaInstance.setStatus(SagaStatus.COMPENSATING);
        executeCompensation(sagaInstance, sagaDefinition);
    }
    
    /**
     * TODO: 学生实现 - 执行补偿操作
     */
    private <T extends SagaData> void executeCompensation(SagaInstance<T> sagaInstance, SagaDefinition<T> sagaDefinition) {
        log.info("开始执行Saga补偿：{}", sagaInstance.getSagaId());
        
        try {
            // TODO: 学生实现 - 获取需要补偿的步骤
            List<SagaStep<T>> compensationSteps = sagaDefinition.getCompensationSteps(
                sagaInstance.getCurrentStep(), sagaInstance.getSagaData());
            
            // TODO: 学生实现 - 按逆序执行补偿
            for (int i = compensationSteps.size() - 1; i >= 0; i--) {
                SagaStep<T> compensationStep = compensationSteps.get(i);
                
                try {
                    StepResult result = compensationStep.compensate(sagaInstance.getSagaData());
                    if (!result.isSuccess()) {
                        log.error("补偿步骤失败：{}，步骤：{}", sagaInstance.getSagaId(), compensationStep.getName());
                        // TODO: 学生实现 - 补偿失败处理
                    }
                } catch (Exception e) {
                    log.error("补偿步骤异常：" + compensationStep.getName(), e);
                }
            }
            
            // 设置最终状态
            sagaInstance.setStatus(SagaStatus.COMPENSATED);
            sagaInstance.setEndedAt(LocalDateTime.now());
            
            // 通知监听器
            notifyListeners(listener -> listener.onSagaCompensated(sagaInstance));
            
            log.info("Saga补偿完成：{}", sagaInstance.getSagaId());
            
        } catch (Exception e) {
            log.error("执行补偿失败：" + sagaInstance.getSagaId(), e);
            handleSagaFailure(sagaInstance, sagaDefinition, e);
        }
    }
    
    /**
     * TODO: 学生实现 - 处理Saga失败
     */
    private void handleSagaFailure(SagaInstance<?> sagaInstance, SagaDefinition<?> sagaDefinition, Exception e) {
        sagaInstance.setStatus(SagaStatus.FAILED);
        sagaInstance.setEndedAt(LocalDateTime.now());
        sagaInstance.setFailureReason(e.getMessage());
        
        // 通知监听器
        notifyListeners(listener -> listener.onSagaFailed(sagaInstance, e));
        
        // 更新统计信息
        stats.incrementFailedSagas();
        
        log.error("Saga执行失败：{}", sagaInstance.getSagaId());
    }
    
    /**
     * TODO: 学生实现 - 判断是否应该重试步骤
     */
    private <T extends SagaData> boolean shouldRetryStep(SagaInstance<T> sagaInstance, 
                                                         SagaDefinition<T> sagaDefinition, 
                                                         StepResult stepResult) {
        // TODO: 学生实现重试策略
        // 例如：基于错误类型、重试次数、时间间隔等
        return false;
    }
    
    /**
     * TODO: 学生实现 - 重试当前步骤
     */
    private <T extends SagaData> void retryCurrentStep(SagaInstance<T> sagaInstance, SagaDefinition<T> sagaDefinition) {
        // TODO: 学生实现重试逻辑
        log.info("重试Saga步骤：{}", sagaInstance.getSagaId());
        executeCurrentStep(sagaInstance, sagaDefinition);
    }
    
    /**
     * TODO: 学生实现 - 设置超时监控
     */
    private <T extends SagaData> void setupTimeoutMonitoring(SagaInstance<T> sagaInstance, SagaDefinition<T> sagaDefinition) {
        Duration timeout = sagaDefinition.getTimeout();
        if (timeout != null && !timeout.isZero()) {
            scheduler.schedule(() -> handleSagaTimeout(sagaInstance.getSagaId()), 
                timeout.toMillis(), TimeUnit.MILLISECONDS);
        }
    }
    
    /**
     * TODO: 学生实现 - 通知监听器
     */
    private void notifyListeners(ListenerAction action) {
        for (SagaListener listener : listeners) {
            try {
                action.execute(listener);
            } catch (Exception e) {
                log.warn("通知Saga监听器失败", e);
            }
        }
    }
    
    /**
     * 监听器动作接口
     */
    @FunctionalInterface
    private interface ListenerAction {
        void execute(SagaListener listener);
    }
    
    /**
     * TODO: 学生实现 - 清理资源和关闭
     */
    public void shutdown() {
        log.info("关闭Saga管理器");
        scheduler.shutdown();
        sagaInstances.clear();
        sagaDefinitions.clear();
        listeners.clear();
    }
}