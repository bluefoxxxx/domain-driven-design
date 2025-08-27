package com.manufacturing.base;

import com.manufacturing.config.TestConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

/**
 * 集成测试基类
 * 
 * 为所有集成测试提供通用的配置和工具方法，包括数据库、Redis、Kafka等基础设施
 * 
 * TODO: 完善集成测试基类
 * 1. 配置测试数据库环境
 * 2. 配置嵌入式Kafka和Redis
 * 3. 提供数据清理方法
 * 4. 配置事务管理
 * 5. 提供集成测试工具方法
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "logging.level.kafka=WARN",
        "logging.level.org.springframework.kafka=WARN"
    }
)
@Import(TestConfiguration.class)
@ActiveProfiles("test")
@EmbeddedKafka(
    partitions = 1,
    brokerProperties = {
        "listeners=PLAINTEXT://localhost:9092",
        "port=9092"
    },
    topics = {
        "device-events",
        "production-events", 
        "quality-events",
        "saga-events"
    }
)
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@Transactional
public abstract class BaseIntegrationTest {
    
    @Autowired
    protected JdbcTemplate jdbcTemplate;
    
    @Autowired
    protected RedisTemplate<String, Object> redisTemplate;
    
    /**
     * TODO: 清理测试数据
     * 
     * 实现要点：
     * 1. 清理数据库中的测试数据
     * 2. 清理Redis缓存
     * 3. 清理Kafka消息
     * 4. 重置序列和ID生成器
     */
    @BeforeEach
    public void cleanupTestData() {
        // TODO: 实现数据清理逻辑
        cleanupDatabase();
        cleanupRedis();
        cleanupKafka();
    }
    
    /**
     * TODO: 清理数据库
     */
    protected void cleanupDatabase() {
        // TODO: 实现数据库清理
        // 清理事件存储
        jdbcTemplate.execute("DELETE FROM event_store");
        jdbcTemplate.execute("DELETE FROM aggregate_versions");
        jdbcTemplate.execute("DELETE FROM aggregate_snapshots");
        
        // 清理读模型
        jdbcTemplate.execute("DELETE FROM device_status_view");
        jdbcTemplate.execute("DELETE FROM production_progress_view");
        jdbcTemplate.execute("DELETE FROM quality_statistics_view");
        jdbcTemplate.execute("DELETE FROM system_performance_view");
        
        // 清理Saga表
        jdbcTemplate.execute("DELETE FROM saga_instances");
        jdbcTemplate.execute("DELETE FROM saga_step_executions");
        jdbcTemplate.execute("DELETE FROM saga_events");
        jdbcTemplate.execute("DELETE FROM distributed_locks");
        
        // 重置序列
        jdbcTemplate.execute("ALTER SEQUENCE event_store_position_seq RESTART WITH 1");
    }
    
    /**
     * TODO: 清理Redis缓存
     */
    protected void cleanupRedis() {
        // TODO: 实现Redis清理
        try {
            redisTemplate.getConnectionFactory().getConnection().flushDb();
        } catch (Exception e) {
            // 忽略清理异常
        }
    }
    
    /**
     * TODO: 清理Kafka消息
     */
    protected void cleanupKafka() {
        // TODO: 实现Kafka清理
        // Kafka测试环境会自动重置，这里可以添加特定的清理逻辑
    }
    
    /**
     * TODO: 等待事件处理完成
     * 
     * 实现提示：
     * 1. 等待异步事件处理器完成
     * 2. 等待投影更新完成
     * 3. 设置合理的超时时间
     */
    protected void waitForEventProcessing() {
        // TODO: 实现事件处理等待逻辑
        try {
            Thread.sleep(100); // 简单的等待，实际应该监控事件处理状态
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * TODO: 验证数据库状态
     */
    protected void assertDatabaseState(String tableName, int expectedRowCount) {
        int actualCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM " + tableName, Integer.class);
        assert actualCount == expectedRowCount : 
            String.format("Expected %d rows in %s, but found %d", 
                         expectedRowCount, tableName, actualCount);
    }
    
    /**
     * TODO: 验证事件存储
     */
    protected void assertEventStored(String aggregateId, String eventType) {
        int count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM event_store WHERE aggregate_id = ? AND event_type = ?",
            Integer.class, aggregateId, eventType);
        assert count > 0 : 
            String.format("Expected event %s for aggregate %s to be stored", 
                         eventType, aggregateId);
    }
    
    /**
     * TODO: 验证读模型更新
     */
    protected void assertReadModelUpdated(String viewName, String keyColumn, String keyValue) {
        int count = jdbcTemplate.queryForObject(
            String.format("SELECT COUNT(*) FROM %s WHERE %s = ?", viewName, keyColumn),
            Integer.class, keyValue);
        assert count > 0 : 
            String.format("Expected read model %s to be updated for %s = %s", 
                         viewName, keyColumn, keyValue);
    }
    
    /**
     * TODO: 验证Redis缓存
     */
    protected void assertCacheContains(String key) {
        Boolean exists = redisTemplate.hasKey(key);
        assert Boolean.TRUE.equals(exists) : 
            String.format("Expected cache to contain key: %s", key);
    }
    
    /**
     * TODO: 验证Saga状态
     */
    protected void assertSagaStatus(String sagaId, String expectedStatus) {
        String actualStatus = jdbcTemplate.queryForObject(
            "SELECT saga_status FROM saga_instances WHERE saga_id = ?",
            String.class, sagaId);
        assert expectedStatus.equals(actualStatus) : 
            String.format("Expected saga %s to have status %s, but found %s", 
                         sagaId, expectedStatus, actualStatus);
    }
    
    /**
     * TODO: 创建测试用的聚合根并持久化
     */
    protected <T> T persistTestAggregate(T aggregate) {
        // TODO: 实现聚合根持久化
        // 这里应该调用相应的Repository来保存聚合根
        throw new UnsupportedOperationException("需要实现聚合根持久化逻辑");
    }
    
    /**
     * TODO: 模拟外部系统调用
     */
    protected void mockExternalSystemCall(String systemName, Object response) {
        // TODO: 实现外部系统模拟
        throw new UnsupportedOperationException("需要实现外部系统模拟逻辑");
    }
    
    /**
     * TODO: 验证消息发布
     */
    protected void assertMessagePublished(String topic, String messageType) {
        // TODO: 实现消息发布验证
        throw new UnsupportedOperationException("需要实现消息发布验证逻辑");
    }
}