package com.wiseconsult.domain.task;

import com.wiseconsult.domain.shared.Identifier;
import lombok.EqualsAndHashCode;

import java.util.UUID;

/**
 * 任务标识符
 * 
 * 用于唯一标识系统中的任务实体。
 * 使用UUID作为底层值类型，确保全局唯一性。
 */
@EqualsAndHashCode(callSuper = true)
public final class TaskId extends Identifier<String> {
    
    /**
     * 私有构造函数
     * 
     * @param value UUID字符串值
     */
    private TaskId(String value) {
        super(value);
    }
    
    /**
     * 静态工厂方法：基于UUID字符串创建任务ID
     * 
     * @param value UUID字符串
     * @return 任务ID对象
     * @throws IllegalArgumentException 如果UUID格式不正确
     */
    public static TaskId of(String value) {
        return new TaskId(value);
    }
    
    /**
     * 静态工厂方法：基于UUID对象创建任务ID
     * 
     * @param uuid UUID对象
     * @return 任务ID对象
     */
    public static TaskId of(UUID uuid) {
        return new TaskId(uuid.toString());
    }
    
    /**
     * 静态工厂方法：生成新的任务ID
     * 
     * @return 新的任务ID对象
     */
    public static TaskId generate() {
        return new TaskId(UUID.randomUUID().toString());
    }
    
    /**
     * 静态工厂方法：尝试解析任务ID
     * 
     * @param value UUID字符串
     * @return 如果格式正确返回任务ID对象，否则返回null
     */
    public static TaskId tryParse(String value) {
        try {
            return new TaskId(value);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 验证UUID格式
     * 
     * @return 如果是有效的UUID格式返回true
     */
    @Override
    protected boolean validate() {
        try {
            UUID.fromString(value);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * 转换为UUID对象
     * 
     * @return UUID对象
     */
    public UUID toUuid() {
        return UUID.fromString(value);
    }
}