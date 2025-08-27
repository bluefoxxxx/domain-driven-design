package com.wiseconsult.domain.shared;

import lombok.EqualsAndHashCode;

/**
 * 值对象基类
 * 
 * 所有领域值对象都应该继承这个基类。
 * 值对象具有以下特征：
 * 1. 不可变性：一旦创建，状态不可改变
 * 2. 基于值的等价性：两个值对象如果所有属性值都相同，则认为它们相等
 * 3. 可替换性：可以用一个值对象替换另一个相等的值对象
 * 4. 无标识符：值对象没有唯一标识符，完全由其属性值定义
 */
@EqualsAndHashCode
public abstract class ValueObject {
    
    /**
     * 验证值对象的不变条件
     * 子类应该重写此方法以实现特定的业务规则验证
     * 
     * @throws IllegalArgumentException 如果不变条件不满足
     */
    protected void validate() {
        // 默认实现，子类可以重写
    }
    
    /**
     * 检查值对象是否有效
     * 
     * @return 如果值对象满足所有业务规则返回true
     */
    public boolean isValid() {
        try {
            validate();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 比较两个值对象是否具有相同的值
     * 
     * @param other 要比较的值对象
     * @return 如果值对象具有相同的值返回true
     */
    public boolean sameValueAs(ValueObject other) {
        return other != null && this.equals(other);
    }
    
    /**
     * 获取值对象的字符串表示
     * 子类可以重写此方法以提供更有意义的字符串表示
     * 
     * @return 值对象的字符串形式
     */
    @Override
    public String toString() {
        return String.format("%s[%s]", 
            getClass().getSimpleName(), 
            getStringRepresentation()
        );
    }
    
    /**
     * 获取值对象的字符串表示内容
     * 子类应该重写此方法以提供具体的字符串内容
     * 
     * @return 值对象的字符串内容
     */
    protected String getStringRepresentation() {
        return super.toString();
    }
}