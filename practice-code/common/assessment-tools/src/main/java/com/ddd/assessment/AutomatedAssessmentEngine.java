package com.ddd.assessment;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * DDD实践项目自动化评估引擎
 * 
 * 功能职责：
 * 1. 代码质量评估：复杂度、覆盖率、代码规范等
 * 2. DDD模式识别：实体、值对象、充血模型等模式应用
 * 3. 业务逻辑评估：业务规则实现、异常处理等
 * 4. 架构合规检查：包结构、依赖关系、分层架构等
 * 
 * 评估维度：
 * - 理论理解能力 (20%)
 * - 业务建模能力 (25%)
 * - 技术实现能力 (25%)
 * - 架构设计能力 (20%)
 * - 持续改进能力 (10%)
 */
public class AutomatedAssessmentEngine {
    
    private final CodeQualityAnalyzer codeQualityAnalyzer;
    private final DDDPatternRecognizer dddPatternRecognizer;
    private final ArchitectureValidator architectureValidator;
    private final BusinessLogicAssessment businessLogicAssessment;
    
    public AutomatedAssessmentEngine() {
        this.codeQualityAnalyzer = new CodeQualityAnalyzer();
        this.dddPatternRecognizer = new DDDPatternRecognizer();
        this.architectureValidator = new ArchitectureValidator();
        this.businessLogicAssessment = new BusinessLogicAssessment();
    }
    
    /**
     * 评估指定阶段的项目
     * 
     * @param projectPath 项目路径
     * @param stage 阶段编号（1-8）
     * @return 完整的评估报告
     */
    public AssessmentReport evaluateProject(Path projectPath, int stage) {
        var report = new AssessmentReport(projectPath, stage, LocalDateTime.now());
        
        try {
            // 1. 代码质量评估
            var codeQuality = codeQualityAnalyzer.analyze(projectPath);
            report.addDimension("代码质量", calculateCodeQualityScore(codeQuality));
            
            // 2. DDD模式识别评估
            var dddPatterns = dddPatternRecognizer.recognize(projectPath);
            report.addDimension("DDD模式应用", calculateDDDPatternScore(dddPatterns, stage));
            
            // 3. 架构合规性检查
            var architectureCompliance = architectureValidator.validate(projectPath, stage);
            report.addDimension("架构设计", calculateArchitectureScore(architectureCompliance));
            
            // 4. 业务逻辑评估
            var businessLogic = businessLogicAssessment.assess(projectPath, stage);
            report.addDimension("业务建模", calculateBusinessLogicScore(businessLogic));
            
            // 5. 计算综合得分
            report.calculateFinalScore();
            
        } catch (Exception e) {
            report.addError("评估过程中发生错误：" + e.getMessage());
        }
        
        return report;
    }
    
    /**
     * 计算代码质量得分
     */
    private int calculateCodeQualityScore(CodeQualityMetrics metrics) {
        int score = 100;
        
        // 测试覆盖率评估 (30%)
        double testCoverage = metrics.getTestCoverage();
        if (testCoverage < 0.8) {
            score -= (int) ((0.8 - testCoverage) * 100 * 0.3);
        }
        
        // 代码重复度评估 (25%)
        double duplicationRatio = metrics.getDuplicationRatio();
        if (duplicationRatio > 0.03) {
            score -= (int) ((duplicationRatio - 0.03) * 100 * 25);
        }
        
        // 圈复杂度评估 (25%)
        double avgComplexity = metrics.getAvgComplexity();
        if (avgComplexity > 10) {
            score -= (avgComplexity - 10) * 2;
        }
        
        // 代码异味检测 (20%)
        int codeSmells = metrics.getCodeSmells();
        score -= Math.min(codeSmells * 2, 20);
        
        return Math.max(score, 0);
    }
    
    /**
     * 计算DDD模式应用得分
     */
    private int calculateDDDPatternScore(DDDPatternMetrics patterns, int stage) {
        int score = 0;
        
        // 基础模式检查（适用于所有阶段）
        if (patterns.hasProperEntities()) score += 20;
        if (patterns.hasProperValueObjects()) score += 20;
        if (patterns.usesRichDomainModel()) score += 20;
        if (patterns.hasBusinessBehaviorInEntities()) score += 15;
        if (patterns.usesDomainEvents()) score += 10;
        
        // 阶段特定的额外检查
        switch (stage) {
            case 1 -> {
                // 第1阶段重点：基础DDD概念
                if (patterns.hasValidIdentifiers()) score += 10;
                if (patterns.usesFactoryMethods()) score += 5;
            }
            case 2 -> {
                // 第2阶段重点：聚合设计
                if (patterns.hasProperAggregates()) score += 10;
                if (patterns.maintainsInvariants()) score += 5;
            }
            // ... 其他阶段的特定检查
        }
        
        return Math.min(score, 100);
    }
    
    /**
     * 计算架构设计得分
     */
    private int calculateArchitectureScore(ArchitectureMetrics architecture) {
        int score = 100;
        
        // 包结构合理性
        if (!architecture.hasProperPackageStructure()) score -= 20;
        
        // 依赖方向正确性
        if (!architecture.hasCorrectDependencyDirection()) score -= 25;
        
        // 分层架构遵循
        if (!architecture.followsLayeredArchitecture()) score -= 20;
        
        // 循环依赖检查
        if (architecture.hasCyclicDependencies()) score -= 15;
        
        // 高耦合检查
        if (architecture.hasTightCoupling()) score -= 10;
        
        // 命名规范
        if (!architecture.followsNamingConventions()) score -= 10;
        
        return Math.max(score, 0);
    }
    
    /**
     * 计算业务逻辑得分
     */
    private int calculateBusinessLogicScore(BusinessLogicMetrics business) {
        int score = 0;
        
        // 业务规则封装 (25%)
        if (business.hasBusinessRulesInDomain()) score += 25;
        
        // 异常处理 (20%)
        if (business.hasProperExceptionHandling()) score += 20;
        
        // 业务不变性维护 (20%)
        if (business.maintainsBusinessInvariants()) score += 20;
        
        // 业务行为测试 (20%)
        if (business.hasBusinessBehaviorTests()) score += 20;
        
        // 统一语言使用 (15%)
        if (business.usesUbiquitousLanguage()) score += 15;
        
        return Math.min(score, 100);
    }
    
    /**
     * 代码质量分析器
     */
    public static class CodeQualityAnalyzer {
        
        public CodeQualityMetrics analyze(Path projectPath) throws IOException {
            var metrics = new CodeQualityMetrics();
            
            // 分析源代码文件
            var javaFiles = findJavaFiles(projectPath);
            
            for (Path file : javaFiles) {
                analyzeFile(file, metrics);
            }
            
            // 计算测试覆盖率（简化实现）
            metrics.calculateTestCoverage(javaFiles);
            
            return metrics;
        }
        
        private List<Path> findJavaFiles(Path projectPath) throws IOException {
            return Files.walk(projectPath)
                .filter(path -> path.toString().endsWith(".java"))
                .filter(path -> !path.toString().contains("/target/"))
                .collect(Collectors.toList());
        }
        
        private void analyzeFile(Path file, CodeQualityMetrics metrics) throws IOException {
            String content = Files.readString(file);
            
            // 计算圈复杂度（简化实现）
            int complexity = calculateCyclomaticComplexity(content);
            metrics.addComplexity(complexity);
            
            // 检测代码异味
            int smells = detectCodeSmells(content);
            metrics.addCodeSmells(smells);
            
            // 检测重复代码（简化实现）
            metrics.analyzeForDuplication(content);
        }
        
        private int calculateCyclomaticComplexity(String content) {
            // 简化的圈复杂度计算
            int complexity = 1; // 基础复杂度
            
            // 计算决策点
            complexity += countOccurrences(content, "\\bif\\b");
            complexity += countOccurrences(content, "\\belse\\b");
            complexity += countOccurrences(content, "\\bfor\\b");
            complexity += countOccurrences(content, "\\bwhile\\b");
            complexity += countOccurrences(content, "\\bswitch\\b");
            complexity += countOccurrences(content, "\\bcatch\\b");
            complexity += countOccurrences(content, "\\b&&\\b");
            complexity += countOccurrences(content, "\\b\\|\\|\\b");
            
            return complexity;
        }
        
        private int detectCodeSmells(String content) {
            int smells = 0;
            
            // 长方法检测
            if (hasLongMethods(content)) smells++;
            
            // 大类检测
            if (hasLargeClass(content)) smells++;
            
            // 空的catch块检测
            if (hasEmptyCatchBlocks(content)) smells++;
            
            // 魔法数字检测
            if (hasMagicNumbers(content)) smells++;
            
            return smells;
        }
        
        private int countOccurrences(String content, String pattern) {
            return (int) Pattern.compile(pattern)
                .matcher(content)
                .results()
                .count();
        }
        
        private boolean hasLongMethods(String content) {
            // 简化检测：方法行数超过30行
            return content.lines().count() > 30;
        }
        
        private boolean hasLargeClass(String content) {
            // 简化检测：类行数超过300行
            return content.lines().count() > 300;
        }
        
        private boolean hasEmptyCatchBlocks(String content) {
            return Pattern.compile("catch\\s*\\([^)]+\\)\\s*\\{\\s*\\}")
                .matcher(content)
                .find();
        }
        
        private boolean hasMagicNumbers(String content) {
            // 简化检测：查找数字常量
            return Pattern.compile("\\b\\d{2,}\\b")
                .matcher(content)
                .find();
        }
    }
    
    /**
     * DDD模式识别器
     */
    public static class DDDPatternRecognizer {
        
        public DDDPatternMetrics recognize(Path projectPath) throws IOException {
            var metrics = new DDDPatternMetrics();
            
            var javaFiles = Files.walk(projectPath)
                .filter(path -> path.toString().endsWith(".java"))
                .collect(Collectors.toList());
            
            for (Path file : javaFiles) {
                String content = Files.readString(file);
                analyzeForDDDPatterns(content, metrics);
            }
            
            return metrics;
        }
        
        private void analyzeForDDDPatterns(String content, DDDPatternMetrics metrics) {
            // 检测实体模式
            if (isEntity(content)) {
                metrics.incrementEntities();
                
                // 检查是否是充血模型
                if (hasBusinessBehavior(content)) {
                    metrics.markAsRichModel();
                }
            }
            
            // 检测值对象模式
            if (isValueObject(content)) {
                metrics.incrementValueObjects();
            }
            
            // 检测工厂方法
            if (hasFactoryMethods(content)) {
                metrics.markHasFactoryMethods();
            }
            
            // 检测领域事件
            if (hasDomainEvents(content)) {
                metrics.markHasDomainEvents();
            }
        }
        
        private boolean isEntity(String content) {
            return content.contains("extends Entity<") ||
                   Pattern.compile("class\\s+\\w+.*implements.*Entity").matcher(content).find();
        }
        
        private boolean isValueObject(String content) {
            return content.contains("implements ValueObject") ||
                   content.contains("record") && content.contains("ValueObject");
        }
        
        private boolean hasBusinessBehavior(String content) {
            // 检查是否有业务方法（不只是getter/setter）
            long businessMethods = Pattern.compile("public\\s+(?!\\w+\\s+get)(?!\\w+\\s+set)\\w+\\s+\\w+\\(")
                .matcher(content)
                .results()
                .count();
            
            return businessMethods > 2; // 除了constructor和toString
        }
        
        private boolean hasFactoryMethods(String content) {
            return Pattern.compile("public\\s+static\\s+\\w+\\s+create\\(")
                .matcher(content)
                .find();
        }
        
        private boolean hasDomainEvents(String content) {
            return content.contains("DomainEvent") ||
                   content.contains("Event") && content.contains("publish");
        }
    }
    
    // 其他评估组件的简化实现...
    
    /**
     * 评估报告类
     */
    public static class AssessmentReport {
        private final Path projectPath;
        private final int stage;
        private final LocalDateTime assessmentTime;
        private final Map<String, Integer> dimensionScores = new HashMap<>();
        private final List<String> errors = new ArrayList<>();
        private final List<String> suggestions = new ArrayList<>();
        private int finalScore = 0;
        
        public AssessmentReport(Path projectPath, int stage, LocalDateTime assessmentTime) {
            this.projectPath = projectPath;
            this.stage = stage;
            this.assessmentTime = assessmentTime;
        }
        
        public void addDimension(String dimension, int score) {
            dimensionScores.put(dimension, Math.max(0, Math.min(100, score)));
        }
        
        public void addError(String error) {
            errors.add(error);
        }
        
        public void addSuggestion(String suggestion) {
            suggestions.add(suggestion);
        }
        
        public void calculateFinalScore() {
            if (dimensionScores.isEmpty()) {
                finalScore = 0;
                return;
            }
            
            // 根据不同阶段调整权重
            Map<String, Double> weights = getStageWeights(stage);
            
            double weightedSum = 0.0;
            double totalWeight = 0.0;
            
            for (Map.Entry<String, Integer> entry : dimensionScores.entrySet()) {
                String dimension = entry.getKey();
                Integer score = entry.getValue();
                Double weight = weights.getOrDefault(dimension, 1.0);
                
                weightedSum += score * weight;
                totalWeight += weight;
            }
            
            finalScore = (int) Math.round(weightedSum / totalWeight);
        }
        
        private Map<String, Double> getStageWeights(int stage) {
            // 第1阶段的权重分配
            return switch (stage) {
                case 1 -> Map.of(
                    "业务建模", 0.25,
                    "技术实现", 0.25,
                    "架构设计", 0.20,
                    "代码质量", 0.20,
                    "DDD模式应用", 0.10
                );
                // 其他阶段的权重...
                default -> Map.of(
                    "业务建模", 0.25,
                    "技术实现", 0.25,
                    "架构设计", 0.20,
                    "代码质量", 0.20,
                    "DDD模式应用", 0.10
                );
            };
        }
        
        public String generateReport() {
            StringBuilder report = new StringBuilder();
            
            report.append("=== DDD实践项目评估报告 ===\n");
            report.append("项目路径: ").append(projectPath).append("\n");
            report.append("评估阶段: 第").append(stage).append("阶段\n");
            report.append("评估时间: ").append(assessmentTime).append("\n");
            report.append("综合得分: ").append(finalScore).append("/100\n\n");
            
            report.append("各维度得分:\n");
            dimensionScores.forEach((dimension, score) -> 
                report.append("  ").append(dimension).append(": ").append(score).append("/100\n")
            );
            
            if (!errors.isEmpty()) {
                report.append("\n错误信息:\n");
                errors.forEach(error -> report.append("  - ").append(error).append("\n"));
            }
            
            if (!suggestions.isEmpty()) {
                report.append("\n改进建议:\n");
                suggestions.forEach(suggestion -> report.append("  - ").append(suggestion).append("\n"));
            }
            
            return report.toString();
        }
        
        // Getter方法...
        public int getFinalScore() { return finalScore; }
        public Map<String, Integer> getDimensionScores() { return new HashMap<>(dimensionScores); }
        public List<String> getErrors() { return new ArrayList<>(errors); }
        public List<String> getSuggestions() { return new ArrayList<>(suggestions); }
    }
    
    // 辅助类定义（简化实现）
    public static class CodeQualityMetrics {
        private double testCoverage = 0.0;
        private double duplicationRatio = 0.0;
        private double avgComplexity = 0.0;
        private int codeSmells = 0;
        
        public void calculateTestCoverage(List<Path> javaFiles) {
            // 简化实现：假设有测试文件就有覆盖率
            long testFiles = javaFiles.stream()
                .filter(path -> path.toString().contains("Test.java"))
                .count();
            long sourceFiles = javaFiles.stream()
                .filter(path -> !path.toString().contains("Test.java"))
                .filter(path -> path.toString().contains("/main/"))
                .count();
            
            if (sourceFiles > 0) {
                testCoverage = Math.min(1.0, (double) testFiles / sourceFiles * 1.2);
            }
        }
        
        public void addComplexity(int complexity) {
            this.avgComplexity = (this.avgComplexity + complexity) / 2.0;
        }
        
        public void addCodeSmells(int smells) {
            this.codeSmells += smells;
        }
        
        public void analyzeForDuplication(String content) {
            // 简化的重复代码检测
            // 实际实现会更复杂
            this.duplicationRatio = Math.min(0.1, content.length() / 10000.0);
        }
        
        // Getter方法
        public double getTestCoverage() { return testCoverage; }
        public double getDuplicationRatio() { return duplicationRatio; }
        public double getAvgComplexity() { return avgComplexity; }
        public int getCodeSmells() { return codeSmells; }
    }
    
    public static class DDDPatternMetrics {
        private int entitiesCount = 0;
        private int valueObjectsCount = 0;
        private boolean hasRichModel = false;
        private boolean hasFactoryMethods = false;
        private boolean hasDomainEvents = false;
        
        public void incrementEntities() { entitiesCount++; }
        public void incrementValueObjects() { valueObjectsCount++; }
        public void markAsRichModel() { hasRichModel = true; }
        public void markHasFactoryMethods() { hasFactoryMethods = true; }
        public void markHasDomainEvents() { hasDomainEvents = true; }
        
        public boolean hasProperEntities() { return entitiesCount > 0; }
        public boolean hasProperValueObjects() { return valueObjectsCount > 0; }
        public boolean usesRichDomainModel() { return hasRichModel; }
        public boolean usesFactoryMethods() { return hasFactoryMethods; }
        public boolean usesDomainEvents() { return hasDomainEvents; }
        public boolean hasValidIdentifiers() { return entitiesCount > 0; } // 简化检查
        public boolean hasBusinessBehaviorInEntities() { return hasRichModel; }
        public boolean hasProperAggregates() { return entitiesCount > 0; } // 阶段2+
        public boolean maintainsInvariants() { return hasRichModel; } // 简化检查
    }
    
    public static class ArchitectureValidator {
        public ArchitectureMetrics validate(Path projectPath, int stage) {
            // 简化实现
            return new ArchitectureMetrics();
        }
    }
    
    public static class ArchitectureMetrics {
        // 简化实现，实际会有更复杂的架构分析
        public boolean hasProperPackageStructure() { return true; }
        public boolean hasCorrectDependencyDirection() { return true; }
        public boolean followsLayeredArchitecture() { return true; }
        public boolean hasCyclicDependencies() { return false; }
        public boolean hasTightCoupling() { return false; }
        public boolean followsNamingConventions() { return true; }
    }
    
    public static class BusinessLogicAssessment {
        public BusinessLogicMetrics assess(Path projectPath, int stage) {
            // 简化实现
            return new BusinessLogicMetrics();
        }
    }
    
    public static class BusinessLogicMetrics {
        // 简化实现
        public boolean hasBusinessRulesInDomain() { return true; }
        public boolean hasProperExceptionHandling() { return true; }
        public boolean maintainsBusinessInvariants() { return true; }
        public boolean hasBusinessBehaviorTests() { return true; }
        public boolean usesUbiquitousLanguage() { return true; }
    }
}