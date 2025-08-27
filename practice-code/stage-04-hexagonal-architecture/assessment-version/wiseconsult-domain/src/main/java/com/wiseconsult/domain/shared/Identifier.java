package com.wiseconsult.domain.shared;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * 标识符基类
 * 
 * 所有领域实体的标识符都应该继承这个基类。
 * 标识符是值对象，具有不可变性和基于值的等价性。
 * 
 * @param <T> 标识符的实际值类型
 */
@Getter
@EqualsAndHashCode
@ToString
public abstract class Identifier<T> {
    
    /**
     * 标识符的实际值
     */
    protected final T value;
    
    /**
     * 构造函数
     * 
     * @param value 标识符值
     * @throws IllegalArgumentException 如果值为null
     */
    protected Identifier(T value) {
        if (value == null) {
            throw new IllegalArgumentException("标识符值不能为null");
        }
        this.value = value;
    }
    
    /**
     * 检查标识符是否为空
     * 对于字符串类型的标识符，检查是否为空字符串
     * 
     * @return 如果标识符为空返回true
     */
    public boolean isEmpty() {
        if (value instanceof String stringValue) {
            return stringValue.trim().isEmpty();
        }
        return false;
    }
    
    /**
     * 检查标识符是否有效
     * 
     * @return 如果标识符非空且有效返回true
     */
    public boolean isValid() {
        return !isEmpty() && validate();
    }
    
    /**
     * 验证标识符格式
     * 子类可以重写此方法以实现特定的验证逻辑
     * 
     * @return 如果标识符格式有效返回true
     */
    protected boolean validate() {
        return true;
    }
    
    /**
     * 获取标识符的字符串表示
     * 
     * @return 标识符的字符串形式
     */
    public String asString() {
        return value.toString();
    }
    
    /**
     * 比较两个标识符是否相同
     * 
     * @param other 要比较的标识符
     * @return 如果标识符相同返回true
     */
    public boolean sameValueAs(Identifier<T> other) {
        return other != null && this.equals(other);
    }
}