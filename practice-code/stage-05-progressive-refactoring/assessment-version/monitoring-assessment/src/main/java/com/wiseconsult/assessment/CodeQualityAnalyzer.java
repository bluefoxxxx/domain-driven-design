package com.wiseconsult.assessment;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 代码质量分析器 - 重构过程中的代码质量监控
 * 
 * TODO: 学生需要完成的实现内容：
 * 1. 完善代码复杂度分析算法
 * 2. 实现代码坏味道识别逻辑
 * 3. 完成代码覆盖率统计功能
 * 4. 实现代码规范检查机制
 * 5. 完善质量评分算法
 * 
 * 代码质量分析的维度：
 * - 复杂度分析：圈复杂度、认知复杂度、嵌套深度
 * - 坏味道识别：长方法、大类、重复代码、神类等
 * - 架构质量：依赖关系、耦合度、内聚性
 * - 可维护性：可读性、可测试性、可扩展性
 * - 代码规范：命名规范、注释完整性、格式一致性
 */
@Service
public class CodeQualityAnalyzer {
    
    private static final Logger log = LoggerFactory.getLogger(CodeQualityAnalyzer.class);
    
    // 质量阈值配置
    private final QualityThresholds thresholds = new QualityThresholds();
    
    // Java解析器
    private final JavaParser javaParser = new JavaParser();
    
    /**
     * TODO: 学生实现 - 分析整个项目的代码质量
     * 
     * 实现要点：
     * 1. 遍历所有Java源文件
     * 2. 分析每个文件的质量指标
     * 3. 汇总项目级别的质量报告
     * 4. 识别需要重点关注的文件
     */
    public CodeQualityReport analyzeProject(String projectPath) {
        log.info("开始分析项目代码质量，路径：{}", projectPath);
        
        CodeQualityReport report = new CodeQualityReport();
        report.setProjectPath(projectPath);
        report.setAnalysisTime(new Date());
        
        try {
            // TODO: 学生实现 - 收集所有Java文件
            List<Path> javaFiles = collectJavaFiles(Paths.get(projectPath));
            log.info("找到{}个Java文件", javaFiles.size());
            
            // TODO: 学生实现 - 分析每个文件
            List<FileQualityMetrics> fileMetrics = javaFiles.stream()
                .map(this::analyzeFile)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
            
            report.setFileMetrics(fileMetrics);
            
            // TODO: 学生实现 - 计算项目级别指标
            calculateProjectMetrics(report);
            
            // TODO: 学生实现 - 识别问题和建议
            identifyIssuesAndSuggestions(report);
            
            log.info("代码质量分析完成，总体评分：{}", report.getOverallScore());
            
        } catch (Exception e) {
            log.error("代码质量分析失败", e);
            report.setError("分析失败：" + e.getMessage());
        }
        
        return report;
    }
    
    /**
     * TODO: 学生实现 - 分析单个文件的代码质量
     * 
     * 实现要点：
     * 1. 解析Java源代码
     * 2. 分析类级别指标
     * 3. 分析方法级别指标
     * 4. 识别代码坏味道
     */
    public FileQualityMetrics analyzeFile(Path filePath) {
        try {
            log.debug("分析文件：{}", filePath);
            
            String content = Files.readString(filePath);
            CompilationUnit cu = javaParser.parse(content).getResult().orElse(null);
            
            if (cu == null) {
                log.warn("无法解析文件：{}", filePath);
                return null;
            }
            
            FileQualityMetrics metrics = new FileQualityMetrics();
            metrics.setFilePath(filePath.toString());
            metrics.setLinesOfCode(content.split("\n").length);
            
            // TODO: 学生实现 - 使用访问者模式分析代码结构
            CodeAnalysisVisitor visitor = new CodeAnalysisVisitor(metrics);
            visitor.visit(cu, null);
            
            // TODO: 学生实现 - 计算复杂度指标
            calculateComplexityMetrics(metrics, cu);
            
            // TODO: 学生实现 - 识别代码坏味道
            identifyCodeSmells(metrics, cu);
            
            // TODO: 学生实现 - 计算质量评分
            calculateQualityScore(metrics);
            
            return metrics;
            
        } catch (Exception e) {
            log.error("分析文件失败：{}", filePath, e);
            return null;
        }
    }
    
    /**
     * TODO: 学生实现 - 分析新老系统的质量对比
     * 
     * 实现要点：
     * 1. 分别分析新老系统的代码质量
     * 2. 对比关键质量指标的变化
     * 3. 识别质量改进和退化的部分
     * 4. 生成对比报告和建议
     */
    public QualityComparisonReport compareCodeQuality(String legacyPath, String refactoredPath) {
        log.info("开始对比新老系统代码质量");
        
        QualityComparisonReport comparisonReport = new QualityComparisonReport();
        
        // 分析遗留系统
        CodeQualityReport legacyReport = analyzeProject(legacyPath);
        comparisonReport.setLegacyReport(legacyReport);
        
        // 分析重构后系统
        CodeQualityReport refactoredReport = analyzeProject(refactoredPath);
        comparisonReport.setRefactoredReport(refactoredReport);
        
        // TODO: 学生实现 - 计算质量改进指标
        calculateQualityImprovements(comparisonReport);
        
        // TODO: 学生实现 - 识别关键变化点
        identifyKeyChanges(comparisonReport);
        
        // TODO: 学生实现 - 生成改进建议
        generateImprovementSuggestions(comparisonReport);
        
        log.info("代码质量对比完成，整体改进度：{}%", 
            comparisonReport.getOverallImprovementPercentage());
        
        return comparisonReport;
    }
    
    /**
     * TODO: 学生实现 - 生成详细的质量报告
     * 
     * 实现要点：
     * 1. 格式化质量指标数据
     * 2. 生成图表和可视化内容
     * 3. 添加详细的分析说明
     * 4. 提供可操作的改进建议
     */
    public String generateQualityReport(CodeQualityReport report, String format) {
        log.info("生成代码质量报告，格式：{}", format);
        
        switch (format.toLowerCase()) {
            case "html":
                return generateHtmlReport(report);
            case "markdown":
                return generateMarkdownReport(report);
            case "json":
                return generateJsonReport(report);
            default:
                throw new IllegalArgumentException("不支持的报告格式：" + format);
        }
    }
    
    // ============================================
    // 私有辅助方法
    // ============================================
    
    /**
     * TODO: 学生实现 - 收集所有Java文件
     */
    private List<Path> collectJavaFiles(Path projectPath) throws IOException {
        try (Stream<Path> paths = Files.walk(projectPath)) {
            return paths
                .filter(path -> path.toString().endsWith(".java"))
                .filter(path -> !path.toString().contains("/target/"))
                .filter(path -> !path.toString().contains("/build/"))
                .collect(Collectors.toList());
        }
    }
    
    /**
     * TODO: 学生实现 - 计算复杂度指标
     */
    private void calculateComplexityMetrics(FileQualityMetrics metrics, CompilationUnit cu) {
        // TODO: 学生实现圈复杂度计算
        int cyclomaticComplexity = calculateCyclomaticComplexity(cu);
        metrics.setCyclomaticComplexity(cyclomaticComplexity);
        
        // TODO: 学生实现认知复杂度计算
        int cognitiveComplexity = calculateCognitiveComplexity(cu);
        metrics.setCognitiveComplexity(cognitiveComplexity);
        
        // TODO: 学生实现嵌套深度计算
        int nestingDepth = calculateNestingDepth(cu);
        metrics.setMaxNestingDepth(nestingDepth);
    }
    
    /**
     * TODO: 学生实现 - 识别代码坏味道
     */
    private void identifyCodeSmells(FileQualityMetrics metrics, CompilationUnit cu) {
        List<CodeSmell> codeSmells = new ArrayList<>();
        
        // TODO: 学生实现各种坏味道识别
        codeSmells.addAll(identifyLongMethods(cu));
        codeSmells.addAll(identifyLargeClasses(cu));
        codeSmells.addAll(identifyGodClasses(cu));
        codeSmells.addAll(identifyDuplicatedCode(cu));
        codeSmells.addAll(identifyLongParameterLists(cu));
        
        metrics.setCodeSmells(codeSmells);
    }
    
    /**
     * TODO: 学生实现 - 计算质量评分
     */
    private void calculateQualityScore(FileQualityMetrics metrics) {
        double score = 100.0;
        
        // TODO: 学生实现评分算法
        // 复杂度扣分
        if (metrics.getCyclomaticComplexity() > thresholds.maxCyclomaticComplexity) {
            score -= (metrics.getCyclomaticComplexity() - thresholds.maxCyclomaticComplexity) * 2;
        }
        
        // 代码行数扣分
        if (metrics.getLinesOfCode() > thresholds.maxLinesOfCode) {
            score -= (metrics.getLinesOfCode() - thresholds.maxLinesOfCode) * 0.1;
        }
        
        // 坏味道扣分
        score -= metrics.getCodeSmells().size() * 5;
        
        metrics.setQualityScore(Math.max(0, score));
    }
    
    /**
     * TODO: 学生实现 - 计算项目级别指标
     */
    private void calculateProjectMetrics(CodeQualityReport report) {
        List<FileQualityMetrics> fileMetrics = report.getFileMetrics();
        
        if (fileMetrics.isEmpty()) {
            return;
        }
        
        // 计算平均指标
        double avgScore = fileMetrics.stream()
            .mapToDouble(FileQualityMetrics::getQualityScore)
            .average()
            .orElse(0.0);
        report.setOverallScore(avgScore);
        
        int totalLinesOfCode = fileMetrics.stream()
            .mapToInt(FileQualityMetrics::getLinesOfCode)
            .sum();
        report.setTotalLinesOfCode(totalLinesOfCode);
        
        // TODO: 学生实现更多项目级指标
        calculateDuplicationRate(report);
        calculateTestCoverage(report);
        calculateTechnicalDebt(report);
    }
    
    // ============================================
    // 复杂度计算方法
    // ============================================
    
    private int calculateCyclomaticComplexity(CompilationUnit cu) {
        // TODO: 学生实现圈复杂度计算算法
        // 基本复杂度为1，每个决策点（if、while、for等）+1
        return 1; // 简化实现
    }
    
    private int calculateCognitiveComplexity(CompilationUnit cu) {
        // TODO: 学生实现认知复杂度计算算法
        // 考虑嵌套层次和不同结构的权重
        return 1; // 简化实现
    }
    
    private int calculateNestingDepth(CompilationUnit cu) {
        // TODO: 学生实现最大嵌套深度计算
        return 1; // 简化实现
    }
    
    // ============================================
    // 代码坏味道识别方法
    // ============================================
    
    private List<CodeSmell> identifyLongMethods(CompilationUnit cu) {
        // TODO: 学生实现长方法识别
        return new ArrayList<>();
    }
    
    private List<CodeSmell> identifyLargeClasses(CompilationUnit cu) {
        // TODO: 学生实现大类识别
        return new ArrayList<>();
    }
    
    private List<CodeSmell> identifyGodClasses(CompilationUnit cu) {
        // TODO: 学生实现神类识别
        return new ArrayList<>();
    }
    
    private List<CodeSmell> identifyDuplicatedCode(CompilationUnit cu) {
        // TODO: 学生实现重复代码识别
        return new ArrayList<>();
    }
    
    private List<CodeSmell> identifyLongParameterLists(CompilationUnit cu) {
        // TODO: 学生实现长参数列表识别
        return new ArrayList<>();
    }
    
    // ============================================
    // 报告生成方法
    // ============================================
    
    private String generateHtmlReport(CodeQualityReport report) {
        // TODO: 学生实现HTML报告生成
        StringBuilder html = new StringBuilder();
        html.append("<html><head><title>代码质量报告</title></head><body>");
        html.append("<h1>代码质量分析报告</h1>");
        html.append("<h2>总体评分：").append(String.format("%.2f", report.getOverallScore())).append("</h2>");
        html.append("<h2>代码行数：").append(report.getTotalLinesOfCode()).append("</h2>");
        html.append("</body></html>");
        return html.toString();
    }
    
    private String generateMarkdownReport(CodeQualityReport report) {
        // TODO: 学生实现Markdown报告生成
        StringBuilder md = new StringBuilder();
        md.append("# 代码质量分析报告\n\n");
        md.append("## 总体评分\n");
        md.append(String.format("**%.2f**/100\n\n", report.getOverallScore()));
        md.append("## 基础指标\n");
        md.append("- 总代码行数：").append(report.getTotalLinesOfCode()).append("\n");
        md.append("- 分析文件数：").append(report.getFileMetrics().size()).append("\n");
        return md.toString();
    }
    
    private String generateJsonReport(CodeQualityReport report) {
        // TODO: 学生实现JSON报告生成（建议使用Jackson）
        return "{}"; // 简化实现
    }
    
    // ============================================
    // 对比分析方法
    // ============================================
    
    private void calculateQualityImprovements(QualityComparisonReport report) {
        // TODO: 学生实现质量改进计算
    }
    
    private void identifyKeyChanges(QualityComparisonReport report) {
        // TODO: 学生实现关键变化识别
    }
    
    private void generateImprovementSuggestions(QualityComparisonReport report) {
        // TODO: 学生实现改进建议生成
    }
    
    private void identifyIssuesAndSuggestions(CodeQualityReport report) {
        // TODO: 学生实现问题识别和建议生成
    }
    
    private void calculateDuplicationRate(CodeQualityReport report) {
        // TODO: 学生实现重复率计算
    }
    
    private void calculateTestCoverage(CodeQualityReport report) {
        // TODO: 学生实现测试覆盖率计算
    }
    
    private void calculateTechnicalDebt(CodeQualityReport report) {
        // TODO: 学生实现技术债务计算
    }
    
    // ============================================
    // 内部类和数据结构
    // ============================================
    
    /**
     * 代码分析访问者
     */
    private static class CodeAnalysisVisitor extends VoidVisitorAdapter<Void> {
        
        private final FileQualityMetrics metrics;
        
        public CodeAnalysisVisitor(FileQualityMetrics metrics) {
            this.metrics = metrics;
        }
        
        @Override
        public void visit(ClassOrInterfaceDeclaration n, Void arg) {
            // TODO: 学生实现类分析逻辑
            metrics.incrementClassCount();
            super.visit(n, arg);
        }
        
        @Override
        public void visit(MethodDeclaration n, Void arg) {
            // TODO: 学生实现方法分析逻辑
            metrics.incrementMethodCount();
            super.visit(n, arg);
        }
    }
    
    /**
     * 质量阈值配置
     */
    public static class QualityThresholds {
        public int maxCyclomaticComplexity = 10;
        public int maxLinesOfCode = 300;
        public int maxMethodLength = 30;
        public int maxParameterCount = 5;
        public int maxClassSize = 500;
        public double maxDuplicationRate = 0.05; // 5%
        public double minTestCoverage = 0.80; // 80%
    }
    
    /**
     * 代码坏味道
     */
    public static class CodeSmell {
        private String type;
        private String description;
        private String location;
        private int severity; // 1-5, 5最严重
        private String suggestion;
        
        // Getters and setters
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public int getSeverity() { return severity; }
        public void setSeverity(int severity) { this.severity = severity; }
        public String getSuggestion() { return suggestion; }
        public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
    }
}