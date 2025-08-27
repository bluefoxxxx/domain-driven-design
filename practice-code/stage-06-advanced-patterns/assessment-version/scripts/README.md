# 启动脚本说明

## 概述

本目录包含智能制造系统的启动和管理脚本，用于简化开发环境的搭建和应用的运行管理。

## 脚本列表

### 1. start-dev.sh - 开发环境启动脚本

启动开发所需的所有基础服务（PostgreSQL、Redis、Kafka等）。

```bash
# 基础启动
./scripts/start-dev.sh

# 清理并重新启动
./scripts/start-dev.sh --clean

# 启动并包含管理界面
./scripts/start-dev.sh --with-admin

# 查看帮助
./scripts/start-dev.sh --help
```

**启动的服务：**
- PostgreSQL (端口: 5432)
- Redis (端口: 6379) 
- Kafka (端口: 9092)
- Zookeeper (端口: 2181)

**管理界面（使用--with-admin时）：**
- Kafka UI: http://localhost:8080
- Redis Insight: http://localhost:8001
- pgAdmin: http://localhost:5050

### 2. stop-dev.sh - 开发环境停止脚本

停止所有开发环境服务。

```bash
# 仅停止服务
./scripts/stop-dev.sh

# 停止并移除容器
./scripts/stop-dev.sh --remove-containers

# 完全清理（包括数据）
./scripts/stop-dev.sh --clean-all

# 查看帮助
./scripts/stop-dev.sh --help
```

### 3. start-app.sh - 应用启动脚本

启动Spring Boot应用。

```bash
# 基础启动
./scripts/start-app.sh

# 指定配置文件和端口
./scripts/start-app.sh --profile prod --port 9090

# 构建并后台启动
./scripts/start-app.sh --build --background

# 查看帮助
./scripts/start-app.sh --help
```

**启动参数：**
- `--profile`: Spring配置文件 (默认: dev)
- `--port`: 应用端口 (默认: 8080)
- `--jmx-port`: JMX端口 (默认: 9999)
- `--build`: 启动前构建应用
- `--background`: 后台运行
- `--java-opts`: 额外JVM参数

### 4. stop-app.sh - 应用停止脚本

停止Spring Boot应用。

```bash
# 优雅停止
./scripts/stop-app.sh

# 强制停止
./scripts/stop-app.sh --force

# 停止并清理日志
./scripts/stop-app.sh --clean-all

# 查看帮助
./scripts/stop-app.sh --help
```

## 使用流程

### 完整启动流程

1. **准备环境配置**
   ```bash
   # 复制环境变量配置
   cp .env.example .env
   # 根据需要修改 .env 文件
   ```

2. **启动基础服务**
   ```bash
   # 启动数据库、缓存、消息队列等
   ./scripts/start-dev.sh --with-admin
   ```

3. **构建并启动应用**
   ```bash
   # 构建并启动应用
   ./scripts/start-app.sh --build --background
   ```

4. **验证启动状态**
   ```bash
   # 检查应用健康状态
   curl http://localhost:8080/actuator/health
   ```

### 完整停止流程

1. **停止应用**
   ```bash
   ./scripts/stop-app.sh
   ```

2. **停止基础服务**
   ```bash
   ./scripts/stop-dev.sh
   ```

## 配置文件

### .env.example
环境变量配置模板，包含：
- 数据库连接配置
- Redis配置
- Kafka配置
- 业务参数配置

### docker-compose.yml
Docker Compose配置，定义了所有基础服务的容器配置。

### config/redis.conf
Redis服务配置文件。

### scripts/init-db.sql
数据库初始化SQL脚本。

## 端口占用

| 服务 | 默认端口 | 说明 |
|------|---------|------|
| 应用 | 8080 | Spring Boot应用 |
| PostgreSQL | 5432 | 数据库 |
| Redis | 6379 | 缓存 |
| Kafka | 9092 | 消息队列 |
| Zookeeper | 2181 | Kafka依赖 |
| JMX | 9999 | 应用监控 |
| Kafka UI | 8080 | Kafka管理界面 |
| Redis Insight | 8001 | Redis管理界面 |
| pgAdmin | 5050 | PostgreSQL管理界面 |

## 故障排除

### 常见问题

1. **端口冲突**
   ```bash
   # 检查端口占用
   netstat -tlnp | grep :8080
   lsof -i :8080
   ```

2. **Docker权限问题**
   ```bash
   # 将用户添加到docker组
   sudo usermod -aG docker $USER
   # 重新登录或使用
   newgrp docker
   ```

3. **Java版本不符**
   ```bash
   # 检查Java版本
   java -version
   # 需要Java 21或更高版本
   ```

4. **服务启动失败**
   ```bash
   # 查看容器日志
   docker-compose logs [服务名]
   
   # 查看应用日志
   tail -f logs/application.log
   ```

### 日志位置

- 应用日志: `logs/application.log`
- GC日志: `logs/gc.log`
- Docker服务日志: `docker-compose logs [服务名]`

## 开发建议

### 日常开发流程

1. **启动开发环境**
   ```bash
   ./scripts/start-dev.sh
   ```

2. **使用IDE启动应用**
   - 在IDE中直接运行主类
   - 或使用脚本: `./scripts/start-app.sh --profile dev`

3. **停止环境**
   ```bash
   # 停止应用（如果使用脚本启动）
   ./scripts/stop-app.sh
   
   # 保留基础服务继续运行，或停止：
   ./scripts/stop-dev.sh
   ```

### 性能调优

1. **JVM参数调优**
   ```bash
   ./scripts/start-app.sh --java-opts "-Xms1g -Xmx2g -XX:+UseG1GC"
   ```

2. **监控应用性能**
   - JMX端口: http://localhost:9999
   - 健康检查: http://localhost:8080/actuator/health
   - 指标监控: http://localhost:8080/actuator/metrics

## 注意事项

1. **脚本权限**: 确保所有脚本具有执行权限 (`chmod +x scripts/*.sh`)
2. **环境依赖**: 确保安装了Docker、Docker Compose、Java 21+
3. **数据持久化**: Docker数据卷会保持数据持久化，使用`--clean-data`参数才会删除
4. **安全配置**: 生产环境请修改默认密码和密钥