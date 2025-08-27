package com.wiseconsult.domain.consultant;

import com.ddd.framework.domain.ValueObject;

import java.util.Objects;
import java.util.Set;

/**
 * 技能值对象
 * 
 * 【业务背景】：
 * 技能是咨询师能力的核心体现，包含技能名称、类别、描述等信息
 * 用于项目匹配、能力评估、职业发展规划等业务场景
 * 
 * TODO 1: 实现技能值对象
 * 
 * 属性设计：
 * - name: String (技能名称，如"Java开发")
 * - category: SkillCategory (技能类别)
 * - description: String (技能描述)
 * - tags: Set<String> (技能标签，用于检索和分类)
 * 
 * @param name 技能名称
 * @param category 技能类别  
 * @param description 技能描述
 * @param tags 技能标签集合
 */
public record Skill(
    String name,
    SkillCategory category,
    String description,
    Set<String> tags
) implements ValueObject {
    
    /**
     * TODO 2: 实现紧凑构造函数
     * 
     * 验证规则：
     * 1. 技能名称不能为空
     * 2. 技能类别不能为null
     * 3. 描述不能为空（可以为空字符串）
     * 4. 标签集合不能为null（可以为空集合）
     * 5. 技能名称长度限制(2-50字符)
     */
    public Skill {
        // TODO: 实现技能验证逻辑
    }
    
    /**
     * TODO 3: 实现静态工厂方法 - create()
     * 
     * @param name 技能名称
     * @param category 技能类别
     * @return 技能对象
     */
    public static Skill create(String name, SkillCategory category) {
        // TODO: 实现技能创建逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 4: 实现静态工厂方法 - createWithDescription()
     * 
     * @param name 技能名称
     * @param category 技能类别
     * @param description 技能描述
     * @return 技能对象
     */
    public static Skill createWithDescription(String name, SkillCategory category, String description) {
        // TODO: 实现带描述的技能创建逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 5: 实现业务行为 - matches()
     * 
     * 判断技能是否匹配给定的搜索条件
     * 
     * @param searchTerm 搜索词
     * @return 如果匹配返回true
     */
    public boolean matches(String searchTerm) {
        // TODO: 实现技能匹配逻辑
        // 提示：检查名称、描述、标签是否包含搜索词
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 6: 实现业务行为 - hasTag()
     * 
     * 检查是否包含指定标签
     * 
     * @param tag 标签名
     * @return 如果包含标签返回true
     */
    public boolean hasTag(String tag) {
        // TODO: 实现标签检查逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 7: 实现业务行为 - addTag()
     * 
     * 添加新标签（返回新的技能对象，保持不可变性）
     * 
     * @param tag 新标签
     * @return 包含新标签的技能对象
     */
    public Skill addTag(String tag) {
        // TODO: 实现添加标签逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 8: 实现业务行为 - removeTag()
     * 
     * 移除标签（返回新的技能对象）
     * 
     * @param tag 要移除的标签
     * @return 移除标签后的技能对象
     */
    public Skill removeTag(String tag) {
        // TODO: 实现移除标签逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 9: 实现业务行为 - isSimilarTo()
     * 
     * 判断与另一个技能是否相似
     * 
     * @param other 另一个技能
     * @return 相似度评分 (0-1之间)
     */
    public double calculateSimilarity(Skill other) {
        // TODO: 实现技能相似度计算逻辑
        return 0.0; // 替换为实际实现
    }
    
    /**
     * TODO 10: 实现ValueObject接口方法
     */
    @Override
    public boolean isValid() {
        // TODO: 实现有效性检查逻辑
        return false; // 替换为实际实现
    }
    
    @Override
    public String describe() {
        // TODO: 实现描述逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 11: 重写toString方法
     * 
     * @return 格式化的技能信息
     */
    @Override
    public String toString() {
        // TODO: 实现toString方法
        return String.format("Skill{name='%s', category=%s}", name, category);
    }
}