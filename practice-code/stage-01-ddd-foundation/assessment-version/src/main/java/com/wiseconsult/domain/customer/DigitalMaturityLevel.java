package com.wiseconsult.domain.customer;

/**
 * 数字化成熟度等级枚举 - 已完成的参考实现
 * 
 * 业务背景：
 * WiseConsult作为数字化转型咨询平台，需要评估客户的数字化成熟度，
 * 以便提供针对性的咨询服务和制定合适的转型路径。
 * 
 * 成熟度模型参考：
 * 基于业界通用的数字化成熟度模型，结合咨询实践经验定义
 */
public enum DigitalMaturityLevel {
    
    /**
     * 初级阶段：数字化初学者
     * 特征：基础IT设施，少量数字化工具，主要依赖人工操作
     */
    BEGINNER(1, "初级", "数字化初学者", "基础设施建设阶段，主要使用基本的办公软件和工具"),
    
    /**
     * 发展阶段：数字化探索者
     * 特征：部分流程数字化，开始使用管理系统，数据收集初步建立
     */
    DEVELOPING(2, "发展", "数字化探索者", "部分业务流程实现数字化，开始重视数据的价值"),
    
    /**
     * 中级阶段：数字化实践者
     * 特征：核心业务流程数字化，系统集成初步完成，数据分析开始应用
     */
    INTERMEDIATE(3, "中级", "数字化实践者", "核心业务流程基本实现数字化，具备一定的数据分析能力"),
    
    /**
     * 高级阶段：数字化优化者
     * 特征：全面数字化运营，智能化应用，数据驱动决策
     */
    ADVANCED(4, "高级", "数字化优化者", "实现全面数字化运营，具备智能化应用和数据驱动决策能力"),
    
    /**
     * 专家阶段：数字化引领者
     * 特征：数字化创新引领，生态化运营，AI和大数据深度应用
     */
    EXPERT(5, "专家", "数字化引领者", "在数字化创新方面处于行业领先地位，具备生态化运营能力");
    
    private final int level;
    private final String name;
    private final String title;
    private final String description;
    
    /**
     * 构造函数
     * 
     * @param level 等级数值
     * @param name 等级名称
     * @param title 等级标题
     * @param description 等级描述
     */
    DigitalMaturityLevel(int level, String name, String title, String description) {
        this.level = level;
        this.name = name;
        this.title = title;
        this.description = description;
    }
    
    /**
     * 获取等级数值
     * 
     * @return 等级数值（1-5）
     */
    public int getLevel() {
        return level;
    }
    
    /**
     * 获取等级名称
     * 
     * @return 等级名称
     */
    public String getName() {
        return name;
    }
    
    /**
     * 获取等级标题
     * 
     * @return 等级标题
     */
    public String getTitle() {
        return title;
    }
    
    /**
     * 获取等级描述
     * 
     * @return 等级描述
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * 业务行为：检查是否比另一个等级更高
     * 
     * @param other 另一个数字化成熟度等级
     * @return 如果当前等级更高返回true
     */
    public boolean isHigherThan(DigitalMaturityLevel other) {
        return this.level > other.level;
    }
    
    /**
     * 业务行为：检查是否比另一个等级更低
     * 
     * @param other 另一个数字化成熟度等级
     * @return 如果当前等级更低返回true
     */
    public boolean isLowerThan(DigitalMaturityLevel other) {
        return this.level < other.level;
    }
    
    /**
     * 业务行为：计算等级差距
     * 
     * @param target 目标等级
     * @return 等级差距（正数表示需要提升的等级数）
     */
    public int calculateGapTo(DigitalMaturityLevel target) {
        return target.level - this.level;
    }
    
    /**
     * 业务行为：获取下一个等级
     * 
     * @return 下一个等级，如果已经是最高等级则返回null
     */
    public DigitalMaturityLevel getNextLevel() {
        return switch (this) {
            case BEGINNER -> DEVELOPING;
            case DEVELOPING -> INTERMEDIATE;
            case INTERMEDIATE -> ADVANCED;
            case ADVANCED -> EXPERT;
            case EXPERT -> null; // 已经是最高等级
        };
    }
    
    /**
     * 业务行为：检查是否需要基础能力培训
     * 
     * 初级和发展阶段的企业通常需要基础的数字化能力培训
     * 
     * @return 如果需要基础培训返回true
     */
    public boolean requiresBasicTraining() {
        return this == BEGINNER || this == DEVELOPING;
    }
    
    /**
     * 业务行为：检查是否适合高级咨询服务
     * 
     * 中级及以上等级的企业适合接受高级的数字化转型咨询服务
     * 
     * @return 如果适合高级咨询返回true
     */
    public boolean isReadyForAdvancedConsulting() {
        return this.level >= INTERMEDIATE.level;
    }
    
    /**
     * 业务行为：获取推荐的咨询重点
     * 
     * 根据成熟度等级推荐咨询服务的重点领域
     * 
     * @return 推荐的咨询重点描述
     */
    public String getRecommendedConsultingFocus() {
        return switch (this) {
            case BEGINNER -> "基础设施建设、数字化工具选型、人员培训";
            case DEVELOPING -> "流程梳理与优化、系统集成、数据规范化";
            case INTERMEDIATE -> "数据分析能力建设、智能化应用、决策支持系统";
            case ADVANCED -> "AI技术应用、商业模式创新、生态合作";
            case EXPERT -> "行业标准制定、数字化生态建设、创新孵化";
        };
    }
    
    /**
     * 业务行为：评估转型难度
     * 
     * @param targetLevel 目标等级
     * @return 转型难度描述
     */
    public String assessTransformationDifficulty(DigitalMaturityLevel targetLevel) {
        int gap = calculateGapTo(targetLevel);
        
        if (gap <= 0) {
            return "无需转型或已达到目标等级";
        } else if (gap == 1) {
            return "轻度转型，预计3-6个月";
        } else if (gap == 2) {
            return "中度转型，预计6-12个月";
        } else if (gap == 3) {
            return "重度转型，预计12-18个月";
        } else {
            return "全面转型，预计18-24个月";
        }
    }
    
    /**
     * 静态工厂方法：根据等级数值获取对应的枚举
     * 
     * @param level 等级数值
     * @return 对应的数字化成熟度等级
     * @throws IllegalArgumentException 如果等级数值无效
     */
    public static DigitalMaturityLevel fromLevel(int level) {
        for (DigitalMaturityLevel maturityLevel : values()) {
            if (maturityLevel.level == level) {
                return maturityLevel;
            }
        }
        throw new IllegalArgumentException("无效的数字化成熟度等级：" + level);
    }
    
    /**
     * 静态工厂方法：根据名称获取对应的枚举
     * 
     * @param name 等级名称
     * @return 对应的数字化成熟度等级
     * @throws IllegalArgumentException 如果名称无效
     */
    public static DigitalMaturityLevel fromName(String name) {
        for (DigitalMaturityLevel maturityLevel : values()) {
            if (maturityLevel.name.equals(name)) {
                return maturityLevel;
            }
        }
        throw new IllegalArgumentException("无效的数字化成熟度等级名称：" + name);
    }
    
    /**
     * 获取完整的描述信息
     * 
     * @return 格式化的等级信息
     */
    @Override
    public String toString() {
        return String.format("%s(%d级) - %s: %s", name, level, title, description);
    }
}