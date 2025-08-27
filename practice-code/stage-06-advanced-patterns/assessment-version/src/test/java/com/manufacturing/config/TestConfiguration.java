package com.manufacturing.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import redis.embedded.RedisServer;

import javax.annotation.PreDestroy;
import java.io.IOException;
import java.time.Clock;
import java.time.ZoneId;
import java.util.Map;

/**
 * 测试环境配置类
 * 
 * TODO: 完善测试环境的基础设施配置
 * 1. 配置嵌入式Redis服务器
 * 2. 配置嵌入式Kafka代理
 * 3. 配置测试用的时钟Bean
 * 4. 配置测试数据源
 * 5. 提供测试工具Bean
 */
@TestConfiguration
@ActiveProfiles("test")
public class TestConfiguration {
    
    private RedisServer redisServer;
    
    /**
     * TODO: 配置嵌入式Redis服务器
     * 
     * 实现要点：
     * 1. 启动嵌入式Redis服务器（端口6370）
     * 2. 配置Redis连接工厂
     * 3. 处理端口冲突问题
     * 4. 确保测试结束后正确关闭
     * 
     * 提示：使用embedded-redis库
     */
    @Bean
    @Primary
    public RedisConnectionFactory testRedisConnectionFactory() {
        try {
            // TODO: 实现嵌入式Redis配置
            redisServer = RedisServer.builder()
                    .port(6370)
                    .setting("maxmemory 64M")
                    .build();
            redisServer.start();
            
            return new LettuceConnectionFactory("localhost", 6370);
        } catch (IOException e) {
            throw new RuntimeException("Failed to start embedded Redis server", e);
        }
    }
    
    /**
     * TODO: 配置测试用时钟Bean
     * 
     * 实现要点：
     * 1. 提供固定的时间点用于测试
     * 2. 支持时间推进功能
     * 3. 确保测试的可重复性
     */
    @Bean
    @Primary
    public Clock testClock() {
        // TODO: 实现测试时钟
        return Clock.fixed(
            java.time.Instant.parse("2024-01-01T10:00:00Z"),
            ZoneId.systemDefault()
        );
    }
    
    /**
     * TODO: 配置嵌入式Kafka生产者属性
     */
    @Bean
    public Map<String, Object> testProducerConfigs(EmbeddedKafkaBroker embeddedKafka) {
        // TODO: 实现Kafka生产者测试配置
        return KafkaTestUtils.producerProps(embeddedKafka);
    }
    
    /**
     * TODO: 配置嵌入式Kafka消费者属性
     */
    @Bean
    public Map<String, Object> testConsumerConfigs(EmbeddedKafkaBroker embeddedKafka) {
        // TODO: 实现Kafka消费者测试配置
        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps("test-group", "true", embeddedKafka);
        consumerProps.put("auto.offset.reset", "earliest");
        return consumerProps;
    }
    
    /**
     * 清理测试资源
     */
    @PreDestroy
    public void cleanup() {
        if (redisServer != null && redisServer.isActive()) {
            try {
                redisServer.stop();
            } catch (IOException e) {
                // 忽略关闭异常
            }
        }
    }
}