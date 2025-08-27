-- ======================================================
-- 智能制造系统 - 数据库初始化脚本
-- ======================================================
--
-- 用途：初始化PostgreSQL数据库，创建用户、数据库和基础配置
--
-- TODO: 完善数据库初始化
-- 1. 创建必要的数据库和用户
-- 2. 设置权限和配置
-- 3. 创建基础扩展

-- 创建开发环境数据库
CREATE DATABASE manufacturing_dev
    WITH OWNER = manufacturing_user
         ENCODING = 'UTF8'
         LC_COLLATE = 'en_US.utf8'
         LC_CTYPE = 'en_US.utf8'
         TEMPLATE = template0;

-- 创建测试环境数据库  
CREATE DATABASE manufacturing_test
    WITH OWNER = manufacturing_user
         ENCODING = 'UTF8'
         LC_COLLATE = 'en_US.utf8'
         LC_CTYPE = 'en_US.utf8'
         TEMPLATE = template0;

-- 授予用户权限
GRANT ALL PRIVILEGES ON DATABASE manufacturing_db TO manufacturing_user;
GRANT ALL PRIVILEGES ON DATABASE manufacturing_dev TO manufacturing_user;
GRANT ALL PRIVILEGES ON DATABASE manufacturing_test TO manufacturing_user;

-- 连接到主数据库进行后续设置
\c manufacturing_db manufacturing_user;

-- 创建必要的扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_stat_statements";

-- 创建审计触发器函数（用于跟踪数据变更）
CREATE OR REPLACE FUNCTION audit_trigger_function()
RETURNS TRIGGER AS $$
BEGIN
    -- TODO: 实现审计逻辑
    -- 这里可以添加通用的审计逻辑
    IF TG_OP = 'INSERT' THEN
        NEW.created_at = COALESCE(NEW.created_at, CURRENT_TIMESTAMP);
        NEW.last_updated = COALESCE(NEW.last_updated, CURRENT_TIMESTAMP);
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        NEW.last_updated = CURRENT_TIMESTAMP;
        RETURN NEW;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- 设置数据库参数优化
ALTER SYSTEM SET shared_preload_libraries = 'pg_stat_statements';
ALTER SYSTEM SET max_connections = 200;
ALTER SYSTEM SET shared_buffers = '256MB';
ALTER SYSTEM SET effective_cache_size = '1GB';
ALTER SYSTEM SET maintenance_work_mem = '64MB';
ALTER SYSTEM SET checkpoint_completion_target = 0.9;
ALTER SYSTEM SET wal_buffers = '16MB';
ALTER SYSTEM SET default_statistics_target = 100;

-- 创建开发环境数据
\c manufacturing_dev manufacturing_user;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 创建测试环境数据
\c manufacturing_test manufacturing_user;  
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 插入初始化完成标记
\c manufacturing_db manufacturing_user;
CREATE TABLE IF NOT EXISTS _initialization_log (
    id SERIAL PRIMARY KEY,
    script_name VARCHAR(255) NOT NULL,
    executed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    description TEXT
);

INSERT INTO _initialization_log (script_name, description)
VALUES ('init-db.sql', '数据库初始化脚本执行完成');

-- 输出初始化完成信息
SELECT 'Database initialization completed successfully' AS status;