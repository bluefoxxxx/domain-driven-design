package com.wiseconsult.strangler.toggle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 特性开关服务 - 绞杀者模式的流量控制核心
 * 
 * TODO: 学生需要完成的实现内容：
 * 1. 实现基于用户维度的特性开关逻辑
 * 2. 完善百分比流量控制算法
 * 3. 实现业务场景识别和路由逻辑
 * 4. 完成系统健康检查机制
 * 5. 实现特性开关的动态配置和持久化
 * 
 * 特性开关（Feature Toggle）设计原理：
 * - 运行时控制：不需要重新部署就能改变系统行为
 * - 风险控制：出现问题时可以快速回退
 * - 灰度发布：支持按比例、按用户、按场景的渐进式发布
 * - A/B测试：支持同时运行多个版本进行对比测试
 */
@Service
public class FeatureToggleService {
    
    private static final Logger log = LoggerFactory.getLogger(FeatureToggleService.class);
    
    private final StringRedisTemplate redisTemplate;
    
    // 内存缓存，提高性能
    private final Map<String, ToggleConfig> configCache = new ConcurrentHashMap<>();
    
    // 系统健康状态缓存
    private volatile boolean newSystemHealthy = true;
    private LocalDateTime lastHealthCheck = LocalDateTime.now();
    
    public FeatureToggleService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        initializeDefaultConfigs();
    }
    
    /**
     * TODO: 学生实现 - 检查指定用户是否开启特定特性
     * 
     * 实现要点：
     * 1. 检查用户白名单
     * 2. 检查用户黑名单  
     * 3. 基于用户ID哈希的一致性分配
     * 4. 记录决策日志便于调试
     */
    public boolean isEnabledForUser(String featureName, String userId) {
        ToggleConfig config = getToggleConfig(featureName);
        
        if (!config.enabled) {
            return false;
        }
        
        // TODO: 学生实现用户白名单检查
        if (config.userWhitelist.contains(userId)) {
            log.debug("用户{}在特性{}的白名单中", userId, featureName);
            return true;
        }
        
        // TODO: 学生实现用户黑名单检查
        if (config.userBlacklist.contains(userId)) {
            log.debug("用户{}在特性{}的黑名单中", userId, featureName);
            return false;
        }
        
        // TODO: 学生实现基于用户ID哈希的一致性分配算法
        if (config.userPercentage > 0) {
            int hash = Math.abs(userId.hashCode() % 100);
            boolean enabled = hash < config.userPercentage;
            log.debug("用户{}基于百分比{}的特性{}状态：{}", userId, config.userPercentage, featureName, enabled);
            return enabled;
        }
        
        return false;
    }
    
    /**
     * TODO: 学生实现 - 检查是否基于百分比开启特性
     * 
     * 实现要点：
     * 1. 全局百分比控制算法
     * 2. 确保分配的随机性和公平性
     * 3. 支持动态调整百分比
     */
    public boolean isEnabledByPercentage(String featureName) {
        ToggleConfig config = getToggleConfig(featureName);
        
        if (!config.enabled) {
            return false;
        }
        
        // TODO: 学生实现全局百分比控制逻辑
        Random random = new Random();
        boolean enabled = random.nextInt(100) < config.globalPercentage;
        log.debug("特性{}基于全局百分比{}的状态：{}", featureName, config.globalPercentage, enabled);
        return enabled;
    }
    
    /**
     * TODO: 学生实现 - 检查指定业务场景是否开启特性
     * 
     * 实现要点：
     * 1. 业务场景识别逻辑
     * 2. 场景与特性的映射关系
     * 3. 支持动态场景配置
     */
    public boolean isEnabledForScenario(String featureName, String scenario) {
        ToggleConfig config = getToggleConfig(featureName);
        
        if (!config.enabled) {
            return false;
        }
        
        // TODO: 学生实现业务场景匹配逻辑
        boolean enabled = config.enabledScenarios.contains(scenario);
        log.debug("业务场景{}的特性{}状态：{}", scenario, featureName, enabled);
        return enabled;
    }
    
    /**
     * TODO: 学生实现 - 检查当前时间窗口是否开启特性
     * 
     * 实现要点：
     * 1. 时间窗口配置管理
     * 2. 支持多时间段配置
     * 3. 考虑时区问题
     */
    public boolean isEnabledInTimeWindow(String featureName) {
        ToggleConfig config = getToggleConfig(featureName);
        
        if (!config.enabled) {
            return false;
        }
        
        // TODO: 学生实现时间窗口检查逻辑
        LocalTime now = LocalTime.now();
        boolean inWindow = config.enabledTimeStart != null && 
                          config.enabledTimeEnd != null &&
                          now.isAfter(config.enabledTimeStart) && 
                          now.isBefore(config.enabledTimeEnd);
        
        log.debug("特性{}在时间窗口的状态：{}", featureName, inWindow);
        return inWindow;
    }
    
    /**
     * TODO: 学生实现 - 检查新系统健康状态
     * 
     * 实现要点：
     * 1. 定义健康检查指标（响应时间、错误率、可用性）
     * 2. 实现健康检查逻辑
     * 3. 支持自动故障转移
     */
    public boolean isNewSystemHealthy() {
        // 每分钟检查一次健康状态
        if (Duration.between(lastHealthCheck, LocalDateTime.now()).toMinutes() >= 1) {
            checkNewSystemHealth();
        }
        
        return newSystemHealthy;
    }
    
    /**
     * TODO: 学生实现 - 动态更新特性开关配置
     */
    public void updateToggleConfig(String featureName, ToggleConfig config) {
        configCache.put(featureName, config);
        
        // TODO: 学生实现持久化到Redis的逻辑
        try {
            String configJson = serializeConfig(config);
            redisTemplate.opsForValue().set("feature_toggle:" + featureName, configJson);
            log.info("特性开关配置已更新：{}", featureName);
        } catch (Exception e) {
            log.error("保存特性开关配置失败：{}", featureName, e);
        }
    }
    
    /**
     * 紧急关闭特性开关
     */
    public void emergencyDisable(String featureName, String reason) {
        ToggleConfig config = getToggleConfig(featureName);
        config.enabled = false;
        config.disableReason = reason;
        
        updateToggleConfig(featureName, config);
        
        log.warn("紧急关闭特性开关：{}，原因：{}", featureName, reason);
    }
    
    /**
     * 获取特性开关配置
     */
    private ToggleConfig getToggleConfig(String featureName) {
        return configCache.computeIfAbsent(featureName, this::loadToggleConfig);
    }
    
    /**
     * TODO: 学生实现 - 从持久化存储加载配置
     */
    private ToggleConfig loadToggleConfig(String featureName) {
        try {
            String configJson = redisTemplate.opsForValue().get("feature_toggle:" + featureName);
            if (configJson != null) {
                return deserializeConfig(configJson);
            }
        } catch (Exception e) {
            log.warn("加载特性开关配置失败：{}，使用默认配置", featureName, e);
        }
        
        return new ToggleConfig();
    }
    
    /**
     * TODO: 学生实现 - 检查新系统健康状态
     */
    private void checkNewSystemHealth() {
        try {
            // TODO: 学生实现具体的健康检查逻辑
            // 例如：调用健康检查接口、检查错误率、检查响应时间等
            
            boolean healthy = performHealthCheck();
            
            if (healthy != newSystemHealthy) {
                log.info("新系统健康状态变化：{} -> {}", newSystemHealthy, healthy);
                newSystemHealthy = healthy;
            }
            
            lastHealthCheck = LocalDateTime.now();
            
        } catch (Exception e) {
            log.error("健康检查失败", e);
            newSystemHealthy = false;
        }
    }
    
    /**
     * TODO: 学生实现 - 执行实际的健康检查
     */
    private boolean performHealthCheck() {
        // TODO: 学生实现具体的健康检查逻辑
        // 实际实现中会检查：
        // 1. 新系统API响应时间
        // 2. 错误率统计
        // 3. 系统资源使用情况
        // 4. 数据库连接状态
        
        // 这里简化为随机模拟，学生需要实现真实的检查逻辑
        return new Random().nextInt(10) > 1; // 90%概率健康
    }
    
    /**
     * 初始化默认配置
     */
    private void initializeDefaultConfigs() {
        // new-order-service的默认配置
        ToggleConfig newOrderServiceConfig = new ToggleConfig();
        newOrderServiceConfig.enabled = true;
        newOrderServiceConfig.globalPercentage = 10; // 全局10%流量
        newOrderServiceConfig.userPercentage = 20;   // 用户维度20%流量
        newOrderServiceConfig.enabledScenarios = Set.of("single-item"); // 单品订单
        newOrderServiceConfig.enabledTimeStart = LocalTime.of(10, 0); // 10:00-18:00
        newOrderServiceConfig.enabledTimeEnd = LocalTime.of(18, 0);
        
        configCache.put("new-order-service", newOrderServiceConfig);
        
        log.info("特性开关默认配置已初始化");
    }
    
    // ============================================
    // TODO: 学生实现 - 序列化工具方法
    // ============================================
    
    private String serializeConfig(ToggleConfig config) {
        // TODO: 学生实现完整的JSON序列化，建议使用Jackson
        return String.format(
            "{\"enabled\":%b,\"globalPercentage\":%d,\"userPercentage\":%d}",
            config.enabled, config.globalPercentage, config.userPercentage
        );
    }
    
    private ToggleConfig deserializeConfig(String json) {
        // TODO: 学生实现完整的JSON反序列化
        ToggleConfig config = new ToggleConfig();
        if (json.contains("\"enabled\":true")) {
            config.enabled = true;
        }
        return config;
    }
    
    // ============================================
    // 管理接口方法
    // ============================================
    
    /**
     * 获取所有特性开关状态
     */
    public Map<String, ToggleConfig> getAllToggleStates() {
        return new HashMap<>(configCache);
    }
    
    /**
     * TODO: 学生实现 - 添加用户到白名单
     */
    public void addUserToWhitelist(String featureName, String userId) {
        ToggleConfig config = getToggleConfig(featureName);
        config.userWhitelist.add(userId);
        updateToggleConfig(featureName, config);
        
        log.info("用户{}已添加到特性{}的白名单", userId, featureName);
    }
    
    /**
     * TODO: 学生实现 - 调整全局百分比
     */
    public void adjustGlobalPercentage(String featureName, int percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("百分比必须在0-100之间");
        }
        
        ToggleConfig config = getToggleConfig(featureName);
        int oldPercentage = config.globalPercentage;
        config.globalPercentage = percentage;
        updateToggleConfig(featureName, config);
        
        log.info("特性{}的全局百分比已从{}调整为{}", featureName, oldPercentage, percentage);
    }
    
    /**
     * 特性开关配置类
     */
    public static class ToggleConfig {
        public boolean enabled = false;
        public int globalPercentage = 0;     // 全局百分比 0-100
        public int userPercentage = 0;       // 用户百分比 0-100
        public Set<String> userWhitelist = new HashSet<>();    // 用户白名单
        public Set<String> userBlacklist = new HashSet<>();    // 用户黑名单
        public Set<String> enabledScenarios = new HashSet<>(); // 启用的业务场景
        public LocalTime enabledTimeStart;   // 启用时间窗口开始
        public LocalTime enabledTimeEnd;     // 启用时间窗口结束
        public String disableReason;         // 禁用原因
        public LocalDateTime lastUpdated = LocalDateTime.now(); // 最后更新时间
    }
}