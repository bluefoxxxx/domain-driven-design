package com.wiseconsult.strangler.facade;

import com.wiseconsult.legacy.dto.CreateOrderRequest;
import com.wiseconsult.legacy.dto.CreateOrderResponse;
import com.wiseconsult.legacy.service.LegacyOrderService;
import com.wiseconsult.legacy.util.Result;
import com.wiseconsult.refactored.application.service.OrderApplicationService;
import com.wiseconsult.strangler.toggle.FeatureToggleService;
import com.wiseconsult.strangler.consistency.DataConsistencyChecker;
import com.wiseconsult.strangler.monitoring.MigrationMetrics;
import com.wiseconsult.strangler.routing.TrafficRouter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;

import java.util.concurrent.CompletableFuture;
import java.time.LocalDateTime;

/**
 * 订单服务门面 - 绞杀者模式的核心组件
 * 
 * TODO: 学生需要完成的实现内容：
 * 1. 完善流量路由决策逻辑
 * 2. 实现新老系统的数据适配
 * 3. 完善异常处理和回退机制
 * 4. 实现数据一致性检查的触发逻辑
 * 
 * 绞杀者模式（Strangler Fig Pattern）设计原理：
 * - 统一门面：对外提供一致的服务接口，隐藏内部的新老系统切换
 * - 流量分配：根据策略（用户、功能、百分比）动态分配流量到新老系统
 * - 渐进迁移：支持逐步迁移，降低风险，支持快速回滚
 * - 监控反馈：实时监控新老系统的表现，支持自动切换和告警
 */
@Service
public class OrderServiceFacade {
    
    private static final Logger log = LoggerFactory.getLogger(OrderServiceFacade.class);
    
    private final LegacyOrderService legacyOrderService;
    private final OrderApplicationService newOrderService;
    private final FeatureToggleService featureToggleService;
    private final DataConsistencyChecker consistencyChecker;
    private final MigrationMetrics migrationMetrics;
    private final TrafficRouter trafficRouter;
    
    public OrderServiceFacade(LegacyOrderService legacyOrderService,
                            OrderApplicationService newOrderService,
                            FeatureToggleService featureToggleService,
                            DataConsistencyChecker consistencyChecker,
                            MigrationMetrics migrationMetrics,
                            TrafficRouter trafficRouter) {
        this.legacyOrderService = legacyOrderService;
        this.newOrderService = newOrderService;
        this.featureToggleService = featureToggleService;
        this.consistencyChecker = consistencyChecker;
        this.migrationMetrics = migrationMetrics;
        this.trafficRouter = trafficRouter;
    }
    
    /**
     * 创建订单 - 绞杀者模式的核心方法
     * 
     * TODO: 学生实现要点
     * 1. 根据流量路由策略决定使用哪个系统
     * 2. 调用对应的系统处理请求
     * 3. 记录指标和监控数据
     * 4. 在异常情况下回退到稳定系统
     */
    @CircuitBreaker(name = "order-service", fallbackMethod = "fallbackCreateOrder")
    @TimeLimiter(name = "order-service")
    public CompletableFuture<Result<CreateOrderResponse>> createOrder(CreateOrderRequest request) {
        
        return CompletableFuture.supplyAsync(() -> {
            String userId = request.getUserId();
            LocalDateTime startTime = LocalDateTime.now();
            
            log.info("绞杀者模式处理创建订单请求，用户ID：{}", userId);
            
            try {
                // TODO: 学生实现 - 使用TrafficRouter决定路由策略
                boolean useNewSystem = trafficRouter.shouldRouteToNewSystem(request);
                
                Result<CreateOrderResponse> result;
                
                if (useNewSystem) {
                    log.info("路由到新系统处理，用户ID：{}", userId);
                    // TODO: 学生实现 - 调用新系统并处理数据适配
                    result = callNewOrderService(request, startTime);
                    migrationMetrics.recordNewSystemCall(userId, result.isSuccess());
                } else {
                    log.info("路由到遗留系统处理，用户ID：{}", userId);
                    result = callLegacyOrderService(request, startTime);
                    migrationMetrics.recordLegacySystemCall(userId, result.isSuccess());
                }
                
                // 记录响应时间指标
                migrationMetrics.recordRequestLatency(
                    useNewSystem ? "new" : "legacy",
                    startTime,
                    LocalDateTime.now()
                );
                
                // TODO: 学生实现 - 异步数据一致性检查
                if (useNewSystem && result.isSuccess()) {
                    scheduleConsistencyCheck(result.getData().getOrderId());
                }
                
                return result;
                
            } catch (Exception e) {
                log.error("绞杀者模式处理失败，用户ID：{}", userId, e);
                migrationMetrics.recordError(userId, e);
                
                // 异常时回退到遗留系统
                return fallbackToLegacySystem(request, startTime);
            }
        });
    }
    
    /**
     * TODO: 学生实现 - 调用新订单服务
     * 
     * 实现要点：
     * 1. 转换请求格式（适配器模式）
     * 2. 调用新系统
     * 3. 转换响应格式
     * 4. 异常处理和日志记录
     */
    private Result<CreateOrderResponse> callNewOrderService(CreateOrderRequest request, LocalDateTime startTime) {
        try {
            // TODO: 学生实现数据适配和服务调用
            log.info("调用新系统处理订单，用户ID：{}", request.getUserId());
            
            // 模拟实现，学生需要完成真实的适配逻辑
            CreateOrderResponse response = new CreateOrderResponse();
            response.setOrderId("NEW-" + System.currentTimeMillis());
            response.setMessage("新系统处理成功");
            
            return Result.success(response);
            
        } catch (Exception e) {
            log.error("新系统处理失败", e);
            migrationMetrics.recordNewSystemCall(request.getUserId(), false);
            
            // 新系统失败时回退到遗留系统
            log.warn("新系统失败，回退到遗留系统处理");
            return callLegacyOrderService(request, startTime);
        }
    }
    
    /**
     * 调用遗留订单服务
     */
    private Result<CreateOrderResponse> callLegacyOrderService(CreateOrderRequest request, LocalDateTime startTime) {
        try {
            Result<CreateOrderResponse> result = legacyOrderService.createOrder(request);
            
            if (result.isSuccess()) {
                log.info("遗留系统处理成功，订单ID：{}", result.getData().getOrderId());
            } else {
                log.warn("遗留系统处理失败：{}", result.getErrorMessage());
                migrationMetrics.recordLegacySystemCall(request.getUserId(), false);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("遗留系统处理失败", e);
            migrationMetrics.recordLegacySystemCall(request.getUserId(), false);
            throw e;
        }
    }
    
    /**
     * 熔断回退方法
     */
    public CompletableFuture<Result<CreateOrderResponse>> fallbackCreateOrder(CreateOrderRequest request, Exception ex) {
        log.warn("触发熔断机制，回退到遗留系统，用户ID：{}，异常：{}", request.getUserId(), ex.getMessage());
        
        return CompletableFuture.supplyAsync(() -> 
            fallbackToLegacySystem(request, LocalDateTime.now())
        );
    }
    
    /**
     * 回退到遗留系统的统一方法
     */
    private Result<CreateOrderResponse> fallbackToLegacySystem(CreateOrderRequest request, LocalDateTime startTime) {
        try {
            migrationMetrics.recordFallback(request.getUserId());
            return legacyOrderService.createOrder(request);
        } catch (Exception e) {
            log.error("回退到遗留系统也失败了！", e);
            migrationMetrics.recordCriticalFailure(request.getUserId());
            return Result.error("系统暂时不可用，请稍后重试");
        }
    }
    
    /**
     * TODO: 学生实现 - 异步数据一致性检查
     */
    private void scheduleConsistencyCheck(String orderId) {
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(5000); // 等待5秒确保数据同步完成
                consistencyChecker.checkOrderConsistency(orderId);
            } catch (Exception e) {
                log.error("数据一致性检查失败，订单ID：{}", orderId, e);
            }
        });
    }
}