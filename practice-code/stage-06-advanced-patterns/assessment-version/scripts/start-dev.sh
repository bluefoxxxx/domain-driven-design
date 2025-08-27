#!/bin/bash

# ======================================================
# 智能制造系统 - 开发环境启动脚本
# ======================================================
#
# 用途：启动开发环境所需的所有基础服务
# 包括：PostgreSQL, Redis, Kafka, 管理界面等
#
# TODO: 完善开发环境启动脚本
# 1. 检查Docker环境
# 2. 启动基础服务
# 3. 初始化数据库
# 4. 创建Kafka主题
# 5. 验证服务状态

set -e  # 遇到错误立即退出

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查命令是否存在
check_command() {
    if ! command -v $1 &> /dev/null; then
        log_error "$1 命令未找到，请先安装 $1"
        exit 1
    fi
}

# 检查Docker环境
check_docker() {
    log_info "检查Docker环境..."
    
    check_command "docker"
    check_command "docker-compose"
    
    # 检查Docker守护进程是否运行
    if ! docker info >/dev/null 2>&1; then
        log_error "Docker守护进程未运行，请启动Docker"
        exit 1
    fi
    
    log_success "Docker环境检查通过"
}

# 清理已存在的容器（如果需要）
cleanup_containers() {
    if [[ "$1" == "--clean" ]]; then
        log_warning "清理现有容器..."
        docker-compose -f docker-compose.yml down -v --remove-orphans
        log_success "容器清理完成"
    fi
}

# 启动基础服务
start_services() {
    log_info "启动基础服务..."
    
    # 拉取最新镜像
    log_info "拉取Docker镜像..."
    docker-compose -f docker-compose.yml pull
    
    # 启动服务（后台运行）
    log_info "启动服务容器..."
    docker-compose -f docker-compose.yml up -d postgres redis zookeeper kafka
    
    log_success "基础服务启动中..."
}

# 等待服务就绪
wait_for_services() {
    log_info "等待服务就绪..."
    
    local max_attempts=60
    local attempt=0
    
    while [ $attempt -lt $max_attempts ]; do
        local all_healthy=true
        
        # 检查PostgreSQL
        if ! docker exec manufacturing-postgres pg_isready -U manufacturing_user -d manufacturing_db >/dev/null 2>&1; then
            all_healthy=false
        fi
        
        # 检查Redis
        if ! docker exec manufacturing-redis redis-cli -a manufacturing_redis_pass ping >/dev/null 2>&1; then
            all_healthy=false
        fi
        
        # 检查Kafka
        if ! docker exec manufacturing-kafka kafka-broker-api-versions --bootstrap-server=localhost:9092 >/dev/null 2>&1; then
            all_healthy=false
        fi
        
        if [ "$all_healthy" = true ]; then
            log_success "所有服务已就绪"
            return 0
        fi
        
        echo -n "."
        sleep 2
        ((attempt++))
    done
    
    log_error "服务启动超时，请检查日志"
    docker-compose -f docker-compose.yml logs
    return 1
}

# 初始化数据库
init_database() {
    log_info "初始化数据库..."
    
    # TODO: 运行Flyway数据库迁移
    # 这里可以添加数据库初始化脚本
    
    # 检查数据库连接
    if docker exec manufacturing-postgres psql -U manufacturing_user -d manufacturing_db -c "SELECT 1;" >/dev/null 2>&1; then
        log_success "数据库连接正常"
    else
        log_error "数据库连接失败"
        return 1
    fi
}

# 创建Kafka主题
create_kafka_topics() {
    log_info "创建Kafka主题..."
    
    local topics=("device-events" "production-events" "quality-events" "saga-events")
    
    for topic in "${topics[@]}"; do
        log_info "创建主题: $topic"
        docker exec manufacturing-kafka kafka-topics --create \
            --bootstrap-server localhost:9092 \
            --topic $topic \
            --partitions 3 \
            --replication-factor 1 \
            --if-not-exists
    done
    
    log_success "Kafka主题创建完成"
}

# 启动管理界面（可选）
start_admin_tools() {
    if [[ "$1" == "--with-admin" ]]; then
        log_info "启动管理界面..."
        docker-compose -f docker-compose.yml up -d kafka-ui redis-insight pgadmin
        log_success "管理界面启动中..."
        
        echo
        log_info "管理界面访问地址:"
        log_info "  - Kafka UI:      http://localhost:8080"
        log_info "  - Redis Insight: http://localhost:8001"
        log_info "  - pgAdmin:       http://localhost:5050"
        log_info "    用户名: admin@manufacturing.local"
        log_info "    密码: admin123"
    fi
}

# 显示服务状态
show_status() {
    log_info "服务状态:"
    docker-compose -f docker-compose.yml ps
    
    echo
    log_info "服务连接信息:"
    log_info "  - PostgreSQL: localhost:5432"
    log_info "    数据库: manufacturing_db"
    log_info "    用户: manufacturing_user"
    log_info "    密码: manufacturing_pass"
    log_info ""
    log_info "  - Redis: localhost:6379"
    log_info "    密码: manufacturing_redis_pass"
    log_info ""
    log_info "  - Kafka: localhost:9092"
    log_info "    主题: device-events, production-events, quality-events, saga-events"
}

# 主函数
main() {
    echo "======================================================="
    echo "智能制造系统 - 开发环境启动脚本"
    echo "======================================================="
    
    local clean_mode=false
    local with_admin=false
    
    # 解析参数
    while [[ $# -gt 0 ]]; do
        case $1 in
            --clean)
                clean_mode=true
                shift
                ;;
            --with-admin)
                with_admin=true
                shift
                ;;
            --help)
                echo "用法: $0 [选项]"
                echo ""
                echo "选项:"
                echo "  --clean      清理现有容器后重新启动"
                echo "  --with-admin 同时启动管理界面"
                echo "  --help       显示帮助信息"
                exit 0
                ;;
            *)
                log_error "未知参数: $1"
                exit 1
                ;;
        esac
    done
    
    # 执行启动流程
    check_docker
    
    if [ "$clean_mode" = true ]; then
        cleanup_containers --clean
    fi
    
    start_services
    wait_for_services
    init_database
    create_kafka_topics
    
    if [ "$with_admin" = true ]; then
        start_admin_tools --with-admin
    fi
    
    show_status
    
    echo
    log_success "开发环境启动完成！"
    log_info "使用 './scripts/stop-dev.sh' 停止服务"
    log_info "使用 'docker-compose logs -f [服务名]' 查看日志"
}

# 执行主函数
main "$@"