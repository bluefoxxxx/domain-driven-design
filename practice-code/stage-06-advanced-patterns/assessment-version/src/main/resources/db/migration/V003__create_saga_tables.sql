-- ======================================================
-- Saga 模式相关数据库表结构
-- ======================================================

-- Saga实例表
CREATE TABLE IF NOT EXISTS saga_instances (
    -- Saga唯一标识
    saga_id VARCHAR(255) PRIMARY KEY,
    
    -- Saga类型
    saga_type VARCHAR(100) NOT NULL,
    
    -- Saga状态
    saga_status VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    
    -- 当前执行步骤
    current_step VARCHAR(100),
    current_step_index INTEGER DEFAULT 0,
    total_steps INTEGER DEFAULT 0,
    
    -- Saga数据（JSON格式）
    saga_data JSONB NOT NULL DEFAULT '{}'::jsonb,
    
    -- 执行历史
    execution_history JSONB DEFAULT '[]'::jsonb,
    
    -- 时间信息
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    timeout_at TIMESTAMP WITH TIME ZONE,
    
    -- 业务相关
    business_key VARCHAR(255),
    correlation_id VARCHAR(255),
    initiated_by VARCHAR(255),
    
    -- 重试信息
    retry_count INTEGER DEFAULT 0,
    max_retries INTEGER DEFAULT 3,
    last_error TEXT,
    
    -- 补偿信息
    compensation_required BOOLEAN DEFAULT false,
    compensation_completed BOOLEAN DEFAULT false
);

-- Saga实例索引
CREATE INDEX IF NOT EXISTS idx_saga_instances_type_status 
    ON saga_instances(saga_type, saga_status);

CREATE INDEX IF NOT EXISTS idx_saga_instances_status 
    ON saga_instances(saga_status);

CREATE INDEX IF NOT EXISTS idx_saga_instances_timeout 
    ON saga_instances(timeout_at) 
    WHERE timeout_at IS NOT NULL AND saga_status IN ('RUNNING', 'COMPENSATING');

CREATE INDEX IF NOT EXISTS idx_saga_instances_business_key 
    ON saga_instances(business_key) 
    WHERE business_key IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_saga_instances_correlation 
    ON saga_instances(correlation_id) 
    WHERE correlation_id IS NOT NULL;

-- Saga步骤执行记录表
CREATE TABLE IF NOT EXISTS saga_step_executions (
    id BIGSERIAL PRIMARY KEY,
    
    -- 关联的Saga
    saga_id VARCHAR(255) NOT NULL,
    
    -- 步骤信息
    step_name VARCHAR(100) NOT NULL,
    step_index INTEGER NOT NULL,
    step_type VARCHAR(50) NOT NULL, -- COMMAND, QUERY, COMPENSATION
    
    -- 执行状态
    execution_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    
    -- 执行数据
    input_data JSONB,
    output_data JSONB,
    error_data JSONB,
    
    -- 时间信息
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    execution_duration_ms BIGINT,
    
    -- 重试信息
    attempt_number INTEGER DEFAULT 1,
    max_attempts INTEGER DEFAULT 3,
    next_retry_at TIMESTAMP WITH TIME ZONE,
    
    -- 补偿信息
    compensation_step_name VARCHAR(100),
    requires_compensation BOOLEAN DEFAULT false,
    compensation_completed BOOLEAN DEFAULT false,
    
    FOREIGN KEY (saga_id) REFERENCES saga_instances(saga_id) ON DELETE CASCADE
);

-- Saga步骤执行索引
CREATE INDEX IF NOT EXISTS idx_saga_steps_saga_id 
    ON saga_step_executions(saga_id, step_index);

CREATE INDEX IF NOT EXISTS idx_saga_steps_status 
    ON saga_step_executions(execution_status);

CREATE INDEX IF NOT EXISTS idx_saga_steps_retry 
    ON saga_step_executions(next_retry_at) 
    WHERE next_retry_at IS NOT NULL;

-- Saga定义表（可选，用于动态Saga配置）
CREATE TABLE IF NOT EXISTS saga_definitions (
    saga_type VARCHAR(100) PRIMARY KEY,
    
    -- 定义信息
    display_name VARCHAR(200) NOT NULL,
    description TEXT,
    version VARCHAR(20) DEFAULT '1.0',
    
    -- 配置信息
    definition_data JSONB NOT NULL,
    timeout_seconds INTEGER DEFAULT 3600,
    max_retries INTEGER DEFAULT 3,
    
    -- 状态信息
    is_active BOOLEAN DEFAULT true,
    
    -- 审计信息
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(255)
);

-- 分布式锁表（用于Saga协调）
CREATE TABLE IF NOT EXISTS distributed_locks (
    lock_key VARCHAR(255) PRIMARY KEY,
    
    -- 锁信息
    owner_id VARCHAR(255) NOT NULL,
    acquired_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    
    -- 锁数据
    lock_data JSONB DEFAULT '{}'::jsonb,
    
    -- 元信息
    lock_type VARCHAR(50) DEFAULT 'SAGA',
    description VARCHAR(500)
);

-- 分布式锁索引
CREATE INDEX IF NOT EXISTS idx_distributed_locks_expires 
    ON distributed_locks(expires_at);

CREATE INDEX IF NOT EXISTS idx_distributed_locks_owner 
    ON distributed_locks(owner_id);

-- 创建清理过期锁的函数
CREATE OR REPLACE FUNCTION cleanup_expired_locks()
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER;
BEGIN
    DELETE FROM distributed_locks 
    WHERE expires_at < CURRENT_TIMESTAMP;
    
    GET DIAGNOSTICS deleted_count = ROW_COUNT;
    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

-- Saga事件表（记录Saga生命周期事件）
CREATE TABLE IF NOT EXISTS saga_events (
    id BIGSERIAL PRIMARY KEY,
    
    -- Saga信息
    saga_id VARCHAR(255) NOT NULL,
    saga_type VARCHAR(100) NOT NULL,
    
    -- 事件信息
    event_type VARCHAR(50) NOT NULL, -- STARTED, STEP_COMPLETED, STEP_FAILED, COMPLETED, FAILED, COMPENSATED
    event_data JSONB DEFAULT '{}'::jsonb,
    
    -- 步骤信息（如果相关）
    related_step VARCHAR(100),
    
    -- 时间信息
    occurred_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- 执行上下文
    execution_context JSONB DEFAULT '{}'::jsonb,
    
    FOREIGN KEY (saga_id) REFERENCES saga_instances(saga_id) ON DELETE CASCADE
);

-- Saga事件索引
CREATE INDEX IF NOT EXISTS idx_saga_events_saga_id 
    ON saga_events(saga_id, occurred_at DESC);

CREATE INDEX IF NOT EXISTS idx_saga_events_type 
    ON saga_events(event_type, occurred_at DESC);

-- 创建Saga状态更新触发器
CREATE OR REPLACE FUNCTION update_saga_last_updated()
RETURNS TRIGGER AS $$
BEGIN
    NEW.last_updated = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_saga_instances_updated
    BEFORE UPDATE ON saga_instances
    FOR EACH ROW
    EXECUTE FUNCTION update_saga_last_updated();

-- 添加表注释
COMMENT ON TABLE saga_instances IS 'Saga实例表 - 存储长时间运行的业务流程状态';
COMMENT ON TABLE saga_step_executions IS 'Saga步骤执行记录 - 跟踪每个步骤的执行状态';
COMMENT ON TABLE saga_definitions IS 'Saga定义表 - 存储Saga流程的配置信息';
COMMENT ON TABLE distributed_locks IS '分布式锁表 - 确保Saga执行的互斥性';
COMMENT ON TABLE saga_events IS 'Saga事件表 - 记录Saga生命周期的所有事件';

-- 创建Saga统计视图
CREATE OR REPLACE VIEW saga_statistics_view AS
SELECT 
    saga_type,
    COUNT(*) as total_sagas,
    COUNT(*) FILTER (WHERE saga_status = 'COMPLETED') as completed_sagas,
    COUNT(*) FILTER (WHERE saga_status = 'FAILED') as failed_sagas,
    COUNT(*) FILTER (WHERE saga_status = 'COMPENSATED') as compensated_sagas,
    COUNT(*) FILTER (WHERE saga_status = 'RUNNING') as running_sagas,
    AVG(EXTRACT(EPOCH FROM (completed_at - started_at))) FILTER (WHERE completed_at IS NOT NULL) as avg_duration_seconds,
    MAX(retry_count) as max_retries_used
FROM saga_instances 
GROUP BY saga_type;