#!/bin/bash

# ======================================================
# 智能制造系统 - 应用启动脚本
# ======================================================
#
# 用途：启动Spring Boot应用
#
# TODO: 完善应用启动脚本
# 1. 检查Java环境
# 2. 检查依赖服务
# 3. 设置JVM参数
# 4. 启动应用
# 5. 健康检查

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

# 默认配置
JAVA_OPTS=""
SPRING_PROFILES_ACTIVE="dev"
APP_PORT=8080
JMX_PORT=9999

# 检查Java环境
check_java() {
    log_info "检查Java环境..."
    
    if ! command -v java &> /dev/null; then
        log_error "Java未安装或不在PATH中"
        exit 1
    fi
    
    # 检查Java版本
    local java_version=$(java -version 2>&1 | head -n1 | cut -d'"' -f2 | cut -d'.' -f1-2)
    log_info "Java版本: $java_version"
    
    # 检查是否为Java 21或更高版本
    local major_version=$(echo "$java_version" | cut -d'.' -f1)
    if [[ "$major_version" -lt 21 ]]; then
        log_error "需要Java 21或更高版本，当前版本: $java_version"
        exit 1
    fi
    
    log_success "Java环境检查通过"
}

# 检查依赖服务
check_dependencies() {
    log_info "检查依赖服务..."
    
    local all_services_ready=true
    
    # 检查PostgreSQL
    if ! nc -z localhost 5432 2>/dev/null; then
        log_error "PostgreSQL未运行 (localhost:5432)"
        all_services_ready=false
    else
        log_success "PostgreSQL连接正常"
    fi
    
    # 检查Redis
    if ! nc -z localhost 6379 2>/dev/null; then
        log_error "Redis未运行 (localhost:6379)"
        all_services_ready=false
    else
        log_success "Redis连接正常"
    fi
    
    # 检查Kafka
    if ! nc -z localhost 9092 2>/dev/null; then
        log_error "Kafka未运行 (localhost:9092)"
        all_services_ready=false
    else
        log_success "Kafka连接正常"
    fi
    
    if [ "$all_services_ready" = false ]; then
        log_error "依赖服务未就绪，请先启动基础服务"
        log_info "运行 './scripts/start-dev.sh' 启动基础服务"
        exit 1
    fi
    
    log_success "所有依赖服务已就绪"
}

# 构建应用
build_app() {
    if [[ "$1" == "--build" ]]; then
        log_info "构建应用..."
        
        if [ ! -f "mvnw" ]; then
            log_error "Maven wrapper未找到"
            exit 1
        fi
        
        ./mvnw clean compile -DskipTests
        log_success "应用构建完成"
    fi
}

# 设置JVM参数
setup_jvm_options() {
    local profile=$1
    
    # 基础JVM参数
    JAVA_OPTS="$JAVA_OPTS -server"
    JAVA_OPTS="$JAVA_OPTS -Xms512m -Xmx1g"
    JAVA_OPTS="$JAVA_OPTS -XX:+UseG1GC"
    JAVA_OPTS="$JAVA_OPTS -XX:G1HeapRegionSize=16m"
    JAVA_OPTS="$JAVA_OPTS -XX:+UseStringDeduplication"
    
    # GC日志
    JAVA_OPTS="$JAVA_OPTS -XX:+UnlockExperimentalVMOptions"
    JAVA_OPTS="$JAVA_OPTS -XX:+UseJVMCICompiler"
    JAVA_OPTS="$JAVA_OPTS -Xlog:gc*:logs/gc.log:time"
    
    # JMX配置
    JAVA_OPTS="$JAVA_OPTS -Dcom.sun.management.jmxremote"
    JAVA_OPTS="$JAVA_OPTS -Dcom.sun.management.jmxremote.port=$JMX_PORT"
    JAVA_OPTS="$JAVA_OPTS -Dcom.sun.management.jmxremote.authenticate=false"
    JAVA_OPTS="$JAVA_OPTS -Dcom.sun.management.jmxremote.ssl=false"
    
    # 开发环境特定配置
    if [[ "$profile" == "dev" ]]; then
        JAVA_OPTS="$JAVA_OPTS -Dspring.devtools.restart.enabled=true"
        JAVA_OPTS="$JAVA_OPTS -Dspring.devtools.livereload.enabled=true"
    fi
    
    # 生产环境特定配置
    if [[ "$profile" == "prod" ]]; then
        JAVA_OPTS="$JAVA_OPTS -XX:+HeapDumpOnOutOfMemoryError"
        JAVA_OPTS="$JAVA_OPTS -XX:HeapDumpPath=logs/heapdump.hprof"
    fi
    
    log_info "JVM参数: $JAVA_OPTS"
}

# 启动应用
start_application() {
    local profile=$1
    local port=$2
    
    log_info "启动应用..."
    log_info "配置文件: $profile"
    log_info "端口: $port"
    
    # 创建日志目录
    mkdir -p logs
    
    # 设置Spring Boot参数
    local spring_opts="--spring.profiles.active=$profile"
    spring_opts="$spring_opts --server.port=$port"
    
    # 启动应用
    java $JAVA_OPTS -jar target/*.jar $spring_opts
}

# 后台启动应用
start_application_background() {
    local profile=$1
    local port=$2
    
    log_info "后台启动应用..."
    
    # 创建日志目录
    mkdir -p logs
    
    # 设置Spring Boot参数
    local spring_opts="--spring.profiles.active=$profile"
    spring_opts="$spring_opts --server.port=$port"
    
    # 后台启动
    nohup java $JAVA_OPTS -jar target/*.jar $spring_opts > logs/application.log 2>&1 &
    local pid=$!
    
    # 保存PID
    echo $pid > application.pid
    
    log_success "应用已在后台启动 (PID: $pid)"
    log_info "日志文件: logs/application.log"
    log_info "使用 './scripts/stop-app.sh' 停止应用"
    
    # 等待应用启动
    sleep 5
    health_check $port
}

# 健康检查
health_check() {
    local port=$1
    local max_attempts=30
    local attempt=0
    
    log_info "执行健康检查..."
    
    while [ $attempt -lt $max_attempts ]; do
        if curl -s -f "http://localhost:$port/actuator/health" >/dev/null 2>&1; then
            log_success "应用启动成功"
            log_info "健康检查: http://localhost:$port/actuator/health"
            log_info "应用访问: http://localhost:$port"
            return 0
        fi
        
        echo -n "."
        sleep 2
        ((attempt++))
    done
    
    log_error "应用启动失败或健康检查超时"
    log_info "请检查日志: logs/application.log"
    return 1
}

# 显示帮助信息
show_help() {
    echo "用法: $0 [选项]"
    echo ""
    echo "选项:"
    echo "  --profile PROFILE    指定Spring配置文件 (默认: dev)"
    echo "  --port PORT         指定应用端口 (默认: 8080)"  
    echo "  --jmx-port PORT     指定JMX端口 (默认: 9999)"
    echo "  --build             启动前构建应用"
    echo "  --background        后台运行应用"
    echo "  --java-opts OPTS    额外的JVM参数"
    echo "  --help              显示帮助信息"
    echo ""
    echo "示例:"
    echo "  $0                          # 使用默认配置启动"
    echo "  $0 --profile prod --port 9090   # 生产配置，端口9090"
    echo "  $0 --build --background          # 构建并后台启动"
}

# 主函数
main() {
    echo "======================================================="
    echo "智能制造系统 - 应用启动脚本"
    echo "======================================================="
    
    local build_app=false
    local background_mode=false
    
    # 解析参数
    while [[ $# -gt 0 ]]; do
        case $1 in
            --profile)
                SPRING_PROFILES_ACTIVE="$2"
                shift 2
                ;;
            --port)
                APP_PORT="$2"
                shift 2
                ;;
            --jmx-port)
                JMX_PORT="$2"
                shift 2
                ;;
            --build)
                build_app=true
                shift
                ;;
            --background)
                background_mode=true
                shift
                ;;
            --java-opts)
                JAVA_OPTS="$JAVA_OPTS $2"
                shift 2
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
    
    # 执行启动流程
    check_java
    check_dependencies
    
    if [ "$build_app" = true ]; then
        build_app --build
    fi
    
    setup_jvm_options $SPRING_PROFILES_ACTIVE
    
    if [ "$background_mode" = true ]; then
        start_application_background $SPRING_PROFILES_ACTIVE $APP_PORT
    else
        start_application $SPRING_PROFILES_ACTIVE $APP_PORT
    fi
}

# 执行主函数
main "$@"