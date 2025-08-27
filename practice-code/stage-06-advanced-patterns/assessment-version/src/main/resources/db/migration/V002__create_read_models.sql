-- ======================================================
-- CQRS 读模型数据库表结构
-- ======================================================

-- 设备状态视图表
CREATE TABLE IF NOT EXISTS device_status_view (
    -- 设备ID（主键）
    device_id VARCHAR(255) PRIMARY KEY,
    
    -- 设备基本信息
    device_name VARCHAR(200) NOT NULL,
    device_type VARCHAR(50) NOT NULL,
    manufacturer VARCHAR(100),
    model VARCHAR(100),
    
    -- 当前状态信息
    current_status VARCHAR(20) NOT NULL,
    previous_status VARCHAR(20),
    status_changed_at TIMESTAMP WITH TIME ZONE,
    
    -- 位置信息
    location VARCHAR(200),
    
    -- 维护信息
    last_maintenance_date TIMESTAMP WITH TIME ZONE,
    next_maintenance_date TIMESTAMP WITH TIME ZONE,
    maintenance_interval_hours INTEGER DEFAULT 168,
    
    -- 运行统计
    total_runtime_hours DECIMAL(10,2) DEFAULT 0.0,
    error_count_today INTEGER DEFAULT 0,
    error_count_total INTEGER DEFAULT 0,
    
    -- 效率指标
    efficiency_score DECIMAL(5,2) DEFAULT 100.00,
    performance_rating VARCHAR(20) DEFAULT 'NORMAL',
    
    -- 状态标识
    is_online BOOLEAN DEFAULT true,
    is_critical_device BOOLEAN DEFAULT false,
    requires_attention BOOLEAN DEFAULT false,
    
    -- 审计信息
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(255)
);

-- 设备状态视图索引
CREATE INDEX IF NOT EXISTS idx_device_status_current_status 
    ON device_status_view(current_status);

CREATE INDEX IF NOT EXISTS idx_device_status_type 
    ON device_status_view(device_type);

CREATE INDEX IF NOT EXISTS idx_device_status_location 
    ON device_status_view(location);

CREATE INDEX IF NOT EXISTS idx_device_status_efficiency 
    ON device_status_view(efficiency_score DESC);

CREATE INDEX IF NOT EXISTS idx_device_status_maintenance 
    ON device_status_view(next_maintenance_date) 
    WHERE next_maintenance_date IS NOT NULL;

-- 生产进度视图表
CREATE TABLE IF NOT EXISTS production_progress_view (
    -- 生产订单ID（主键）
    production_order_id VARCHAR(255) PRIMARY KEY,
    
    -- 产品信息
    product_id VARCHAR(255) NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    product_category VARCHAR(100),
    
    -- 数量信息
    target_quantity INTEGER NOT NULL,
    completed_quantity INTEGER DEFAULT 0,
    defective_quantity INTEGER DEFAULT 0,
    in_progress_quantity INTEGER DEFAULT 0,
    
    -- 进度信息
    progress_percentage DECIMAL(5,2) DEFAULT 0.00,
    current_stage VARCHAR(100),
    total_stages INTEGER DEFAULT 1,
    completed_stages INTEGER DEFAULT 0,
    
    -- 时间信息
    planned_start_time TIMESTAMP WITH TIME ZONE,
    actual_start_time TIMESTAMP WITH TIME ZONE,
    estimated_completion_time TIMESTAMP WITH TIME ZONE,
    actual_completion_time TIMESTAMP WITH TIME ZONE,
    
    -- 资源分配
    assigned_devices JSONB DEFAULT '[]'::jsonb,
    assigned_workers JSONB DEFAULT '[]'::jsonb,
    allocated_materials JSONB DEFAULT '[]'::jsonb,
    
    -- 质量指标
    quality_score DECIMAL(5,2) DEFAULT 0.00,
    defective_rate DECIMAL(5,2) DEFAULT 0.00,
    
    -- 成本信息
    estimated_cost DECIMAL(12,2),
    actual_cost DECIMAL(12,2) DEFAULT 0.00,
    
    -- 状态信息
    order_status VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    priority_level VARCHAR(20) DEFAULT 'NORMAL',
    is_delayed BOOLEAN DEFAULT false,
    is_urgent BOOLEAN DEFAULT false,
    
    -- 审计信息
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

-- 生产进度视图索引
CREATE INDEX IF NOT EXISTS idx_production_order_status 
    ON production_progress_view(order_status);

CREATE INDEX IF NOT EXISTS idx_production_priority 
    ON production_progress_view(priority_level);

CREATE INDEX IF NOT EXISTS idx_production_completion_time 
    ON production_progress_view(estimated_completion_time);

CREATE INDEX IF NOT EXISTS idx_production_progress 
    ON production_progress_view(progress_percentage);

CREATE INDEX IF NOT EXISTS idx_production_delayed 
    ON production_progress_view(is_delayed) 
    WHERE is_delayed = true;

-- 质量统计视图表
CREATE TABLE IF NOT EXISTS quality_statistics_view (
    id BIGSERIAL PRIMARY KEY,
    
    -- 统计维度
    statistics_date DATE NOT NULL,
    product_category VARCHAR(100),
    device_type VARCHAR(50),
    
    -- 质量指标
    total_inspections INTEGER DEFAULT 0,
    passed_inspections INTEGER DEFAULT 0,
    failed_inspections INTEGER DEFAULT 0,
    pass_rate DECIMAL(5,2) DEFAULT 0.00,
    
    -- 缺陷统计
    critical_defects INTEGER DEFAULT 0,
    major_defects INTEGER DEFAULT 0,
    minor_defects INTEGER DEFAULT 0,
    
    -- 质量评分
    average_quality_score DECIMAL(5,2) DEFAULT 0.00,
    quality_trend VARCHAR(20) DEFAULT 'STABLE',
    
    -- 审计信息
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 质量统计索引
CREATE UNIQUE INDEX IF NOT EXISTS uk_quality_stats_dimension 
    ON quality_statistics_view(statistics_date, COALESCE(product_category, ''), COALESCE(device_type, ''));

CREATE INDEX IF NOT EXISTS idx_quality_stats_date 
    ON quality_statistics_view(statistics_date DESC);

-- 系统性能监控视图表
CREATE TABLE IF NOT EXISTS system_performance_view (
    id BIGSERIAL PRIMARY KEY,
    
    -- 时间维度
    measurement_time TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    time_bucket VARCHAR(20) NOT NULL, -- MINUTE, HOUR, DAY
    
    -- 命令处理性能
    total_commands INTEGER DEFAULT 0,
    successful_commands INTEGER DEFAULT 0,
    failed_commands INTEGER DEFAULT 0,
    avg_command_response_time_ms DECIMAL(10,2) DEFAULT 0.00,
    max_command_response_time_ms DECIMAL(10,2) DEFAULT 0.00,
    
    -- 查询处理性能
    total_queries INTEGER DEFAULT 0,
    cache_hits INTEGER DEFAULT 0,
    cache_misses INTEGER DEFAULT 0,
    cache_hit_rate DECIMAL(5,2) DEFAULT 0.00,
    avg_query_response_time_ms DECIMAL(10,2) DEFAULT 0.00,
    
    -- 事件处理性能
    total_events_processed INTEGER DEFAULT 0,
    events_processing_errors INTEGER DEFAULT 0,
    avg_event_processing_time_ms DECIMAL(10,2) DEFAULT 0.00,
    
    -- 系统负载
    active_connections INTEGER DEFAULT 0,
    cpu_usage_percentage DECIMAL(5,2) DEFAULT 0.00,
    memory_usage_percentage DECIMAL(5,2) DEFAULT 0.00
);

-- 性能监控索引
CREATE INDEX IF NOT EXISTS idx_system_performance_time 
    ON system_performance_view(measurement_time DESC);

CREATE INDEX IF NOT EXISTS idx_system_performance_bucket 
    ON system_performance_view(time_bucket, measurement_time DESC);

-- 添加表注释
COMMENT ON TABLE device_status_view IS 'CQRS设备状态读模型 - 优化设备查询性能';
COMMENT ON TABLE production_progress_view IS 'CQRS生产进度读模型 - 生产订单状态追踪';
COMMENT ON TABLE quality_statistics_view IS 'CQRS质量统计读模型 - 质量指标分析';
COMMENT ON TABLE system_performance_view IS 'CQRS系统性能监控读模型 - 系统性能指标';