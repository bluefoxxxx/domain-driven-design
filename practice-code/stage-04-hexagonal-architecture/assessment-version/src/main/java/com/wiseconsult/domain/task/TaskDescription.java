package com.wiseconsult.domain.task;

import com.wiseconsult.domain.shared.ValueObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * 任务描述值对象
 * 
 * 封装任务详细描述的业务规则和验证逻辑。
 * 支持富文本内容和格式验证。
 */
@Getter
@EqualsAndHashCode(callSuper = true)
public final class TaskDescription extends ValueObject {
    
    /**
     * 最大长度限制
     */
    private static final int MAX_LENGTH = 2000;
    
    /**
     * 描述内容
     */
    private final String value;
    
    /**
     * 私有构造函数，通过静态工厂方法创建
     * 
     * @param value 描述内容
     */
    private TaskDescription(String value) {
        this.value = value != null ? value.trim() : "";
        validate();
    }
    
    /**
     * 静态工厂方法：创建任务描述对象
     * 
     * @param value 描述内容
     * @return 任务描述对象
     * @throws IllegalArgumentException 如果描述内容不符合业务规则
     */
    public static TaskDescription of(String value) {
        return new TaskDescription(value);
    }
    
    /**
     * 静态工厂方法：创建空的任务描述
     * 
     * @return 空的任务描述对象
     */
    public static TaskDescription empty() {
        return new TaskDescription("");
    }
    
    /**
     * 静态工厂方法：尝试创建任务描述对象
     * 
     * @param value 描述内容
     * @return 如果格式正确返回任务描述对象，否则返回null
     */
    public static TaskDescription tryCreate(String value) {
        try {
            return new TaskDescription(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    /**
     * 验证描述内容
     * 
     * @throws IllegalArgumentException 如果描述内容不符合业务规则
     */
    @Override
    protected void validate() {
        if (value != null && value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                String.format("任务描述长度不能超过%d个字符", MAX_LENGTH)
            );
        }
    }
    
    /**
     * 检查描述是否为空
     * 
     * @return 如果描述为空返回true
     */
    public boolean isEmpty() {
        return value == null || value.trim().isEmpty();
    }
    
    /**
     * 检查描述是否有内容
     * 
     * @return 如果描述有内容返回true
     */
    public boolean hasContent() {
        return !isEmpty();
    }
    
    /**
     * 获取描述长度
     * 
     * @return 描述字符长度
     */
    public int length() {
        return value != null ? value.length() : 0;
    }
    
    /**
     * 检查描述是否包含指定关键词
     * 
     * @param keyword 关键词
     * @return 如果包含关键词返回true
     */
    public boolean contains(String keyword) {
        if (keyword == null || keyword.trim().isEmpty() || isEmpty()) {
            return false;
        }
        return value.toLowerCase().contains(keyword.toLowerCase());
    }
    
    /**
     * 获取描述的预览文本
     * 如果描述超过指定长度，则截断并添加省略号
     * 
     * @param maxLength 最大预览长度
     * @return 预览文本
     */
    public String getPreview(int maxLength) {
        if (isEmpty()) {
            return "无描述";
        }
        
        if (value.length() <= maxLength) {
            return value;
        }
        
        return value.substring(0, maxLength - 3) + "...";
    }
    
    /**
     * 计算描述的阅读时间（基于平均阅读速度）
     * 假设平均阅读速度为每分钟200个汉字或300个英文单词
     * 
     * @return 预估阅读时间（分钟）
     */
    public int getEstimatedReadingTimeMinutes() {
        if (isEmpty()) {
            return 0;
        }
        
        // 简单估算：中文按字符计算，英文按单词计算
        int chineseChars = countChineseCharacters();
        int englishWords = countEnglishWords();
        
        double readingTime = (chineseChars / 200.0) + (englishWords / 300.0);
        return Math.max(1, (int) Math.ceil(readingTime));
    }
    
    /**
     * 统计中文字符数量
     * 
     * @return 中文字符数量
     */
    private int countChineseCharacters() {
        if (isEmpty()) {
            return 0;
        }
        
        return (int) value.chars()
            .filter(ch -> ch >= 0x4E00 && ch <= 0x9FFF)
            .count();
    }
    
    /**
     * 统计英文单词数量
     * 
     * @return 英文单词数量
     */
    private int countEnglishWords() {
        if (isEmpty()) {
            return 0;
        }
        
        // 简单的单词统计：以空格、标点符号分割
        String englishText = value.replaceAll("[\\u4E00-\\u9FFF]", "");
        String[] words = englishText.trim().split("\\s+");
        return words.length > 0 && !words[0].isEmpty() ? words.length : 0;
    }
    
    /**
     * 更新描述内容
     * 由于值对象的不可变性，返回新的描述对象
     * 
     * @param newValue 新的描述内容
     * @return 新的任务描述对象
     */
    public TaskDescription update(String newValue) {
        return new TaskDescription(newValue);
    }
    
    /**
     * 获取字符串表示
     * 
     * @return 描述内容
     */
    @Override
    public String toString() {
        return value;
    }
    
    /**
     * 获取值对象的字符串表示内容
     * 
     * @return 描述内容
     */
    @Override
    protected String getStringRepresentation() {
        return isEmpty() ? "空描述" : getPreview(50);
    }
}