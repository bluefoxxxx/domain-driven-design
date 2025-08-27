#!/bin/bash

# DDD实践项目运行脚本
# 用于启动指定阶段的项目进行开发和测试

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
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

# 显示使用说明
show_usage() {
    echo "Usage: $0 <stage-directory> [version] [action]"
    echo ""
    echo "参数说明:"
    echo "  stage-directory  阶段目录名 (如: stage-01-ddd-foundation)"
    echo "  version         版本类型 (teaching|assessment，默认: teaching)"
    echo "  action          操作类型 (compile|test|run|dev，默认: dev)"
    echo ""
    echo "示例:"
    echo "  $0 stage-01-ddd-foundation                    # 运行第1阶段教学版开发模式"
    echo "  $0 stage-01-ddd-foundation assessment        # 运行第1阶段考核版"
    echo "  $0 stage-01-ddd-foundation teaching compile  # 编译第1阶段教学版"
    echo "  $0 stage-01-ddd-foundation teaching test     # 运行第1阶段教学版测试"
    echo ""
}

# 检查参数
if [ $# -lt 1 ]; then
    log_error "缺少必需参数"
    show_usage
    exit 1
fi

STAGE_DIR="$1"
VERSION="${2:-teaching}"
ACTION="${3:-dev}"

# 验证阶段目录是否存在
if [ ! -d "$STAGE_DIR" ]; then
    log_error "阶段目录不存在: $STAGE_DIR"
    exit 1
fi

# 验证版本参数
if [ "$VERSION" != "teaching" ] && [ "$VERSION" != "assessment" ]; then
    log_error "无效的版本参数: $VERSION (应为 teaching 或 assessment)"
    exit 1
fi

# 验证操作参数
if [[ ! "$ACTION" =~ ^(compile|test|run|dev)$ ]]; then
    log_error "无效的操作参数: $ACTION (应为 compile|test|run|dev)"
    exit 1
fi

# 构建项目路径
PROJECT_PATH="$STAGE_DIR/${VERSION}-version"
if [ ! -d "$PROJECT_PATH" ]; then
    log_error "项目路径不存在: $PROJECT_PATH"
    exit 1
fi

# 主函数
main() {
    echo ""
    echo "=============================================="
    echo "     DDD实践项目运行工具"
    echo "=============================================="
    echo ""
    
    log_info "阶段: $STAGE_DIR"
    log_info "版本: $VERSION"
    log_info "操作: $ACTION"
    log_info "项目路径: $PROJECT_PATH"
    echo ""
    
    # 切换到项目目录
    cd "$PROJECT_PATH"
    
    # 检查Maven项目配置
    if [ ! -f "pom.xml" ]; then
        log_error "未找到pom.xml文件，请确认这是一个有效的Maven项目"
        exit 1
    fi
    
    # 确保DDD框架已编译
    ensure_ddd_framework_ready
    
    # 执行指定操作
    case $ACTION in
        "compile")
            perform_compile
            ;;
        "test")
            perform_test
            ;;
        "run")
            perform_run
            ;;
        "dev")
            perform_dev_mode
            ;;
    esac
}

# 确保DDD框架准备就绪
ensure_ddd_framework_ready() {
    log_info "检查DDD框架状态..."
    
    FRAMEWORK_PATH="../../common/ddd-framework"
    if [ -d "$FRAMEWORK_PATH" ]; then
        cd "$FRAMEWORK_PATH"
        if [ ! -f "target/ddd-framework-1.0.0.jar" ]; then
            log_info "编译DDD框架..."
            mvn clean install -q
            if [ $? -ne 0 ]; then
                log_error "DDD框架编译失败"
                exit 1
            fi
            log_success "DDD框架编译完成"
        else
            log_info "DDD框架已准备就绪"
        fi
        cd - > /dev/null
    fi
}

# 执行编译
perform_compile() {
    log_info "开始编译项目..."
    
    mvn clean compile -q
    if [ $? -eq 0 ]; then
        log_success "项目编译成功"
    else
        log_error "项目编译失败"
        exit 1
    fi
}

# 执行测试
perform_test() {
    log_info "开始运行测试..."
    
    mvn test
    if [ $? -eq 0 ]; then
        log_success "所有测试通过"
        
        # 生成测试覆盖率报告
        if mvn jacoco:report -q 2>/dev/null; then
            log_info "测试覆盖率报告已生成: target/site/jacoco/index.html"
        fi
    else
        log_error "测试失败"
        exit 1
    fi
}

# 执行运行
perform_run() {
    log_info "运行项目主类..."
    
    # 查找主类
    MAIN_CLASS=$(find src/main/java -name "*.java" -exec grep -l "public static void main" {} \; | head -n 1)
    if [ -n "$MAIN_CLASS" ]; then
        # 提取完整类名
        CLASS_NAME=$(echo "$MAIN_CLASS" | sed 's|src/main/java/||' | sed 's|\.java||' | sed 's|/|.|g')
        log_info "找到主类: $CLASS_NAME"
        
        mvn exec:java -Dexec.mainClass="$CLASS_NAME" -q
    else
        log_warning "未找到主类，尝试运行测试..."
        perform_test
    fi
}

# 开发模式
perform_dev_mode() {
    log_info "启动开发模式..."
    
    # 编译项目
    perform_compile
    
    echo ""
    echo "=============================================="
    echo "     开发模式已就绪"
    echo "=============================================="
    echo ""
    echo "可用命令:"
    echo "  mvn compile                # 编译源代码"
    echo "  mvn test                   # 运行测试"
    echo "  mvn test -Dtest=ClassName  # 运行特定测试类"
    echo "  mvn jacoco:report          # 生成测试覆盖率报告"
    echo "  mvn clean                  # 清理构建文件"
    echo ""
    
    if [ "$VERSION" = "assessment" ]; then
        echo "考核版本提示:"
        echo "  1. 查看 README.md 了解任务要求"
        echo "  2. 根据 TODO 注释完成代码实现"
        echo "  3. 运行测试验证实现正确性"
        echo "  4. 查看测试覆盖率确保充分测试"
        echo ""
    fi
    
    # 显示项目结构
    echo "项目结构:"
    tree -I 'target|*.class' -L 3 . 2>/dev/null || find . -type d -name "target" -prune -o -type d -print | head -20
    
    echo ""
    echo "当前在目录: $(pwd)"
    echo "使用 'exit' 退出开发模式"
    echo ""
    
    # 启动交互式shell（可选）
    if command -v fish &> /dev/null; then
        exec fish
    elif command -v zsh &> /dev/null; then
        exec zsh
    else
        exec bash
    fi
}

# 错误处理
trap 'log_error "脚本执行被中断"; exit 1' INT TERM

# 执行主函数
main "$@"