#!/bin/bash

# DDD实践项目自动化评估工具
# 对学员的项目实现进行自动化评估和评分

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
CYAN='\033[0;36m'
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

log_assess() {
    echo -e "${PURPLE}[ASSESS]${NC} $1"
}

# 显示使用说明
show_usage() {
    echo "Usage: $0 <stage-directory> [version] [output-format]"
    echo ""
    echo "参数说明:"
    echo "  stage-directory  阶段目录名 (如: stage-01-ddd-foundation)"
    echo "  version         版本类型 (assessment|teaching，默认: assessment)"
    echo "  output-format   输出格式 (console|json|html|markdown，默认: console)"
    echo ""
    echo "示例:"
    echo "  $0 stage-01-ddd-foundation                    # 评估第1阶段考核版本"
    echo "  $0 stage-01-ddd-foundation assessment json   # 生成JSON格式评估报告"
    echo "  $0 stage-01-ddd-foundation teaching html     # 评估教学版本并生成HTML报告"
    echo ""
}

# 检查参数
if [ $# -lt 1 ]; then
    log_error "缺少必需参数"
    show_usage
    exit 1
fi

STAGE_DIR="$1"
VERSION="${2:-assessment}"
OUTPUT_FORMAT="${3:-console}"

# 验证参数
if [ ! -d "$STAGE_DIR" ]; then
    log_error "阶段目录不存在: $STAGE_DIR"
    exit 1
fi

if [ "$VERSION" != "teaching" ] && [ "$VERSION" != "assessment" ]; then
    log_error "无效的版本参数: $VERSION"
    exit 1
fi

if [[ ! "$OUTPUT_FORMAT" =~ ^(console|json|html|markdown)$ ]]; then
    log_error "无效的输出格式: $OUTPUT_FORMAT"
    exit 1
fi

PROJECT_PATH="$STAGE_DIR/${VERSION}-version"
if [ ! -d "$PROJECT_PATH" ]; then
    log_error "项目路径不存在: $PROJECT_PATH"
    exit 1
fi

# 获取阶段编号
STAGE_NUMBER=$(echo "$STAGE_DIR" | sed 's/stage-\([0-9]*\).*/\1/' | sed 's/^0*//')

# 评估结果变量
ASSESSMENT_RESULTS=""
TOTAL_SCORE=0
MAX_SCORE=100
TIMESTAMP=$(date '+%Y-%m-%d %H:%M:%S')

# 主函数
main() {
    echo ""
    echo "=============================================="
    echo "     DDD实践项目自动化评估工具"
    echo "=============================================="
    echo ""
    
    log_info "阶段: $STAGE_DIR"
    log_info "版本: $VERSION"
    log_info "输出格式: $OUTPUT_FORMAT"
    log_info "评估时间: $TIMESTAMP"
    echo ""
    
    cd "$PROJECT_PATH"
    
    # 执行各项评估
    assess_project_structure
    assess_code_quality
    assess_ddd_patterns
    assess_business_logic
    assess_test_coverage
    assess_documentation
    
    # 计算最终得分
    calculate_final_score
    
    # 生成评估报告
    generate_report
    
    # 提供改进建议
    provide_suggestions
}

# 评估项目结构
assess_project_structure() {
    log_assess "评估项目结构..."
    
    local score=0
    local max_score=15
    local issues=()
    
    # 检查基本Maven项目结构
    if [ -f "pom.xml" ]; then
        score=$((score + 3))
        log_success "✓ 存在pom.xml配置文件"
    else
        issues+=("✗ 缺少pom.xml配置文件")
    fi
    
    # 检查源代码目录结构
    if [ -d "src/main/java" ]; then
        score=$((score + 3))
        log_success "✓ 源代码目录结构正确"
    else
        issues+=("✗ 源代码目录结构不正确")
    fi
    
    # 检查测试目录结构
    if [ -d "src/test/java" ]; then
        score=$((score + 3))
        log_success "✓ 测试目录结构正确"
    else
        issues+=("✗ 测试目录结构不正确")
    fi
    
    # 检查包结构
    if find src/main/java -type d -name "domain" | grep -q .; then
        score=$((score + 3))
        log_success "✓ 存在domain包结构"
    else
        issues+=("✗ 缺少domain包结构")
    fi
    
    # 检查DDD分层结构
    local layers=("customer" "shared")
    for layer in "${layers[@]}"; do
        if find src/main/java -type d -path "*/domain/$layer" | grep -q .; then
            score=$((score + 1))
            log_success "✓ 存在$layer层级结构"
        else
            issues+=("✗ 缺少$layer层级结构")
        fi
    done
    
    # 检查README文档
    if [ -f "README.md" ]; then
        score=$((score + 2))
        log_success "✓ 存在README文档"
    else
        issues+=("✗ 缺少README文档")
    fi
    
    # 显示问题
    for issue in "${issues[@]}"; do
        log_warning "$issue"
    done
    
    log_assess "项目结构评估完成: $score/$max_score"
    ASSESSMENT_RESULTS="$ASSESSMENT_RESULTS\n项目结构: $score/$max_score"
    TOTAL_SCORE=$((TOTAL_SCORE + score))
}

# 评估代码质量
assess_code_quality() {
    log_assess "评估代码质量..."
    
    local score=0
    local max_score=25
    local issues=()
    
    # 检查Java文件存在性
    local java_files
    java_files=$(find src -name "*.java" | wc -l)
    
    if [ "$java_files" -gt 0 ]; then
        score=$((score + 5))
        log_success "✓ 存在Java源代码文件 ($java_files 个)"
    else
        issues+=("✗ 未找到Java源代码文件")
        log_assess "代码质量评估完成: $score/$max_score"
        ASSESSMENT_RESULTS="$ASSESSMENT_RESULTS\n代码质量: $score/$max_score"
        TOTAL_SCORE=$((TOTAL_SCORE + score))
        return
    fi
    
    # 编译检查
    if mvn compile -q > /dev/null 2>&1; then
        score=$((score + 8))
        log_success "✓ 代码编译成功"
    else
        issues+=("✗ 代码编译失败")
        score=$((score + 2)) # 部分分数，有代码但编译失败
    fi
    
    # 代码风格检查（简化版）
    local style_issues=0
    
    # 检查类命名规范
    if find src -name "*.java" -exec grep -l "^public class [a-z]" {} \; | grep -q .; then
        style_issues=$((style_issues + 1))
        issues+=("✗ 存在不符合命名规范的类（类名应以大写字母开头）")
    fi
    
    # 检查方法命名规范
    if find src -name "*.java" -exec grep -l "public [A-Z][a-zA-Z]* [A-Z]" {} \; | grep -q .; then
        style_issues=$((style_issues + 1))
        issues+=("✗ 存在不符合命名规范的方法（方法名应以小写字母开头）")
    fi
    
    # 根据风格问题扣分
    if [ "$style_issues" -eq 0 ]; then
        score=$((score + 5))
        log_success "✓ 代码命名规范良好"
    else
        score=$((score + 5 - style_issues))
        log_warning "⚠ 存在 $style_issues 个代码风格问题"
    fi
    
    # 检查注释质量（简化版）
    local commented_files
    commented_files=$(find src -name "*.java" -exec grep -l "^\s*/\*\*\|^\s*//" {} \; | wc -l)
    local total_files
    total_files=$(find src -name "*.java" | wc -l)
    
    if [ "$total_files" -gt 0 ]; then
        local comment_ratio=$((commented_files * 100 / total_files))
        if [ "$comment_ratio" -gt 70 ]; then
            score=$((score + 4))
            log_success "✓ 代码注释充分 ($comment_ratio%)"
        elif [ "$comment_ratio" -gt 40 ]; then
            score=$((score + 2))
            log_warning "⚠ 代码注释一般 ($comment_ratio%)"
        else
            issues+=("✗ 代码注释不足 ($comment_ratio%)")
        fi
    fi
    
    # 检查方法长度（简化版）
    local long_methods
    long_methods=$(find src -name "*.java" -exec awk '/^[[:space:]]*public|^[[:space:]]*private|^[[:space:]]*protected/ {method=NR; next} /^[[:space:]]*}/ {if (NR-method > 50) print FILENAME":"method":"NR}' {} \; | wc -l)
    
    if [ "$long_methods" -eq 0 ]; then
        score=$((score + 3))
        log_success "✓ 方法长度合理"
    else
        issues+=("✗ 存在 $long_methods 个过长的方法（超过50行）")
    fi
    
    # 显示问题
    for issue in "${issues[@]}"; do
        log_warning "$issue"
    done
    
    log_assess "代码质量评估完成: $score/$max_score"
    ASSESSMENT_RESULTS="$ASSESSMENT_RESULTS\n代码质量: $score/$max_score"
    TOTAL_SCORE=$((TOTAL_SCORE + score))
}

# 评估DDD模式应用
assess_ddd_patterns() {
    log_assess "评估DDD模式应用..."
    
    local score=0
    local max_score=25
    local issues=()
    
    # 检查实体模式
    local entity_files
    entity_files=$(find src -name "*.java" -exec grep -l "extends Entity<" {} \; | wc -l)
    
    if [ "$entity_files" -gt 0 ]; then
        score=$((score + 6))
        log_success "✓ 正确使用实体模式 ($entity_files 个实体)"
    else
        issues+=("✗ 未发现实体模式的使用")
    fi
    
    # 检查值对象模式
    local value_object_files
    value_object_files=$(find src -name "*.java" -exec grep -l "implements ValueObject\|record.*implements ValueObject" {} \; | wc -l)
    
    if [ "$value_object_files" -gt 0 ]; then
        score=$((score + 6))
        log_success "✓ 正确使用值对象模式 ($value_object_files 个值对象)"
    else
        issues+=("✗ 未发现值对象模式的使用")
    fi
    
    # 检查充血模型（业务方法）
    local rich_model_files
    rich_model_files=$(find src -name "*.java" -exec grep -l "public [^g][^e][^t].*(" {} \; | wc -l)
    
    if [ "$rich_model_files" -gt 2 ]; then # 排除只有getter的类
        score=$((score + 5))
        log_success "✓ 使用充血模型设计"
    else
        issues+=("✗ 模型可能过于贫血，缺少业务行为方法")
    fi
    
    # 检查工厂方法模式
    local factory_methods
    factory_methods=$(find src -name "*.java" -exec grep -l "public static.*create(" {} \; | wc -l)
    
    if [ "$factory_methods" -gt 0 ]; then
        score=$((score + 3))
        log_success "✓ 使用工厂方法模式"
    else
        issues+=("✗ 未发现工厂方法模式的使用")
    fi
    
    # 检查业务规则验证
    local validation_files
    validation_files=$(find src -name "*.java" -exec grep -l "throw new IllegalArgumentException\|Objects.requireNonNull" {} \; | wc -l)
    
    if [ "$validation_files" -gt 0 ]; then
        score=$((score + 3))
        log_success "✓ 实现业务规则验证"
    else
        issues+=("✗ 缺少业务规则验证")
    fi
    
    # 检查枚举使用（状态模式）
    local enum_files
    enum_files=$(find src -name "*.java" -exec grep -l "enum.*{" {} \; | wc -l)
    
    if [ "$enum_files" -gt 0 ]; then
        score=$((score + 2))
        log_success "✓ 使用枚举表示业务状态"
    else
        issues+=("✗ 建议使用枚举表示业务状态")
    fi
    
    # 显示问题
    for issue in "${issues[@]}"; do
        log_warning "$issue"
    done
    
    log_assess "DDD模式应用评估完成: $score/$max_score"
    ASSESSMENT_RESULTS="$ASSESSMENT_RESULTS\nDDD模式: $score/$max_score"
    TOTAL_SCORE=$((TOTAL_SCORE + score))
}

# 评估业务逻辑
assess_business_logic() {
    log_assess "评估业务逻辑实现..."
    
    local score=0
    local max_score=20
    local issues=()
    
    # 检查Customer实体
    if find src -name "Customer.java" | grep -q .; then
        score=$((score + 5))
        log_success "✓ 实现Customer实体"
        
        # 检查Customer的业务方法
        local customer_methods
        customer_methods=$(find src -name "Customer.java" -exec grep -c "public.*(" {} \; | head -1)
        
        if [ "$customer_methods" -gt 5 ]; then
            score=$((score + 3))
            log_success "✓ Customer实体包含丰富的业务方法"
        else
            issues+=("✗ Customer实体业务方法可能不够充分")
        fi
    else
        issues+=("✗ 缺少Customer实体实现")
    fi
    
    # 检查值对象实现
    local required_value_objects=("CustomerName" "Email" "CustomerId")
    local found_value_objects=0
    
    for vo in "${required_value_objects[@]}"; do
        if find src -name "$vo.java" | grep -q .; then
            found_value_objects=$((found_value_objects + 1))
            log_success "✓ 实现$vo值对象"
        else
            issues+=("✗ 缺少$vo值对象")
        fi
    done
    
    score=$((score + found_value_objects * 2))
    
    # 检查业务规则实现
    local business_rules_patterns=(
        "activate.*" 
        "suspend.*"
        "assessDigitalMaturity.*"
        "updateBasicInfo.*"
    )
    
    local found_business_rules=0
    for pattern in "${business_rules_patterns[@]}"; do
        if find src -name "*.java" -exec grep -l "$pattern" {} \; | grep -q .; then
            found_business_rules=$((found_business_rules + 1))
        fi
    done
    
    if [ "$found_business_rules" -gt 2 ]; then
        score=$((score + 4))
        log_success "✓ 实现核心业务规则 ($found_business_rules/4)"
    else
        issues+=("✗ 核心业务规则实现不完整 ($found_business_rules/4)")
    fi
    
    # 检查异常处理
    local exception_handling
    exception_handling=$(find src -name "*.java" -exec grep -l "IllegalStateException\|IllegalArgumentException" {} \; | wc -l)
    
    if [ "$exception_handling" -gt 0 ]; then
        score=$((score + 2))
        log_success "✓ 实现适当的异常处理"
    else
        issues+=("✗ 缺少业务异常处理")
    fi
    
    # 显示问题
    for issue in "${issues[@]}"; do
        log_warning "$issue"
    done
    
    log_assess "业务逻辑评估完成: $score/$max_score"
    ASSESSMENT_RESULTS="$ASSESSMENT_RESULTS\n业务逻辑: $score/$max_score"
    TOTAL_SCORE=$((TOTAL_SCORE + score))
}

# 评估测试覆盖率
assess_test_coverage() {
    log_assess "评估测试覆盖率..."
    
    local score=0
    local max_score=15
    local issues=()
    
    # 检查测试文件存在性
    local test_files
    test_files=$(find src/test -name "*Test.java" 2>/dev/null | wc -l)
    
    if [ "$test_files" -gt 0 ]; then
        score=$((score + 5))
        log_success "✓ 存在测试文件 ($test_files 个)"
    else
        issues+=("✗ 未找到测试文件")
        log_assess "测试覆盖率评估完成: $score/$max_score"
        ASSESSMENT_RESULTS="$ASSESSMENT_RESULTS\n测试覆盖率: $score/$max_score"
        TOTAL_SCORE=$((TOTAL_SCORE + score))
        return
    fi
    
    # 运行测试
    if mvn test -q > /dev/null 2>&1; then
        score=$((score + 5))
        log_success "✓ 所有测试通过"
    else
        issues+=("✗ 存在测试失败")
        score=$((score + 2)) # 部分分数
    fi
    
    # 检查测试方法数量
    local test_methods
    test_methods=$(find src/test -name "*.java" -exec grep -c "@Test" {} \; | paste -sd+ | bc)
    
    if [ "$test_methods" -gt 10 ]; then
        score=$((score + 3))
        log_success "✓ 测试用例数量充足 ($test_methods 个)"
    elif [ "$test_methods" -gt 5 ]; then
        score=$((score + 2))
        log_warning "⚠ 测试用例数量一般 ($test_methods 个)"
    else
        issues+=("✗ 测试用例数量不足 ($test_methods 个)")
    fi
    
    # 检查业务行为测试
    local business_test_patterns=("activate" "suspend" "assess" "update")
    local found_business_tests=0
    
    for pattern in "${business_test_patterns[@]}"; do
        if find src/test -name "*.java" -exec grep -l "$pattern" {} \; | grep -q .; then
            found_business_tests=$((found_business_tests + 1))
        fi
    done
    
    if [ "$found_business_tests" -gt 2 ]; then
        score=$((score + 2))
        log_success "✓ 包含业务行为测试"
    else
        issues+=("✗ 业务行为测试不足")
    fi
    
    # 显示问题
    for issue in "${issues[@]}"; do
        log_warning "$issue"
    done
    
    log_assess "测试覆盖率评估完成: $score/$max_score"
    ASSESSMENT_RESULTS="$ASSESSMENT_RESULTS\n测试覆盖率: $score/$max_score"
    TOTAL_SCORE=$((TOTAL_SCORE + score))
}

# 评估文档质量
assess_documentation() {
    log_assess "评估文档质量..."
    
    local score=0
    local max_score=10
    local issues=()
    
    # 检查README文件
    if [ -f "README.md" ]; then
        local readme_lines
        readme_lines=$(wc -l < README.md)
        
        if [ "$readme_lines" -gt 20 ]; then
            score=$((score + 4))
            log_success "✓ README文档详细 ($readme_lines 行)"
        elif [ "$readme_lines" -gt 10 ]; then
            score=$((score + 2))
            log_warning "⚠ README文档简单 ($readme_lines 行)"
        else
            issues+=("✗ README文档过于简单")
        fi
    else
        issues+=("✗ 缺少README文档")
    fi
    
    # 检查代码注释
    local javadoc_files
    javadoc_files=$(find src -name "*.java" -exec grep -l "/\*\*" {} \; | wc -l)
    
    if [ "$javadoc_files" -gt 3 ]; then
        score=$((score + 3))
        log_success "✓ 包含JavaDoc注释"
    else
        issues+=("✗ JavaDoc注释不足")
    fi
    
    # 检查其他文档
    local other_docs=0
    for doc in "business-analysis.md" "domain-model.md" "learning-reflection.md"; do
        if [ -f "docs/$doc" ] || [ -f "$doc" ]; then
            other_docs=$((other_docs + 1))
        fi
    done
    
    if [ "$other_docs" -gt 0 ]; then
        score=$((score + other_docs))
        log_success "✓ 包含其他文档 ($other_docs 个)"
    else
        issues+=("✗ 缺少业务分析、模型设计等文档")
    fi
    
    # 显示问题
    for issue in "${issues[@]}"; do
        log_warning "$issue"
    done
    
    log_assess "文档质量评估完成: $score/$max_score"
    ASSESSMENT_RESULTS="$ASSESSMENT_RESULTS\n文档质量: $score/$max_score"
    TOTAL_SCORE=$((TOTAL_SCORE + score))
}

# 计算最终得分
calculate_final_score() {
    log_assess "计算最终得分..."
    
    # 最大分数调整（各项总和应该是100）
    MAX_SCORE=110 # 15+25+25+20+15+10 = 110，后面会按比例调整到100
    
    # 按比例调整到100分
    FINAL_SCORE=$((TOTAL_SCORE * 100 / MAX_SCORE))
    
    if [ "$FINAL_SCORE" -gt 100 ]; then
        FINAL_SCORE=100
    fi
    
    echo ""
    log_success "评估完成！"
    echo ""
}

# 生成评估报告
generate_report() {
    local output_file=""
    
    case $OUTPUT_FORMAT in
        "json")
            output_file="assessment-report-$(date +%Y%m%d-%H%M%S).json"
            generate_json_report > "$output_file"
            ;;
        "html")
            output_file="assessment-report-$(date +%Y%m%d-%H%M%S).html"
            generate_html_report > "$output_file"
            ;;
        "markdown")
            output_file="assessment-report-$(date +%Y%m%d-%H%M%S).md"
            generate_markdown_report > "$output_file"
            ;;
        *)
            generate_console_report
            ;;
    esac
    
    if [ -n "$output_file" ]; then
        log_success "评估报告已生成: $output_file"
    fi
}

# 生成控制台报告
generate_console_report() {
    echo "=============================================="
    echo "         DDD实践项目评估报告"
    echo "=============================================="
    echo ""
    echo "项目: $STAGE_DIR"
    echo "版本: $VERSION"
    echo "评估时间: $TIMESTAMP"
    echo ""
    echo "评估结果:"
    echo -e "$ASSESSMENT_RESULTS" | grep -v "^$"
    echo ""
    echo "=============================================="
    echo -e "综合得分: ${GREEN}$FINAL_SCORE/100${NC}"
    
    if [ "$FINAL_SCORE" -ge 90 ]; then
        echo -e "评估等级: ${GREEN}优秀${NC} 🏆"
    elif [ "$FINAL_SCORE" -ge 80 ]; then
        echo -e "评估等级: ${BLUE}良好${NC} 👍"
    elif [ "$FINAL_SCORE" -ge 70 ]; then
        echo -e "评估等级: ${YELLOW}通过${NC} ✅"
    else
        echo -e "评估等级: ${RED}需要改进${NC} 📝"
    fi
    
    echo "=============================================="
}

# 生成JSON报告
generate_json_report() {
    cat << EOF
{
  "project": "$STAGE_DIR",
  "version": "$VERSION",
  "stage": $STAGE_NUMBER,
  "assessment_time": "$TIMESTAMP",
  "final_score": $FINAL_SCORE,
  "max_score": 100,
  "details": {
EOF

    echo -e "$ASSESSMENT_RESULTS" | grep -v "^$" | while IFS=: read -r dimension score; do
        dimension=$(echo "$dimension" | xargs)
        score=$(echo "$score" | xargs)
        echo "    \"$dimension\": \"$score\","
    done | sed '$s/,$//'

    cat << EOF
  },
  "grade": "$(get_grade $FINAL_SCORE)",
  "status": "$(get_status $FINAL_SCORE)"
}
EOF
}

# 生成HTML报告
generate_html_report() {
    cat << EOF
<!DOCTYPE html>
<html>
<head>
    <title>DDD实践项目评估报告</title>
    <meta charset="UTF-8">
    <style>
        body { font-family: Arial, sans-serif; margin: 40px; }
        .header { background: #f5f5f5; padding: 20px; border-radius: 10px; }
        .score { font-size: 48px; color: $(get_score_color $FINAL_SCORE); font-weight: bold; }
        .details { margin-top: 20px; }
        .dimension { margin: 10px 0; padding: 10px; background: #f9f9f9; }
    </style>
</head>
<body>
    <div class="header">
        <h1>DDD实践项目评估报告</h1>
        <p>项目: $STAGE_DIR</p>
        <p>版本: $VERSION</p>
        <p>评估时间: $TIMESTAMP</p>
        <div class="score">$FINAL_SCORE/100</div>
        <p>等级: $(get_grade $FINAL_SCORE)</p>
    </div>
    
    <div class="details">
        <h2>详细评估结果</h2>
EOF

    echo -e "$ASSESSMENT_RESULTS" | grep -v "^$" | while IFS=: read -r dimension score; do
        echo "        <div class=\"dimension\"><strong>$dimension</strong>: $score</div>"
    done

    cat << EOF
    </div>
</body>
</html>
EOF
}

# 生成Markdown报告
generate_markdown_report() {
    cat << EOF
# DDD实践项目评估报告

## 基本信息
- **项目**: $STAGE_DIR
- **版本**: $VERSION  
- **评估时间**: $TIMESTAMP
- **综合得分**: **$FINAL_SCORE/100**
- **评估等级**: $(get_grade $FINAL_SCORE)

## 详细评估结果

EOF

    echo -e "$ASSESSMENT_RESULTS" | grep -v "^$" | while IFS=: read -r dimension score; do
        echo "- **$dimension**: $score"
    done

    echo ""
    echo "---"
    echo ""
    echo "评估完成时间: $(date)"
}

# 提供改进建议
provide_suggestions() {
    echo ""
    log_info "改进建议:"
    
    if [ "$FINAL_SCORE" -lt 70 ]; then
        echo "  🔴 项目需要重大改进："
        echo "     - 确保所有基本要求都已实现"
        echo "     - 检查代码编译和测试是否通过"
        echo "     - 补充缺失的核心实体和值对象"
        echo "     - 增加业务逻辑测试用例"
    elif [ "$FINAL_SCORE" -lt 80 ]; then
        echo "  🟡 项目基本达标，可进一步优化："
        echo "     - 完善业务行为方法的实现"
        echo "     - 增加异常处理和边界条件检查"
        echo "     - 改进代码注释和文档"
        echo "     - 优化测试覆盖率"
    elif [ "$FINAL_SCORE" -lt 90 ]; then
        echo "  🟢 项目质量良好，小幅改进："
        echo "     - 完善JavaDoc文档"
        echo "     - 增加更多边界条件测试"
        echo "     - 考虑添加性能优化"
        echo "     - 补充设计决策文档"
    else
        echo "  🏆 项目质量优秀，可考虑："
        echo "     - 分享经验和最佳实践"
        echo "     - 帮助其他学员改进"
        echo "     - 探索更高级的DDD模式"
        echo "     - 准备进入下一阶段学习"
    fi
    
    echo ""
}

# 辅助函数
get_grade() {
    local score=$1
    if [ "$score" -ge 90 ]; then
        echo "优秀"
    elif [ "$score" -ge 80 ]; then
        echo "良好"
    elif [ "$score" -ge 70 ]; then
        echo "通过"
    else
        echo "需要改进"
    fi
}

get_status() {
    local score=$1
    if [ "$score" -ge 70 ]; then
        echo "PASSED"
    else
        echo "FAILED"
    fi
}

get_score_color() {
    local score=$1
    if [ "$score" -ge 90 ]; then
        echo "#28a745" # 绿色
    elif [ "$score" -ge 80 ]; then
        echo "#007bff" # 蓝色
    elif [ "$score" -ge 70 ]; then
        echo "#ffc107" # 黄色
    else
        echo "#dc3545" # 红色
    fi
}

# 错误处理
trap 'log_error "评估过程被中断"; exit 1' INT TERM

# 执行主函数
main "$@"