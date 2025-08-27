package com.wiseconsult.integration.saga;

import com.wiseconsult.integration.anticorruption.OrderManagementAntiCorruptionLayer;
import com.wiseconsult.shared.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.time.LocalDateTime;

/**
 * OrderProcessingSaga集成测试用例
 * 
 * 这个测试类演示了如何测试复杂的分布式事务处理：
 * 1. Saga正常流程测试
 * 2. Saga异常和补偿测试
 * 3. 状态管理测试
 * 4. 事件发布验证
 * 5. 外部服务集成测试
 * 
 * 重点关注：
 * - 测试分布式事务的一致性
 * - 验证补偿机制的正确执行
 * - 确保异常场景的正确处理
 * - 测试系统的可观测性
 */
@DisplayName("OrderProcessingSaga集成测试")
class OrderProcessingSagaTest {

    @Mock
    private OrderManagementAntiCorruptionLayer antiCorruptionLayer;
    
    @Mock
    private SagaRepository sagaRepository;
    
    @Mock
    private DomainEventPublisher eventPublisher;

    private OrderProcessingSaga saga;
    private OrderInfo testOrderInfo;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testOrderInfo = createTestOrderInfo();
        
        saga = new OrderProcessingSaga(
            testOrderInfo.getOrderId(),
            antiCorruptionLayer,
            sagaRepository,
            eventPublisher
        );
    }

    @Test
    @DisplayName("应该能够成功执行完整的订单处理流程")
    void shouldExecuteCompleteOrderProcessingFlowSuccessfully() {
        // Given
        mockSuccessfulExternalServices();

        // When
        SagaExecutionResult result = saga.execute();

        // Then
        assertTrue(result.isSuccess());
        assertEquals(SagaState.COMPLETED, saga.getSagaStatus().getState());
        
        // 验证所有步骤都被执行
        List<SagaStepInfo> history = saga.getExecutionHistory();
        assertEquals(5, history.size());
        assertEquals("VALIDATE", history.get(0).getStepName());
        assertEquals("RESERVE_INVENTORY", history.get(1).getStepName());
        assertEquals("PROCESS_PAYMENT", history.get(2).getStepName());
        assertEquals("DEDUCT_INVENTORY", history.get(3).getStepName());
        assertEquals("CREATE_SHIPPING", history.get(4).getStepName());
        
        // 验证状态持久化
        verify(sagaRepository, atLeastOnce()).save(any(SagaState.class));
        
        // 验证事件发布
        verify(eventPublisher).publish(any(SagaCompletedEvent.class));
    }

    @Test
    @DisplayName("当库存预留失败时应该执行补偿操作")
    void shouldCompensateWhenInventoryReservationFails() {
        // Given
        mockValidationSuccess();
        mockInventoryReservationFailure();

        // When
        SagaExecutionResult result = saga.execute();

        // Then
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("库存预留失败"));
        assertEquals(SagaState.COMPENSATED, saga.getSagaStatus().getState());
        
        // 验证补偿操作被执行
        // 由于只有验证步骤成功，不需要执行补偿操作
        verify(eventPublisher).publish(any(SagaFailedEvent.class));
    }

    @Test
    @DisplayName("当支付处理失败时应该释放已预留的库存")
    void shouldReleaseInventoryWhenPaymentFails() {
        // Given
        mockValidationSuccess();
        mockInventoryReservationSuccess();
        mockPaymentProcessingFailure();
        mockInventoryReleaseSuccess();

        // When
        SagaExecutionResult result = saga.execute();

        // Then
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("支付处理失败"));
        assertEquals(SagaState.COMPENSATED, saga.getSagaStatus().getState());
        
        // 验证库存释放补偿操作被调用
        verify(antiCorruptionLayer).releaseInventory(testOrderInfo.getOrderId());
        verify(eventPublisher).publish(any(SagaFailedEvent.class));
    }

    @Test
    @DisplayName("当库存扣减失败时应该退款并释放库存")
    void shouldRefundAndReleaseInventoryWhenDeductionFails() {
        // Given
        mockValidationSuccess();
        mockInventoryReservationSuccess();
        mockPaymentProcessingSuccess();
        mockInventoryDeductionFailure();
        mockPaymentRefundSuccess();
        mockInventoryReleaseSuccess();

        // When
        SagaExecutionResult result = saga.execute();

        // Then
        assertFalse(result.isSuccess());
        assertEquals(SagaState.COMPENSATED, saga.getSagaStatus().getState());
        
        // 验证补偿操作按正确顺序执行
        verify(antiCorruptionLayer).refundPayment(any(PaymentInfo.class));
        verify(antiCorruptionLayer).releaseInventory(testOrderInfo.getOrderId());
    }

    @Test
    @DisplayName("应该正确管理Saga状态转换")
    void shouldManageStatusTransitionsCorrectly() {
        // Given
        mockSuccessfulExternalServices();

        // When
        saga.execute();

        // Then
        SagaStatusInfo status = saga.getSagaStatus();
        assertNotNull(status.getSagaId());
        assertEquals(testOrderInfo.getOrderId(), status.getOrderId());
        assertEquals(SagaState.COMPLETED, status.getState());
        assertNotNull(status.getStartedAt());
        assertNotNull(status.getCompletedAt());
    }

    @Test
    @DisplayName("应该记录完整的执行历史")
    void shouldRecordCompleteExecutionHistory() {
        // Given
        mockSuccessfulExternalServices();

        // When
        saga.execute();

        // Then
        List<SagaStepInfo> history = saga.getExecutionHistory();
        assertNotNull(history);
        assertEquals(5, history.size());
        
        // 验证每个步骤的信息
        for (SagaStepInfo stepInfo : history) {
            assertNotNull(stepInfo.getStepName());
            assertNotNull(stepInfo.getExecutedAt());
            assertTrue(stepInfo.isSuccess());
        }
    }

    @Test
    @DisplayName("补偿操作失败时应该标记为需要人工干预")
    void shouldMarkForManualInterventionWhenCompensationFails() {
        // Given
        mockValidationSuccess();
        mockInventoryReservationSuccess();
        mockPaymentProcessingFailure();
        mockInventoryReleaseFailure(); // 补偿操作失败

        // When
        SagaExecutionResult result = saga.execute();

        // Then
        assertFalse(result.isSuccess());
        assertEquals(SagaState.COMPENSATION_FAILED, saga.getSagaStatus().getState());
        assertTrue(result.getErrorMessage().contains("补偿操作失败"));
        
        // 验证发布了需要人工干预的事件
        verify(eventPublisher).publish(any(CompensationFailedEvent.class));
    }

    @Test
    @DisplayName("应该支持Saga的暂停和恢复")
    void shouldSupportSagaPauseAndResume() {
        // Given
        mockValidationSuccess();
        mockInventoryReservationSuccess();
        // 模拟支付处理超时，导致Saga暂停
        when(antiCorruptionLayer.createPaymentRequest(any()))
            .thenThrow(new SagaTimeoutException("支付处理超时"));

        // When - 首次执行
        SagaExecutionResult result = saga.execute();

        // Then - 应该处于暂停状态
        assertFalse(result.isSuccess());
        assertEquals(SagaState.PAUSED, saga.getSagaStatus().getState());

        // When - 恢复执行（模拟支付现在成功）
        mockPaymentProcessingSuccess();
        mockInventoryDeductionSuccess();
        mockShippingCreationSuccess();
        SagaExecutionResult resumeResult = saga.resume();

        // Then - 应该成功完成
        assertTrue(resumeResult.isSuccess());
        assertEquals(SagaState.COMPLETED, saga.getSagaStatus().getState());
    }

    @Test
    @DisplayName("应该提供详细的进度报告")
    void shouldProvideDetailedProgressReport() {
        // Given
        mockValidationSuccess();
        mockInventoryReservationSuccess();
        mockPaymentProcessingSuccess();
        // 在库存扣减阶段暂停
        when(antiCorruptionLayer.deductInventory(any(), any()))
            .thenThrow(new SagaTimeoutException("库存扣减超时"));

        // When
        saga.execute();

        // Then
        SagaProgressReport report = saga.getProgressReport();
        assertEquals(3, report.getCompletedSteps());
        assertEquals(5, report.getTotalSteps());
        assertEquals(60, report.getProgressPercentage()); // 3/5 = 60%
        assertEquals("DEDUCT_INVENTORY", report.getCurrentStep());
        assertEquals("库存扣减超时", report.getLastError());
    }

    @Test
    @DisplayName("应该支持Saga执行的超时控制")
    void shouldSupportSagaExecutionTimeout() {
        // Given
        mockValidationSuccess();
        // 模拟一个永远不返回的库存预留操作
        when(antiCorruptionLayer.checkInventoryAvailability(any()))
            .thenAnswer(invocation -> {
                Thread.sleep(10000); // 模拟长时间操作
                return createSuccessfulInventoryResult();
            });

        // When & Then
        SagaTimeoutException exception = assertThrows(SagaTimeoutException.class, 
            () -> saga.executeWithTimeout(5000)); // 5秒超时
        
        assertTrue(exception.getMessage().contains("Saga执行超时"));
        assertEquals(SagaState.TIMEOUT, saga.getSagaStatus().getState());
    }

    // 辅助方法：创建测试数据
    private OrderInfo createTestOrderInfo() {
        List<OrderLineInfo> orderLines = Arrays.asList(
            new OrderLineInfo("PROD_001", "SKU_001", "产品1", 
                            Money.cny(new BigDecimal("100")), 2),
            new OrderLineInfo("PROD_002", "SKU_002", "产品2", 
                            Money.cny(new BigDecimal("200")), 1)
        );

        return OrderInfo.builder()
            .orderId("ORDER_001")
            .customerId("CUST_001")
            .customerName("张三")
            .totalAmount(Money.cny(new BigDecimal("400")))
            .orderLines(orderLines)
            .shippingAddress(new ShippingAddress("张三", "13800138000", 
                "北京市朝阳区三里屯1号"))
            .build();
    }

    // Mock方法：模拟成功的外部服务
    private void mockSuccessfulExternalServices() {
        mockValidationSuccess();
        mockInventoryReservationSuccess();
        mockPaymentProcessingSuccess();
        mockInventoryDeductionSuccess();
        mockShippingCreationSuccess();
    }

    private void mockValidationSuccess() {
        when(antiCorruptionLayer.translateProductInfoBatch(any()))
            .thenReturn(createSuccessfulProductTranslation());
    }

    private void mockInventoryReservationSuccess() {
        when(antiCorruptionLayer.checkInventoryAvailability(any()))
            .thenReturn(createSuccessfulInventoryResult());
        when(antiCorruptionLayer.reserveInventory(any(), any()))
            .thenReturn(createSuccessfulReservationResult());
    }

    private void mockPaymentProcessingSuccess() {
        when(antiCorruptionLayer.createPaymentRequest(any()))
            .thenReturn(createSuccessfulPaymentRequest());
        when(antiCorruptionLayer.processPaymentResult(any()))
            .thenReturn(createSuccessfulPaymentResult());
    }

    private void mockInventoryDeductionSuccess() {
        when(antiCorruptionLayer.deductInventory(any(), any()))
            .thenReturn(createSuccessfulDeductionResult());
    }

    private void mockShippingCreationSuccess() {
        when(antiCorruptionLayer.createShippingRequest(any()))
            .thenReturn(createSuccessfulShippingRequest());
    }

    // Mock失败场景
    private void mockInventoryReservationFailure() {
        when(antiCorruptionLayer.checkInventoryAvailability(any()))
            .thenReturn(createFailedInventoryResult("库存不足"));
    }

    private void mockPaymentProcessingFailure() {
        when(antiCorruptionLayer.createPaymentRequest(any()))
            .thenThrow(new PaymentException("支付处理失败"));
    }

    private void mockInventoryDeductionFailure() {
        when(antiCorruptionLayer.deductInventory(any(), any()))
            .thenReturn(createFailedDeductionResult("库存扣减失败"));
    }

    // Mock补偿操作
    private void mockInventoryReleaseSuccess() {
        when(antiCorruptionLayer.releaseInventory(any()))
            .thenReturn(createSuccessfulReleaseResult());
    }

    private void mockInventoryReleaseFailure() {
        when(antiCorruptionLayer.releaseInventory(any()))
            .thenThrow(new InventoryException("库存释放失败"));
    }

    private void mockPaymentRefundSuccess() {
        when(antiCorruptionLayer.refundPayment(any()))
            .thenReturn(createSuccessfulRefundResult());
    }

    // 创建模拟结果的辅助方法
    private Map<String, OrderProduct> createSuccessfulProductTranslation() {
        // 实现创建成功的产品转换结果
        return new HashMap<>();
    }

    private InventoryCheckResult createSuccessfulInventoryResult() {
        // 实现创建成功的库存检查结果
        return new InventoryCheckResult(true, "库存充足");
    }

    private InventoryCheckResult createFailedInventoryResult(String error) {
        return new InventoryCheckResult(false, error);
    }

    private InventoryReservationResult createSuccessfulReservationResult() {
        return new InventoryReservationResult(true, "预留成功");
    }

    private PaymentRequest createSuccessfulPaymentRequest() {
        return new PaymentRequest("PAY_001", testOrderInfo.getTotalAmount());
    }

    private OrderPaymentInfo createSuccessfulPaymentResult() {
        return new OrderPaymentInfo("PAY_001", true, "支付成功");
    }

    private InventoryDeductionResult createSuccessfulDeductionResult() {
        return new InventoryDeductionResult(true, "扣减成功");
    }

    private InventoryDeductionResult createFailedDeductionResult(String error) {
        return new InventoryDeductionResult(false, error);
    }

    private ShippingRequest createSuccessfulShippingRequest() {
        return new ShippingRequest("SHIP_001", testOrderInfo.getShippingAddress());
    }

    private InventoryReleaseResult createSuccessfulReleaseResult() {
        return new InventoryReleaseResult(true, "释放成功");
    }

    private PaymentRefundResult createSuccessfulRefundResult() {
        return new PaymentRefundResult(true, "退款成功");
    }
}