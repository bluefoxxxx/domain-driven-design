#!/bin/bash

# ======================================================
# 智能制造系统 - 开发环境停止脚本
# ======================================================
#
# 用途：停止开发环境的所有服务
#
# TODO: 完善开发环境停止脚本
# 1. 优雅停止所有服务
# 2. 清理临时资源
# 3. 提供数据保留选项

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

# 停止所有服务
stop_services() {
    log_info "停止所有服务..."
    
    if docker-compose -f docker-compose.yml ps -q | grep -q .; then
        docker-compose -f docker-compose.yml stop
        log_success "服务停止完成"
    else
        log_warning "没有运行中的服务"
    fi
}

# 移除容器
remove_containers() {
    if [[ "$1" == "--remove-containers" ]]; then
        log_warning "移除容器..."
        docker-compose -f docker-compose.yml down --remove-orphans
        log_success "容器移除完成"
    fi
}

# 清理数据卷
cleanup_volumes() {
    if [[ "$1" == "--clean-data" ]]; then
        log_warning "清理数据卷（这将删除所有数据）..."
        read -p "确认删除所有数据？[y/N]: " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            docker-compose -f docker-compose.yml down -v --remove-orphans
            
            # 删除命名数据卷
            local volumes=(
                "manufacturing_postgres_data"
                "manufacturing_redis_data" 
                "manufacturing_kafka_data"
                "manufacturing_zk_data"
                "manufacturing_zk_logs"
                "manufacturing_redis_insight_data"
                "manufacturing_pgadmin_data"
            )
            
            for volume in "${volumes[@]}"; do
                if docker volume ls -q | grep -q "^${volume}$"; then
                    log_info "删除数据卷: $volume"
                    docker volume rm "$volume"
                fi
            done
            
            log_success "数据清理完成"
        else
            log_info "取消数据清理"
        fi
    fi
}

# 清理网络
cleanup_networks() {
    if [[ "$1" == "--clean-network" ]]; then
        log_info "清理网络..."
        if docker network ls | grep -q "manufacturing-network"; then
            docker network rm manufacturing-network 2>/dev/null || true
            log_success "网络清理完成"
        fi
    fi
}

# 显示状态
show_status() {
    echo
    log_info "当前状态:"
    
    # 显示容器状态
    if docker-compose -f docker-compose.yml ps -q | grep -q .; then
        docker-compose -f docker-compose.yml ps
    else
        log_info "没有运行中的容器"
    fi
    
    # 显示数据卷状态
    echo
    log_info "数据卷状态:"
    local volumes=(
        "manufacturing_postgres_data"
        "manufacturing_redis_data"
        "manufacturing_kafka_data"
    )
    
    for volume in "${volumes[@]}"; do
        if docker volume ls -q | grep -q "^${volume}$"; then
            echo "  ✓ $volume (存在)"
        else
            echo "  ✗ $volume (不存在)"
        fi
    done
}

# 主函数
main() {
    echo "======================================================="
    echo "智能制造系统 - 开发环境停止脚本"
    echo "======================================================="
    
    local remove_containers=false
    local clean_data=false
    local clean_network=false
    
    # 解析参数
    while [[ $# -gt 0 ]]; do
        case $1 in
            --remove-containers)
                remove_containers=true
                shift
                ;;
            --clean-data)
                clean_data=true
                shift
                ;;
            --clean-network)
                clean_network=true
                shift
                ;;
            --clean-all)
                remove_containers=true
                clean_data=true
                clean_network=true
                shift
                ;;
            --help)
                echo "用法: $0 [选项]"
                echo ""
                echo "选项:"
                echo "  --remove-containers  停止并移除容器"
                echo "  --clean-data        清理所有数据卷（危险操作）"
                echo "  --clean-network     清理网络"
                echo "  --clean-all         执行完全清理（等同于以上所有选项）"
                echo "  --help              显示帮助信息"
                echo ""
                echo "示例:"
                echo "  $0                   # 仅停止服务"
                echo "  $0 --remove-containers  # 停止并移除容器"
                echo "  $0 --clean-all      # 完全清理"
                exit 0
                ;;
            *)
                log_error "未知参数: $1"
                exit 1
                ;;
        esac
    done
    
    # 执行停止流程
    stop_services
    
    if [ "$remove_containers" = true ]; then
        remove_containers --remove-containers
    fi
    
    if [ "$clean_data" = true ]; then
        cleanup_volumes --clean-data
    fi
    
    if [ "$clean_network" = true ]; then
        cleanup_networks --clean-network
    fi
    
    show_status
    
    echo
    if [ "$clean_data" = true ]; then
        log_success "开发环境已完全清理"
    else
        log_success "开发环境已停止"
        log_info "数据已保留，下次启动时将继续使用"
        log_info "如需完全清理，请使用 --clean-all 参数"
    fi
}

# 执行主函数
main "$@"