-- ======================================================
-- Event Sourcing 事件存储数据库表结构
-- ======================================================

-- 创建全局事件位置序列
CREATE SEQUENCE IF NOT EXISTS event_store_position_seq
    START WITH 1
    INCREMENT BY 1
    NO MAXVALUE
    CACHE 100;

-- 创建事件存储表
CREATE TABLE IF NOT EXISTS event_store (
    -- 事件唯一标识
    id BIGSERIAL PRIMARY KEY,
    
    -- 聚合根标识
    aggregate_id VARCHAR(255) NOT NULL,
    
    -- 聚合类型
    aggregate_type VARCHAR(100) NOT NULL DEFAULT 'Unknown',
    
    -- 事件类型
    event_type VARCHAR(255) NOT NULL,
    
    -- 事件数据（JSON格式）
    event_data JSONB NOT NULL,
    
    -- 事件在聚合内的版本号
    event_version INTEGER NOT NULL,
    
    -- 全局事件位置（用于事件流）
    global_position BIGINT NOT NULL DEFAULT nextval('event_store_position_seq'),
    
    -- 事件创建时间
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- 事件发起者
    initiated_by VARCHAR(255),
    
    -- 关联ID（用于业务流程追踪）
    correlation_id VARCHAR(255),
    
    -- 因果ID（引起此事件的原因）
    causation_id VARCHAR(255),
    
    -- 事件元数据
    metadata JSONB DEFAULT '{}'::jsonb,
    
    -- 确保聚合内事件版本唯一
    CONSTRAINT uk_aggregate_version UNIQUE (aggregate_id, event_version)
);

-- 创建索引优化查询性能
CREATE INDEX IF NOT EXISTS idx_event_store_aggregate 
    ON event_store(aggregate_id, event_version);

CREATE INDEX IF NOT EXISTS idx_event_store_global_position 
    ON event_store(global_position);

CREATE INDEX IF NOT EXISTS idx_event_store_event_type 
    ON event_store(event_type);

CREATE INDEX IF NOT EXISTS idx_event_store_created_at 
    ON event_store(created_at);

CREATE INDEX IF NOT EXISTS idx_event_store_correlation 
    ON event_store(correlation_id) 
    WHERE correlation_id IS NOT NULL;

-- 创建聚合版本表（用于乐观锁）
CREATE TABLE IF NOT EXISTS aggregate_versions (
    aggregate_id VARCHAR(255) PRIMARY KEY,
    aggregate_type VARCHAR(100) NOT NULL,
    current_version INTEGER NOT NULL DEFAULT -1,
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建聚合快照表
CREATE TABLE IF NOT EXISTS aggregate_snapshots (
    id BIGSERIAL PRIMARY KEY,
    aggregate_id VARCHAR(255) NOT NULL,
    aggregate_type VARCHAR(100) NOT NULL,
    snapshot_version INTEGER NOT NULL,
    snapshot_data JSONB NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- 确保每个聚合在同一版本只有一个快照
    CONSTRAINT uk_snapshot_version UNIQUE (aggregate_id, snapshot_version)
);

-- 快照表索引
CREATE INDEX IF NOT EXISTS idx_snapshots_aggregate 
    ON aggregate_snapshots(aggregate_id, snapshot_version DESC);

-- 插入注释
COMMENT ON TABLE event_store IS '事件存储表 - 存储所有领域事件';
COMMENT ON COLUMN event_store.aggregate_id IS '聚合根唯一标识';
COMMENT ON COLUMN event_store.event_type IS '事件类型，如DeviceRegistered';
COMMENT ON COLUMN event_store.event_data IS '事件业务数据，JSON格式';
COMMENT ON COLUMN event_store.event_version IS '事件在聚合内的版本号，用于乐观锁';
COMMENT ON COLUMN event_store.global_position IS '全局事件位置，用于事件流处理';

COMMENT ON TABLE aggregate_versions IS '聚合版本表 - 用于乐观并发控制';
COMMENT ON TABLE aggregate_snapshots IS '聚合快照表 - 优化聚合重建性能';

-- 创建更新聚合版本的函数
CREATE OR REPLACE FUNCTION update_aggregate_version()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO aggregate_versions (aggregate_id, aggregate_type, current_version)
    VALUES (NEW.aggregate_id, NEW.aggregate_type, NEW.event_version)
    ON CONFLICT (aggregate_id) 
    DO UPDATE SET 
        current_version = NEW.event_version,
        last_updated = CURRENT_TIMESTAMP;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 创建触发器自动更新聚合版本
CREATE TRIGGER trigger_update_aggregate_version
    AFTER INSERT ON event_store
    FOR EACH ROW
    EXECUTE FUNCTION update_aggregate_version();