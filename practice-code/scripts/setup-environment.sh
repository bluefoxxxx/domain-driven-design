#!/bin/bash

# DDD实践项目环境准备脚本
# 确保所有必要的开发环境和工具都已正确配置

set -e

echo "🚀 开始准备DDD实践项目开发环境..."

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

# 检查Java环境
check_java() {
    log_info "检查Java环境..."
    
    if command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
        if [ "$JAVA_VERSION" -ge 21 ]; then
            log_success "Java $JAVA_VERSION 已安装"
            java -version
        else
            log_error "需要Java 21或更高版本，当前版本：$JAVA_VERSION"
            exit 1
        fi
    else
        log_error "未找到Java，请先安装JDK 21+"
        exit 1
    fi
}

# 检查Maven环境
check_maven() {
    log_info "检查Maven环境..."
    
    if command -v mvn &> /dev/null; then
        MAVEN_VERSION=$(mvn -version | head -n 1 | cut -d' ' -f3)
        log_success "Maven $MAVEN_VERSION 已安装"
    else
        log_error "未找到Maven，请先安装Maven 3.9+"
        exit 1
    fi
}

# 检查Docker环境
check_docker() {
    log_info "检查Docker环境..."
    
    if command -v docker &> /dev/null; then
        if docker info &> /dev/null; then
            DOCKER_VERSION=$(docker --version | cut -d' ' -f3 | cut -d',' -f1)
            log_success "Docker $DOCKER_VERSION 已安装并运行中"
        else
            log_warning "Docker已安装但未运行，请启动Docker Desktop"
        fi
    else
        log_warning "Docker未安装，某些阶段可能需要Docker支持"
    fi
}

# 创建必要的目录结构
create_directories() {
    log_info "创建项目目录结构..."
    
    # 创建日志目录
    mkdir -p logs
    
    # 创建各阶段目录
    for i in {01..08}; do
        stage_dir=""
        case $i in
            01) stage_dir="stage-01-ddd-foundation" ;;
            02) stage_dir="stage-02-aggregate-design" ;;
            03) stage_dir="stage-03-bounded-context" ;;
            04) stage_dir="stage-04-hexagonal-arch" ;;
            05) stage_dir="stage-05-refactoring" ;;
            06) stage_dir="stage-06-advanced-patterns" ;;
            07) stage_dir="stage-07-production-ready" ;;
            08) stage_dir="stage-08-comprehensive" ;;
        esac
        
        mkdir -p "$stage_dir/teaching-version"
        mkdir -p "$stage_dir/assessment-version"
    done
    
    # 创建公共组件目录
    mkdir -p common/ddd-framework
    mkdir -p common/test-utilities  
    mkdir -p common/assessment-tools
    
    log_success "目录结构创建完成"
}

# 初始化公共DDD框架
initialize_ddd_framework() {
    log_info "初始化DDD框架基础组件..."
    
    # 创建DDD框架的基础Maven项目结构
    cat > common/ddd-framework/pom.xml << EOF
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.ddd.practice</groupId>
    <artifactId>ddd-framework</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>
    
    <name>DDD Practice Framework</name>
    <description>DDD实践项目基础框架组件</description>
    
    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        
        <junit.version>5.10.0</junit.version>
        <assertj.version>3.24.2</assertj.version>
        <jackson.version>2.15.2</jackson.version>
    </properties>
    
    <dependencies>
        <!-- JUnit 5 for testing -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>\${junit.version}</version>
            <scope>test</scope>
        </dependency>
        
        <!-- AssertJ for fluent assertions -->
        <dependency>
            <groupId>org.assertj</groupId>
            <artifactId>assertj-core</artifactId>
            <version>\${assertj.version}</version>
            <scope>test</scope>
        </dependency>
        
        <!-- Jackson for JSON processing -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>\${jackson.version}</version>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>21</source>
                    <target>21</target>
                    <encoding>UTF-8</encoding>
                </configuration>
            </plugin>
            
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.1.2</version>
            </plugin>
        </plugins>
    </build>
</project>
EOF

    mkdir -p common/ddd-framework/src/main/java/com/ddd/framework
    mkdir -p common/ddd-framework/src/test/java/com/ddd/framework
    
    log_success "DDD框架初始化完成"
}

# 创建运行和测试脚本
create_utility_scripts() {
    log_info "创建工具脚本..."
    
    # 设置脚本可执行权限
    chmod +x scripts/*.sh
    
    log_success "工具脚本创建完成"
}

# 验证环境设置
validate_environment() {
    log_info "验证环境设置..."
    
    # 检查是否能编译DDD框架
    cd common/ddd-framework
    if mvn clean compile -q; then
        log_success "DDD框架编译成功"
    else
        log_error "DDD框架编译失败"
        exit 1
    fi
    cd ../..
    
    log_success "环境验证完成"
}

# 生成环境报告
generate_environment_report() {
    log_info "生成环境报告..."
    
    REPORT_FILE="logs/environment-setup-$(date +%Y%m%d-%H%M%S).log"
    
    cat > "$REPORT_FILE" << EOF
DDD实践项目环境设置报告
========================
设置时间: $(date)

Java环境:
$(java -version 2>&1)

Maven环境:
$(mvn -version)

Docker环境:
$(docker --version 2>/dev/null || echo "Docker未安装")

项目结构:
$(find . -type d -name "stage-*" | sort)
$(find . -type d -name "common")

设置状态: 成功完成
EOF

    log_success "环境报告已生成: $REPORT_FILE"
}

# 主函数
main() {
    echo ""
    echo "=============================================="
    echo "     DDD实践项目环境准备工具"
    echo "=============================================="
    echo ""
    
    check_java
    check_maven
    check_docker
    create_directories
    initialize_ddd_framework
    create_utility_scripts
    validate_environment
    generate_environment_report
    
    echo ""
    echo "=============================================="
    echo "🎉 环境准备完成！"
    echo ""
    echo "下一步："
    echo "1. 选择学习阶段: cd stage-01-ddd-foundation"
    echo "2. 运行项目: ./scripts/run-stage.sh stage-01"
    echo "3. 执行测试: ./scripts/test-stage.sh stage-01"
    echo "=============================================="
    echo ""
}

# 执行主函数
main "$@"