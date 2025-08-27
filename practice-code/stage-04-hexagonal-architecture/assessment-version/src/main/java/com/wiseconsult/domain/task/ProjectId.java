package com.wiseconsult.domain.task;

import com.wiseconsult.domain.shared.Identifier;
import lombok.EqualsAndHashCode;

import java.util.UUID;

/**
 * 项目标识符
 * 
 * 用于在任务管理域中引用项目。
 * 这是一个防腐层，避免任务管理域直接依赖项目管理域的内部结构。
 */
@EqualsAndHashCode(callSuper = true)
public final class ProjectId extends Identifier<String> {
    
    /**
     * 私有构造函数
     * 
     * @param value UUID字符串值
     */
    private ProjectId(String value) {
        super(value);
    }
    
    /**
     * 静态工厂方法：基于UUID字符串创建项目ID
     * 
     * @param value UUID字符串
     * @return 项目ID对象
     * @throws IllegalArgumentException 如果UUID格式不正确
     */
    public static ProjectId of(String value) {
        return new ProjectId(value);
    }
    
    /**
     * 静态工厂方法：基于UUID对象创建项目ID
     * 
     * @param uuid UUID对象
     * @return 项目ID对象
     */
    public static ProjectId of(UUID uuid) {
        return new ProjectId(uuid.toString());
    }
    
    /**
     * 静态工厂方法：生成新的项目ID
     * 
     * @return 新的项目ID对象
     */
    public static ProjectId generate() {
        return new ProjectId(UUID.randomUUID().toString());
    }
    
    /**
     * 静态工厂方法：尝试解析项目ID
     * 
     * @param value UUID字符串
     * @return 如果格式正确返回项目ID对象，否则返回null
     */
    public static ProjectId tryParse(String value) {
        try {
            return new ProjectId(value);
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