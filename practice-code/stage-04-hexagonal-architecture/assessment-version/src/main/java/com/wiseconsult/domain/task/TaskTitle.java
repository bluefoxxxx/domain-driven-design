package com.wiseconsult.domain.task;

import com.wiseconsult.domain.shared.ValueObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * 任务标题值对象
 * 
 * 封装任务标题的业务规则和验证逻辑。
 * 确保任务标题符合业务要求。
 */
@Getter
@EqualsAndHashCode(callSuper = true)
public final class TaskTitle extends ValueObject {
    
    /**
     * 最小长度限制
     */
    private static final int MIN_LENGTH = 3;
    
    /**
     * 最大长度限制
     */
    private static final int MAX_LENGTH = 200;
    
    /**
     * 标题内容
     */
    private final String value;
    
    /**
     * 私有构造函数，通过静态工厂方法创建
     * 
     * @param value 标题内容
     */
    private TaskTitle(String value) {
        this.value = value.trim();
        validate();
    }
    
    /**
     * 静态工厂方法：创建任务标题对象
     * 
     * @param value 标题内容
     * @return 任务标题对象
     * @throws IllegalArgumentException 如果标题内容不符合业务规则
     */
    public static TaskTitle of(String value) {
        return new TaskTitle(value);
    }
    
    /**
     * 静态工厂方法：尝试创建任务标题对象
     * 
     * @param value 标题内容
     * @return 如果格式正确返回任务标题对象，否则返回null
     */
    public static TaskTitle tryCreate(String value) {
        try {
            return new TaskTitle(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    /**
     * 验证标题内容
     * 
     * @throws IllegalArgumentException 如果标题内容不符合业务规则
     */
    @Override
    protected void validate() {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("任务标题不能为空");
        }
        
        if (value.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(
                String.format("任务标题长度不能少于%d个字符", MIN_LENGTH)
            );
        }
        
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                String.format("任务标题长度不能超过%d个字符", MAX_LENGTH)
            );
        }
        
        // 检查是否包含非法字符
        if (value.matches(".*[<>\"'&].*")) {
            throw new IllegalArgumentException("任务标题不能包含特殊字符：< > \" ' &");
        }
    }
    
    /**
     * 获取标题长度
     * 
     * @return 标题字符长度
     */
    public int length() {
        return value.length();
    }
    
    /**
     * 检查标题是否包含指定关键词
     * 
     * @param keyword 关键词
     * @return 如果包含关键词返回true
     */
    public boolean contains(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return false;
        }
        return value.toLowerCase().contains(keyword.toLowerCase());
    }
    
    /**
     * 获取标题的简短版本（用于显示）
     * 如果标题超过指定长度，则截断并添加省略号
     * 
     * @param maxLength 最大显示长度
     * @return 简短版本的标题
     */
    public String toShortString(int maxLength) {
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }
    
    /**
     * 检查是否为紧急任务
     * 基于标题中的关键词判断
     * 
     * @return 如果是紧急任务返回true
     */
    public boolean isUrgent() {
        String lowerCase = value.toLowerCase();
        return lowerCase.contains("紧急") || 
               lowerCase.contains("急") ||
               lowerCase.contains("urgent") ||
               lowerCase.contains("asap") ||
               lowerCase.contains("立即") ||
               lowerCase.contains("马上");
    }
    
    /**
     * 获取字符串表示
     * 
     * @return 标题内容
     */
    @Override
    public String toString() {
        return value;
    }
    
    /**
     * 获取值对象的字符串表示内容
     * 
     * @return 标题内容
     */
    @Override
    protected String getStringRepresentation() {
        return value;
    }
}