package com.wiseconsult.domain.shared;

import lombok.EqualsAndHashCode;

import java.util.UUID;

/**
 * 用户标识符
 * 
 * 作为共享内核的一部分，用于在不同限界上下文中引用用户。
 * 使用UUID作为底层值类型，确保全局唯一性。
 */
@EqualsAndHashCode(callSuper = true)
public final class UserId extends Identifier<String> {
    
    /**
     * 私有构造函数
     * 
     * @param value UUID字符串值
     */
    private UserId(String value) {
        super(value);
    }
    
    /**
     * 静态工厂方法：基于UUID字符串创建用户ID
     * 
     * @param value UUID字符串
     * @return 用户ID对象
     * @throws IllegalArgumentException 如果UUID格式不正确
     */
    public static UserId of(String value) {
        return new UserId(value);
    }
    
    /**
     * 静态工厂方法：基于UUID对象创建用户ID
     * 
     * @param uuid UUID对象
     * @return 用户ID对象
     */
    public static UserId of(UUID uuid) {
        return new UserId(uuid.toString());
    }
    
    /**
     * 静态工厂方法：生成新的用户ID
     * 
     * @return 新的用户ID对象
     */
    public static UserId generate() {
        return new UserId(UUID.randomUUID().toString());
    }
    
    /**
     * 静态工厂方法：尝试解析用户ID
     * 
     * @param value UUID字符串
     * @return 如果格式正确返回用户ID对象，否则返回null
     */
    public static UserId tryParse(String value) {
        try {
            return new UserId(value);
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
    
    /**
     * 检查是否为系统用户ID
     * 系统用户ID使用特殊的UUID值：00000000-0000-0000-0000-000000000000
     * 
     * @return 如果是系统用户ID返回true
     */
    public boolean isSystemUser() {
        return "00000000-0000-0000-0000-000000000000".equals(value);
    }
    
    /**
     * 创建系统用户ID
     * 
     * @return 系统用户ID
     */
    public static UserId systemUser() {
        return new UserId("00000000-0000-0000-0000-000000000000");
    }
}