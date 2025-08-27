#!/bin/bash

# ======================================================
# 智能制造系统 - 应用停止脚本
# ======================================================
#
# 用途：停止Spring Boot应用
#
# TODO: 完善应用停止脚本
# 1. 优雅停止应用
# 2. 处理PID文件
# 3. 清理临时文件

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

# PID文件路径
PID_FILE="application.pid"

# 获取应用PID
get_app_pid() {
    local pid=""
    
    # 首先尝试从PID文件获取
    if [ -f "$PID_FILE" ]; then
        pid=$(cat "$PID_FILE" 2>/dev/null || true)
        
        # 检查PID是否仍然有效
        if [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null; then
            echo "$pid"
            return 0
        else
            log_warning "PID文件中的进程已不存在，清理PID文件"
            rm -f "$PID_FILE"
        fi
    fi
    
    # 尝试通过进程名查找
    pid=$(pgrep -f "manufacturing.*jar" | head -n1 || true)
    if [ -n "$pid" ]; then
        echo "$pid"
        return 0
    fi
    
    return 1
}

# 优雅停止应用
graceful_shutdown() {
    local pid=$1
    local timeout=${2:-30}  # 默认超时30秒
    
    log_info "向应用发送SIGTERM信号 (PID: $pid)..."
    kill -TERM "$pid"
    
    # 等待应用优雅关闭
    local count=0
    while [ $count -lt $timeout ]; do
        if ! kill -0 "$pid" 2>/dev/null; then
            log_success "应用已优雅关闭"
            return 0
        fi
        
        echo -n "."
        sleep 1
        ((count++))
    done
    
    log_warning "优雅关闭超时，将强制停止"
    return 1
}

# 强制停止应用
force_shutdown() {
    local pid=$1
    
    log_warning "强制停止应用 (PID: $pid)..."
    kill -KILL "$pid"
    
    # 等待进程完全终止
    local count=0
    while [ $count -lt 10 ]; do
        if ! kill -0 "$pid" 2>/dev/null; then
            log_success "应用已强制停止"
            return 0
        fi
        
        sleep 1
        ((count++))
    done
    
    log_error "无法停止应用进程"
    return 1
}

# 清理资源
cleanup() {
    log_info "清理资源..."
    
    # 清理PID文件
    if [ -f "$PID_FILE" ]; then
        rm -f "$PID_FILE"
        log_info "已清理PID文件"
    fi
    
    # 清理临时文件（可选）
    if [[ "$1" == "--clean-temp" ]]; then
        log_info "清理临时文件..."
        rm -rf tmp/ 2>/dev/null || true
        rm -f hs_err_pid*.log 2>/dev/null || true
        log_info "临时文件清理完成"
    fi
    
    # 清理日志文件（可选）
    if [[ "$1" == "--clean-logs" ]]; then
        log_warning "清理日志文件..."
        rm -rf logs/* 2>/dev/null || true
        log_info "日志文件清理完成"
    fi
}

# 显示应用状态
show_status() {
    echo
    log_info "应用状态检查:"
    
    if pid=$(get_app_pid); then
        log_warning "应用仍在运行 (PID: $pid)"
        
        # 显示进程信息
        if command -v ps &> /dev/null; then
            echo "进程信息:"
            ps -p "$pid" -o pid,ppid,user,time,command 2>/dev/null || true
        fi
    else
        log_success "应用已停止"
    fi
    
    # 显示端口占用情况
    if command -v netstat &> /dev/null; then
        echo
        log_info "端口占用情况:"
        netstat -tlnp 2>/dev/null | grep -E ":8080|:9999" || log_info "无相关端口占用"
    elif command -v lsof &> /dev/null; then
        echo  
        log_info "端口占用情况:"
        lsof -i :8080 2>/dev/null || log_info "端口8080未占用"
        lsof -i :9999 2>/dev/null || log_info "端口9999未占用"
    fi
}

# 停止所有相关Java进程
stop_all_java_processes() {
    if [[ "$1" == "--force-all" ]]; then
        log_warning "停止所有制造系统相关的Java进程..."
        
        local pids=$(pgrep -f "manufacturing.*jar" || true)
        if [ -n "$pids" ]; then
            for pid in $pids; do
                log_info "停止进程 PID: $pid"
                kill -TERM "$pid" 2>/dev/null || true
            done
            
            # 等待几秒钟
            sleep 3
            
            # 强制停止仍在运行的进程
            pids=$(pgrep -f "manufacturing.*jar" || true)
            if [ -n "$pids" ]; then
                for pid in $pids; do
                    log_warning "强制停止进程 PID: $pid"
                    kill -KILL "$pid" 2>/dev/null || true
                done
            fi
            
            log_success "所有相关进程已停止"
        else
            log_info "未找到相关Java进程"
        fi
    fi
}

# 显示帮助信息
show_help() {
    echo "用法: $0 [选项]"
    echo ""
    echo "选项:"
    echo "  --timeout SECONDS   设置优雅关闭超时时间 (默认: 30秒)"
    echo "  --force            直接强制停止，跳过优雅关闭"
    echo "  --force-all        停止所有相关Java进程"
    echo "  --clean-temp       停止后清理临时文件"
    echo "  --clean-logs       停止后清理日志文件"
    echo "  --clean-all        清理所有文件（临时文件+日志文件）"
    echo "  --help             显示帮助信息"
    echo ""
    echo "示例:"
    echo "  $0                 # 优雅停止应用"
    echo "  $0 --force         # 强制停止应用"
    echo "  $0 --clean-all     # 停止应用并清理所有文件"
}

# 主函数
main() {
    echo "======================================================="
    echo "智能制造系统 - 应用停止脚本"
    echo "======================================================="
    
    local timeout=30
    local force_mode=false
    local force_all=false
    local clean_temp=false
    local clean_logs=false
    
    # 解析参数
    while [[ $# -gt 0 ]]; do
        case $1 in
            --timeout)
                timeout="$2"
                shift 2
                ;;
            --force)
                force_mode=true
                shift
                ;;
            --force-all)
                force_all=true
                shift
                ;;
            --clean-temp)
                clean_temp=true
                shift
                ;;
            --clean-logs)
                clean_logs=true
                shift
                ;;
            --clean-all)
                clean_temp=true
                clean_logs=true
                shift
                ;;
            --help)
                show_help
                exit 0
                ;;
            *)
                log_error "未知参数: $1"
                show_help
                exit 1
                ;;
        esac
    done
    
    # 处理强制停止所有进程的情况
    if [ "$force_all" = true ]; then
        stop_all_java_processes --force-all
        cleanup
        show_status
        return 0
    fi
    
    # 获取应用PID
    if ! pid=$(get_app_pid); then
        log_info "未找到运行中的应用"
        show_status
        return 0
    fi
    
    log_info "找到应用进程 (PID: $pid)"
    
    # 停止应用
    if [ "$force_mode" = true ]; then
        force_shutdown "$pid"
    else
        if ! graceful_shutdown "$pid" "$timeout"; then
            force_shutdown "$pid"
        fi
    fi
    
    # 清理资源
    if [ "$clean_temp" = true ] && [ "$clean_logs" = true ]; then
        cleanup --clean-temp
        cleanup --clean-logs
    elif [ "$clean_temp" = true ]; then
        cleanup --clean-temp
    elif [ "$clean_logs" = true ]; then
        cleanup --clean-logs
    else
        cleanup
    fi
    
    show_status
    
    echo
    log_success "应用停止完成"
}

# 执行主函数
main "$@"