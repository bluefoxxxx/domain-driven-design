# Saga模式实现指南

## 📖 Saga模式概述

Saga模式是一种管理分布式事务的设计模式，通过一系列本地事务和补偿操作来确保数据的最终一致性。

### 核心概念
- **长事务编排**：将复杂业务流程分解为多个步骤
- **补偿机制**：为每个步骤定义相应的补偿操作
- **最终一致性**：通过补偿确保数据的最终一致性
- **故障恢复**：支持流程暂停、恢复和重试

## 🎯 实现任务清单

### 1. Saga管理器实现

#### 1.1 核心管理器实现（12分）
```java
// TODO: 实现Saga管理器
// 位置: src/main/java/com/manufacturing/saga/impl/DefaultSagaManager.java

@Service
public class DefaultSagaManager implements SagaManager {
    
    private final SagaRepository sagaRepository;
    private final SagaEventStore sagaEventStore;
    private final CommandBus commandBus;
    private final DomainEventPublisher eventPublisher;
    private final TaskScheduler taskScheduler;
    
    @Override
    public <T extends SagaData> SagaInstance<T> startSaga(SagaDefinition<T> sagaDefinition, T initialData) {
        // TODO: 实现Saga启动逻辑
        // 1. 创建Saga实例
        // 2. 保存初始状态
        // 3. 执行第一个步骤
        // 4. 发布Saga启动事件
        
        try {
            // TODO: 创建Saga实例
            var sagaId = SagaId.generate();
            var sagaInstance = new SagaInstance<>(
                sagaId,
                sagaDefinition.getSagaType(),
                SagaStatus.STARTED,
                initialData,
                Instant.now()
            );
            
            // TODO: 保存Saga实例
            sagaRepository.save(sagaInstance);
            
            // TODO: 获取第一个步骤
            var firstStep = sagaDefinition.getFirstStep();
            
            // TODO: 执行第一个步骤
            executeStep(sagaInstance, firstStep);
            
            // TODO: 发布启动事件
            eventPublisher.publish(new SagaStartedEvent(
                sagaId, sagaDefinition.getSagaType(), initialData));
                
            return sagaInstance;
            
        } catch (Exception e) {
            // TODO: 异常处理和清理
            throw new SagaExecutionException("Saga启动失败", e);
        }
    }
    
    @Override
    public void continueExecution(SagaId sagaId, StepResult stepResult) {
        // TODO: 实现Saga继续执行逻辑
        // 1. 加载Saga实例
        // 2. 更新步骤结果
        // 3. 决定下一步操作（继续/补偿/完成）
        // 4. 执行相应操作
        
        var sagaInstance = getSaga(sagaId)
            .orElseThrow(() -> new SagaNotFoundException(sagaId));
            
        try {
            if (stepResult.isSuccess()) {
                // TODO: 步骤成功，继续下一步
                continueWithNextStep(sagaInstance, stepResult);
            } else {
                // TODO: 步骤失败，开始补偿
                startCompensation(sagaInstance, stepResult);
            }
            
        } catch (Exception e) {
            // TODO: 处理执行异常
            handleExecutionException(sagaInstance, e);
        }
    }
    
    @Override
    public void cancelSaga(SagaId sagaId, String reason) {
        // TODO: 实现Saga取消逻辑
        // 1. 加载Saga实例
        // 2. 标记为取消状态
        // 3. 执行补偿操作
        // 4. 发布取消事件
        throw new UnsupportedOperationException("待实现");
    }
    
    // TODO: 实现步骤执行逻辑
    private <T extends SagaData> void executeStep(SagaInstance<T> sagaInstance, SagaStep<T> step) {
        // TODO: 执行步骤
        // 1. 更新Saga状态
        // 2. 生成步骤命令
        // 3. 发送命令到命令总线
        // 4. 设置超时处理
        throw new UnsupportedOperationException("待实现");
    }
    
    private <T extends SagaData> void continueWithNextStep(SagaInstance<T> sagaInstance, StepResult stepResult) {
        // TODO: 继续下一步
        throw new UnsupportedOperationException("待实现");
    }
    
    private <T extends SagaData> void startCompensation(SagaInstance<T> sagaInstance, StepResult stepResult) {
        // TODO: 开始补偿流程
        throw new UnsupportedOperationException("待实现");
    }
    
    // TODO: 实现超时处理
    @Scheduled(fixedRate = 30000) // 每30秒检查一次
    public void handleTimeouts() {
        // TODO: 处理超时的Saga
        var timeoutSagas = sagaRepository.findTimedOutSagas(Instant.now().minus(Duration.ofMinutes(15)));
        timeoutSagas.forEach(this::handleSagaTimeout);
    }
}
```

#### 1.2 Saga定义实现（4分）
```java
// TODO: 实现生产订单Saga定义
// 位置: src/main/java/com/manufacturing/saga/definitions/ProductionOrderSagaDefinition.java

@Component
public class ProductionOrderSagaDefinition implements SagaDefinition<ProductionOrderSagaData> {
    
    private final List<SagaStep<ProductionOrderSagaData>> steps;
    
    public ProductionOrderSagaDefinition() {
        // TODO: 定义Saga步骤
        this.steps = Arrays.asList(
            createMaterialReservationStep(),
            createDeviceAllocationStep(), 
            createWorkerAssignmentStep(),
            createProductionStartStep()
        );
    }
    
    @Override
    public String getSagaType() {
        return "ProductionOrderSaga";
    }
    
    @Override
    public List<SagaStep<ProductionOrderSagaData>> getSteps() {
        return Collections.unmodifiableList(steps);
    }
    
    @Override
    public SagaStep<ProductionOrderSagaData> getNextStep(SagaStep<ProductionOrderSagaData> currentStep, 
                                                        ProductionOrderSagaData sagaData) {
        // TODO: 实现下一步逻辑
        // 根据当前步骤和Saga数据决定下一步
        int currentIndex = steps.indexOf(currentStep);
        if (currentIndex >= 0 && currentIndex < steps.size() - 1) {
            return steps.get(currentIndex + 1);
        }
        return null; // 已完成所有步骤
    }
    
    @Override
    public List<SagaStep<ProductionOrderSagaData>> getCompensationSteps(
            SagaStep<ProductionOrderSagaData> failedStep, 
            ProductionOrderSagaData sagaData) {
        // TODO: 获取补偿步骤
        // 返回失败步骤之前已执行步骤的补偿操作（逆序）
        int failedIndex = steps.indexOf(failedStep);
        List<SagaStep<ProductionOrderSagaData>> compensationSteps = new ArrayList<>();
        
        for (int i = failedIndex - 1; i >= 0; i--) {
            var step = steps.get(i);
            var compensationStep = step.getCompensationStep();
            if (compensationStep != null) {
                compensationSteps.add(compensationStep);
            }
        }
        
        return compensationSteps;
    }
    
    // TODO: 创建具体的步骤定义
    private SagaStep<ProductionOrderSagaData> createMaterialReservationStep() {
        return SagaStep.<ProductionOrderSagaData>builder()
            .stepName("ReserveMaterials")
            .stepType("Command")
            .commandFactory(sagaData -> new ReserveMaterialsCommand(
                sagaData.getProductionOrderId(),
                sagaData.getRequiredMaterials()))
            .compensationCommandFactory(sagaData -> new ReleaseMaterialsCommand(
                sagaData.getProductionOrderId()))
            .timeout(Duration.ofMinutes(5))
            .retryPolicy(RetryPolicy.exponentialBackoff(3, Duration.ofSeconds(1)))
            .build();
    }
    
    private SagaStep<ProductionOrderSagaData> createDeviceAllocationStep() {
        // TODO: 实现设备分配步骤
        throw new UnsupportedOperationException("待实现");
    }
    
    private SagaStep<ProductionOrderSagaData> createWorkerAssignmentStep() {
        // TODO: 实现工人分配步骤  
        throw new UnsupportedOperationException("待实现");
    }
    
    private SagaStep<ProductionOrderSagaData> createProductionStartStep() {
        // TODO: 实现生产启动步骤
        throw new UnsupportedOperationException("待实现");
    }
}
```

### 2. Saga数据模型

#### 2.1 生产订单Saga数据（2分）
```java
// TODO: 实现Saga数据模型
// 位置: src/main/java/com/manufacturing/saga/data/ProductionOrderSagaData.java

public class ProductionOrderSagaData implements SagaData {
    
    private final String productionOrderId;
    private final String productId;
    private final int targetQuantity;
    private final List<MaterialRequirement> requiredMaterials;
    private final Duration estimatedDuration;
    
    // TODO: 运行时状态数据
    private List<String> reservedMaterialIds = new ArrayList<>();
    private List<String> allocatedDeviceIds = new ArrayList<>();
    private List<String> assignedWorkerIds = new ArrayList<>();
    private String productionProcessId;
    private Map<String, Object> stepResults = new HashMap<>();
    
    // TODO: 构造函数和getter方法
    public ProductionOrderSagaData(String productionOrderId, 
                                  String productId, 
                                  int targetQuantity,
                                  List<MaterialRequirement> requiredMaterials, 
                                  Duration estimatedDuration) {
        this.productionOrderId = productionOrderId;
        this.productId = productId;
        this.targetQuantity = targetQuantity;
        this.requiredMaterials = requiredMaterials;
        this.estimatedDuration = estimatedDuration;
    }
    
    // TODO: 添加步骤结果处理方法
    public void addStepResult(String stepName, Object result) {
        stepResults.put(stepName, result);
    }
    
    public <T> Optional<T> getStepResult(String stepName, Class<T> type) {
        Object result = stepResults.get(stepName);
        return type.isInstance(result) ? Optional.of(type.cast(result)) : Optional.empty();
    }
    
    // TODO: 业务状态查询方法
    public boolean hasMaterialsReserved() {
        return !reservedMaterialIds.isEmpty();
    }
    
    public boolean hasDevicesAllocated() {
        return !allocatedDeviceIds.isEmpty();
    }
    
    // TODO: getter/setter方法
}
```

### 3. 补偿机制实现

#### 3.1 补偿命令处理器（2分）
```java
// TODO: 实现补偿命令处理器
// 位置: src/main/java/com/manufacturing/saga/compensation/

@Component
public class MaterialReservationCompensationHandler implements CommandHandler<ReleaseMaterialsCommand> {
    
    private final MaterialService materialService;
    
    @Override
    public CommandResult handle(ReleaseMaterialsCommand command) {
        // TODO: 实现材料预留的补偿逻辑
        // 1. 查找预留记录
        // 2. 释放材料库存
        // 3. 清理预留记录
        // 4. 记录补偿日志
        
        try {
            // TODO: 执行补偿操作
            materialService.releaseMaterials(command.getProductionOrderId());
            
            return CommandResult.success(command.getCommandId(), 
                "材料预留已成功释放");
                
        } catch (Exception e) {
            // TODO: 补偿失败处理
            return CommandResult.failure(command.getCommandId(), 
                "材料预留释放失败: " + e.getMessage());
        }
    }
    
    @Override
    public Class<ReleaseMaterialsCommand> getSupportedCommandType() {
        return ReleaseMaterialsCommand.class;
    }
}
```

## 🔧 实现指南

### 步骤1：基础框架
1. 实现Saga管理器的核心功能
2. 创建Saga状态存储机制
3. 实现基本的步骤执行框架

### 步骤2：业务流程定义
1. 分析生产订单的完整流程
2. 定义每个步骤的输入输出
3. 设计相应的补偿操作

### 步骤3：补偿机制
1. 实现各步骤的补偿命令
2. 设计补偿执行顺序
3. 处理补偿失败场景

### 步骤4：异常处理
1. 实现超时检测和处理
2. 添加重试机制
3. 完善错误恢复逻辑

## 📝 验证检查点

### 功能验证
- [ ] Saga可以正确启动和执行
- [ ] 步骤失败可以触发补偿
- [ ] 超时可以正确处理
- [ ] Saga状态可以持久化和恢复

### 业务验证
- [ ] 生产订单流程完整执行
- [ ] 失败场景能正确回滚
- [ ] 资源分配和释放正确
- [ ] 最终数据一致性得到保证

### 性能验证
- [ ] Saga执行性能满足要求
- [ ] 并发Saga互不干扰
- [ ] 资源占用在合理范围
- [ ] 超时检测及时有效

## ⚠️ 常见陷阱

1. **补偿幂等性**：确保补偿操作可以重复执行
2. **状态一致性**：正确维护Saga的执行状态
3. **死锁避免**：避免资源获取顺序导致的死锁
4. **异常处理**：区分可重试错误和永久性错误

## 📊 评分要点

- **Saga管理器**（50%）：流程编排、状态管理、异常处理
- **补偿机制**（30%）：补偿逻辑正确性、幂等性保证
- **业务流程**（15%）：流程定义完整性、业务逻辑正确性
- **错误处理**（5%）：超时处理、重试机制、日志记录

完成Saga模式实现后，你将掌握分布式事务处理的核心技术，能够设计和实现复杂的业务流程协调系统。