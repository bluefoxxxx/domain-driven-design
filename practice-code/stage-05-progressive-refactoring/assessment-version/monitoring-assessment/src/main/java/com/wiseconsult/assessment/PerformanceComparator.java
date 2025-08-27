package com.wiseconsult.assessment;

import com.wiseconsult.legacy.dto.CreateOrderRequest;
import com.wiseconsult.legacy.dto.CreateOrderResponse;
import com.wiseconsult.legacy.service.LegacyOrderService;
import com.wiseconsult.refactored.application.service.OrderApplicationService;
import com.wiseconsult.legacy.util.Result;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

/**
 * 性能对比分析器 - 新老系统性能全方位对比
 * 
 * TODO: 学生需要完成的实现内容：
 * 1. 完善负载测试场景设计
 * 2. 实现多维度性能指标收集
 * 3. 完成内存和CPU使用率监控
 * 4. 实现性能瓶颈识别算法
 * 5. 完善性能回归检测机制
 * 
 * 性能对比分析的维度：
 * - 响应时间：平均值、中位数、95%分位数、99%分位数
 * - 吞吐量：每秒处理请求数、峰值处理能力
 * - 资源使用：内存消耗、CPU使用率、GC频率
 * - 并发能力：不同并发级别下的性能表现
 * - 稳定性：长时间运行的性能稳定性
 */
@Service
public class PerformanceComparator {
    
    private static final Logger log = LoggerFactory.getLogger(PerformanceComparator.class);
    
    private final LegacyOrderService legacyOrderService;
    private final OrderApplicationService newOrderService;
    
    // 性能测试配置
    private final PerformanceTestConfig config = new PerformanceTestConfig();
    
    // 线程池用于并发测试
    private final ExecutorService executorService = Executors.newCachedThreadPool();
    
    public PerformanceComparator(LegacyOrderService legacyOrderService,
                               OrderApplicationService newOrderService) {
        this.legacyOrderService = legacyOrderService;
        this.newOrderService = newOrderService;
    }
    
    /**
     * TODO: 学生实现 - 全面性能对比分析
     * 
     * 实现要点：
     * 1. 设计多种测试场景（单请求、批量、高并发）
     * 2. 收集详细的性能指标数据
     * 3. 分析性能差异和变化趋势
     * 4. 识别性能瓶颈和优化建议
     */
    public PerformanceComparisonReport performComprehensiveComparison() {
        log.info("开始全面性能对比分析");
        
        PerformanceComparisonReport report = new PerformanceComparisonReport();
        report.setTestStartTime(LocalDateTime.now());
        
        try {
            // TODO: 学生实现 - 单请求响应时间测试
            report.setSingleRequestResults(performSingleRequestTest());
            
            // TODO: 学生实现 - 批量请求性能测试
            report.setBatchRequestResults(performBatchRequestTest());
            
            // TODO: 学生实现 - 并发负载测试
            report.setConcurrencyResults(performConcurrencyTest());
            
            // TODO: 学生实现 - 长时间稳定性测试
            report.setStabilityResults(performStabilityTest());
            
            // TODO: 学生实现 - 内存使用对比测试
            report.setMemoryUsageResults(performMemoryUsageTest());
            
            // TODO: 学生实现 - 分析结果和生成建议
            analyzeResultsAndGenerateRecommendations(report);
            
            report.setTestEndTime(LocalDateTime.now());
            log.info("性能对比分析完成，总耗时：{}ms", 
                report.getTotalTestDuration());
                
        } catch (Exception e) {
            log.error("性能对比分析失败", e);
            report.setError("测试失败：" + e.getMessage());
        }
        
        return report;
    }
    
    /**
     * TODO: 学生实现 - 单请求响应时间对比测试
     * 
     * 实现要点：
     * 1. 预热阶段避免JIT影响
     * 2. 多次重复测试确保结果稳定
     * 3. 统计详细的时间分布
     * 4. 识别异常的响应时间
     */
    public SingleRequestTestResult performSingleRequestTest() {
        log.info("开始单请求响应时间测试");
        
        SingleRequestTestResult result = new SingleRequestTestResult();
        CreateOrderRequest testRequest = createStandardTestRequest();
        
        // TODO: 学生实现 - 预热阶段
        performWarmup(testRequest);
        
        // TODO: 学生实现 - 遗留系统性能测试
        List<Long> legacyLatencies = new ArrayList<>();
        for (int i = 0; i < config.singleRequestTestCount; i++) {
            long startTime = System.nanoTime();
            legacyOrderService.createOrder(testRequest);
            long latency = System.nanoTime() - startTime;
            legacyLatencies.add(latency / 1_000_000); // 转换为毫秒
        }
        
        // TODO: 学生实现 - 新系统性能测试
        List<Long> newSystemLatencies = new ArrayList<>();
        for (int i = 0; i < config.singleRequestTestCount; i++) {
            long startTime = System.nanoTime();
            // newOrderService.createOrder(testRequest); // TODO: 学生实现调用
            long latency = System.nanoTime() - startTime;
            newSystemLatencies.add(latency / 1_000_000);
        }
        
        // TODO: 学生实现 - 计算统计指标
        result.setLegacySystemStats(calculateLatencyStatistics(legacyLatencies));
        result.setNewSystemStats(calculateLatencyStatistics(newSystemLatencies));
        
        // TODO: 学生实现 - 计算性能改进率
        double improvementRate = calculateImprovementRate(
            result.getLegacySystemStats().getAverageLatency(),
            result.getNewSystemStats().getAverageLatency()
        );
        result.setPerformanceImprovementRate(improvementRate);
        
        log.info("单请求测试完成，平均响应时间 - 遗留系统：{}ms，新系统：{}ms，改进率：{}%",
            result.getLegacySystemStats().getAverageLatency(),
            result.getNewSystemStats().getAverageLatency(),
            improvementRate);
        
        return result;
    }
    
    /**
     * TODO: 学生实现 - 批量请求性能测试
     * 
     * 实现要点：
     * 1. 测试不同批量大小的性能表现
     * 2. 分析批量处理的效率提升
     * 3. 识别批量处理的最优配置
     * 4. 监控资源使用变化
     */
    public BatchRequestTestResult performBatchRequestTest() {
        log.info("开始批量请求性能测试");
        
        BatchRequestTestResult result = new BatchRequestTestResult();
        
        // TODO: 学生实现 - 测试不同的批量大小
        int[] batchSizes = {10, 50, 100, 500, 1000};
        
        for (int batchSize : batchSizes) {
            log.info("测试批量大小：{}", batchSize);
            
            // 生成测试请求
            List<CreateOrderRequest> requests = generateTestRequests(batchSize);
            
            // 测试遗留系统
            BatchTestMetrics legacyMetrics = executeBatchTest("legacy", requests, 
                this::executeLegacyBatch);
            
            // TODO: 学生实现 - 测试新系统
            BatchTestMetrics newSystemMetrics = executeBatchTest("new", requests, 
                this::executeNewSystemBatch);
            
            // 记录结果
            BatchSizeResult batchResult = new BatchSizeResult();
            batchResult.setBatchSize(batchSize);
            batchResult.setLegacyMetrics(legacyMetrics);
            batchResult.setNewSystemMetrics(newSystemMetrics);
            
            result.addBatchSizeResult(batchResult);
        }
        
        // TODO: 学生实现 - 分析最优批量大小
        analyzeOptimalBatchSize(result);
        
        log.info("批量请求测试完成");
        return result;
    }
    
    /**
     * TODO: 学生实现 - 并发负载测试
     * 
     * 实现要点：
     * 1. 测试不同并发级别的性能
     * 2. 识别系统的并发处理极限
     * 3. 监控错误率和超时率
     * 4. 分析并发扩展性
     */
    public ConcurrencyTestResult performConcurrencyTest() {
        log.info("开始并发负载测试");
        
        ConcurrencyTestResult result = new ConcurrencyTestResult();
        
        // TODO: 学生实现 - 测试不同的并发级别
        int[] concurrencyLevels = {1, 5, 10, 20, 50, 100};
        
        for (int concurrency : concurrencyLevels) {
            log.info("测试并发级别：{}", concurrency);
            
            // 测试遗留系统并发性能
            ConcurrencyMetrics legacyMetrics = executeConcurrencyTest(
                "legacy", concurrency, this::executeLegacySingleRequest);
            
            // TODO: 学生实现 - 测试新系统并发性能
            ConcurrencyMetrics newSystemMetrics = executeConcurrencyTest(
                "new", concurrency, this::executeNewSystemSingleRequest);
            
            // 记录结果
            ConcurrencyLevelResult levelResult = new ConcurrencyLevelResult();
            levelResult.setConcurrencyLevel(concurrency);
            levelResult.setLegacyMetrics(legacyMetrics);
            levelResult.setNewSystemMetrics(newSystemMetrics);
            
            result.addConcurrencyLevelResult(levelResult);
        }
        
        // TODO: 学生实现 - 分析并发扩展性
        analyzeConcurrencyScalability(result);
        
        log.info("并发负载测试完成");
        return result;
    }
    
    /**
     * TODO: 学生实现 - 长时间稳定性测试
     * 
     * 实现要点：
     * 1. 长时间运行测试观察性能变化
     * 2. 监控内存泄漏和GC影响
     * 3. 检测性能退化趋势
     * 4. 分析系统稳定性
     */
    public StabilityTestResult performStabilityTest() {
        log.info("开始长时间稳定性测试，持续时间：{}分钟", config.stabilityTestDurationMinutes);
        
        StabilityTestResult result = new StabilityTestResult();
        result.setTestDurationMinutes(config.stabilityTestDurationMinutes);
        
        long testDurationMs = config.stabilityTestDurationMinutes * 60 * 1000;
        long startTime = System.currentTimeMillis();
        long endTime = startTime + testDurationMs;
        
        AtomicLong requestCount = new AtomicLong(0);
        List<Long> responseTimesSample = new CopyOnWriteArrayList<>();
        
        // TODO: 学生实现 - 持续负载测试
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        
        // 定时发送请求
        scheduler.scheduleAtFixedRate(() -> {
            if (System.currentTimeMillis() < endTime) {
                CreateOrderRequest request = createStandardTestRequest();
                long requestStart = System.currentTimeMillis();
                
                try {
                    legacyOrderService.createOrder(request);
                    long responseTime = System.currentTimeMillis() - requestStart;
                    
                    requestCount.incrementAndGet();
                    
                    // 采样响应时间（避免内存溢出）
                    if (responseTimesSample.size() < 10000) {
                        responseTimesSample.add(responseTime);
                    }
                    
                } catch (Exception e) {
                    log.warn("稳定性测试请求失败", e);
                }
            }
        }, 0, config.stabilityTestIntervalMs, TimeUnit.MILLISECONDS);
        
        // 定时记录性能指标
        scheduler.scheduleAtFixedRate(() -> {
            if (System.currentTimeMillis() < endTime) {
                recordSystemMetrics(result);
            }
        }, 0, 30000, TimeUnit.MILLISECONDS); // 每30秒记录一次
        
        // 等待测试完成
        try {
            Thread.sleep(testDurationMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        scheduler.shutdown();
        
        // TODO: 学生实现 - 分析稳定性结果
        result.setTotalRequests(requestCount.get());
        result.setAverageResponseTime(responseTimesSample.stream()
            .mapToLong(Long::longValue)
            .average()
            .orElse(0.0));
        
        analyzeStabilityTrends(result);
        
        log.info("稳定性测试完成，总请求数：{}，平均响应时间：{}ms", 
            result.getTotalRequests(), result.getAverageResponseTime());
        
        return result;
    }
    
    /**
     * TODO: 学生实现 - 内存使用对比测试
     * 
     * 实现要点：
     * 1. 监控堆内存使用情况
     * 2. 分析GC频率和耗时
     * 3. 识别内存泄漏风险
     * 4. 对比内存使用效率
     */
    public MemoryUsageTestResult performMemoryUsageTest() {
        log.info("开始内存使用对比测试");
        
        MemoryUsageTestResult result = new MemoryUsageTestResult();
        
        Runtime runtime = Runtime.getRuntime();
        
        // TODO: 学生实现 - 基准内存状态
        long baselineMemory = runtime.totalMemory() - runtime.freeMemory();
        result.setBaselineMemoryUsage(baselineMemory);
        
        // TODO: 学生实现 - 遗留系统内存测试
        List<Long> legacyMemoryUsage = new ArrayList<>();
        for (int i = 0; i < config.memoryTestIterations; i++) {
            System.gc(); // 建议GC
            Thread.sleep(100);
            
            long beforeMemory = runtime.totalMemory() - runtime.freeMemory();
            
            // 执行多个请求
            for (int j = 0; j < 10; j++) {
                legacyOrderService.createOrder(createStandardTestRequest());
            }
            
            long afterMemory = runtime.totalMemory() - runtime.freeMemory();
            legacyMemoryUsage.add(afterMemory - beforeMemory);
        }
        
        // TODO: 学生实现 - 新系统内存测试
        List<Long> newSystemMemoryUsage = new ArrayList<>();
        for (int i = 0; i < config.memoryTestIterations; i++) {
            System.gc();
            Thread.sleep(100);
            
            long beforeMemory = runtime.totalMemory() - runtime.freeMemory();
            
            // TODO: 学生实现新系统调用
            // 执行多个请求
            
            long afterMemory = runtime.totalMemory() - runtime.freeMemory();
            newSystemMemoryUsage.add(afterMemory - beforeMemory);
        }
        
        // TODO: 学生实现 - 分析内存使用统计
        result.setLegacySystemMemoryStats(calculateMemoryStatistics(legacyMemoryUsage));
        result.setNewSystemMemoryStats(calculateMemoryStatistics(newSystemMemoryUsage));
        
        log.info("内存使用测试完成");
        return result;
    }
    
    // ============================================
    // 辅助方法实现
    // ============================================
    
    /**
     * TODO: 学生实现 - 系统预热
     */
    private void performWarmup(CreateOrderRequest request) {
        log.debug("开始系统预热");
        for (int i = 0; i < config.warmupIterations; i++) {
            try {
                legacyOrderService.createOrder(request);
                // newOrderService.createOrder(request); // TODO: 学生实现
            } catch (Exception e) {
                // 预热阶段忽略错误
            }
        }
        log.debug("系统预热完成");
    }
    
    /**
     * TODO: 学生实现 - 计算延迟统计信息
     */
    private LatencyStatistics calculateLatencyStatistics(List<Long> latencies) {
        if (latencies.isEmpty()) {
            return new LatencyStatistics();
        }
        
        Collections.sort(latencies);
        
        LatencyStatistics stats = new LatencyStatistics();
        stats.setMinLatency(latencies.get(0));
        stats.setMaxLatency(latencies.get(latencies.size() - 1));
        stats.setAverageLatency(latencies.stream().mapToLong(Long::longValue).average().orElse(0.0));
        stats.setMedianLatency(latencies.get(latencies.size() / 2));
        stats.setP95Latency(latencies.get((int) (latencies.size() * 0.95)));
        stats.setP99Latency(latencies.get((int) (latencies.size() * 0.99)));
        
        return stats;
    }
    
    /**
     * 计算性能改进率
     */
    private double calculateImprovementRate(double oldValue, double newValue) {
        if (oldValue == 0) return 0;
        return ((oldValue - newValue) / oldValue) * 100;
    }
    
    /**
     * TODO: 学生实现 - 生成测试请求
     */
    private List<CreateOrderRequest> generateTestRequests(int count) {
        List<CreateOrderRequest> requests = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            requests.add(createStandardTestRequest());
        }
        return requests;
    }
    
    /**
     * 创建标准测试请求
     */
    private CreateOrderRequest createStandardTestRequest() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setUserId("USER" + String.format("%03d", new Random().nextInt(999) + 1));
        request.setShippingAddress("测试地址 " + System.nanoTime());
        
        CreateOrderRequest.Item item = new CreateOrderRequest.Item();
        item.setProductId("PROD001");
        item.setQuantity(1);
        request.setItems(Arrays.asList(item));
        
        return request;
    }
    
    // ============================================
    // TODO: 学生实现的具体测试执行方法
    // ============================================
    
    private BatchTestMetrics executeBatchTest(String systemName, List<CreateOrderRequest> requests, 
                                            Function<List<CreateOrderRequest>, BatchTestMetrics> executor) {
        // TODO: 学生实现批量测试执行逻辑
        return executor.apply(requests);
    }
    
    private BatchTestMetrics executeLegacyBatch(List<CreateOrderRequest> requests) {
        // TODO: 学生实现遗留系统批量执行
        return new BatchTestMetrics();
    }
    
    private BatchTestMetrics executeNewSystemBatch(List<CreateOrderRequest> requests) {
        // TODO: 学生实现新系统批量执行
        return new BatchTestMetrics();
    }
    
    private ConcurrencyMetrics executeConcurrencyTest(String systemName, int concurrency, 
                                                    Callable<Long> requestExecutor) {
        // TODO: 学生实现并发测试执行逻辑
        return new ConcurrencyMetrics();
    }
    
    private Long executeLegacySingleRequest() {
        // TODO: 学生实现遗留系统单请求执行
        return 0L;
    }
    
    private Long executeNewSystemSingleRequest() {
        // TODO: 学生实现新系统单请求执行
        return 0L;
    }
    
    // ============================================
    // TODO: 学生实现的分析方法
    // ============================================
    
    private void analyzeResultsAndGenerateRecommendations(PerformanceComparisonReport report) {
        // TODO: 学生实现结果分析和建议生成
    }
    
    private void analyzeOptimalBatchSize(BatchRequestTestResult result) {
        // TODO: 学生实现最优批量大小分析
    }
    
    private void analyzeConcurrencyScalability(ConcurrencyTestResult result) {
        // TODO: 学生实现并发扩展性分析
    }
    
    private void recordSystemMetrics(StabilityTestResult result) {
        // TODO: 学生实现系统指标记录
    }
    
    private void analyzeStabilityTrends(StabilityTestResult result) {
        // TODO: 学生实现稳定性趋势分析
    }
    
    private MemoryStatistics calculateMemoryStatistics(List<Long> memoryUsages) {
        // TODO: 学生实现内存统计计算
        return new MemoryStatistics();
    }
    
    // ============================================
    // 配置和数据结构类
    // ============================================
    
    /**
     * 性能测试配置
     */
    public static class PerformanceTestConfig {
        public int singleRequestTestCount = 1000;
        public int warmupIterations = 100;
        public int stabilityTestDurationMinutes = 10;
        public int stabilityTestIntervalMs = 100;
        public int memoryTestIterations = 50;
        public int maxConcurrency = 100;
        public int batchTestTimeout = 300; // 秒
    }
    
    // TODO: 学生实现其他数据结构类
    public static class LatencyStatistics {
        private double minLatency;
        private double maxLatency;
        private double averageLatency;
        private double medianLatency;
        private double p95Latency;
        private double p99Latency;
        
        // Getters and setters
        public double getMinLatency() { return minLatency; }
        public void setMinLatency(double minLatency) { this.minLatency = minLatency; }
        public double getMaxLatency() { return maxLatency; }
        public void setMaxLatency(double maxLatency) { this.maxLatency = maxLatency; }
        public double getAverageLatency() { return averageLatency; }
        public void setAverageLatency(double averageLatency) { this.averageLatency = averageLatency; }
        public double getMedianLatency() { return medianLatency; }
        public void setMedianLatency(double medianLatency) { this.medianLatency = medianLatency; }
        public double getP95Latency() { return p95Latency; }
        public void setP95Latency(double p95Latency) { this.p95Latency = p95Latency; }
        public double getP99Latency() { return p99Latency; }
        public void setP99Latency(double p99Latency) { this.p99Latency = p99Latency; }
    }
    
    // 其他数据结构类的简化实现
    public static class BatchTestMetrics {}
    public static class ConcurrencyMetrics {}
    public static class MemoryStatistics {}
}