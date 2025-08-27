package com.wiseconsult.domain.customer;

import com.ddd.framework.domain.Identifier;

import java.util.Objects;
import java.util.UUID;

/**
 * 客户标识值对象
 * 
 * 【DDD实践要点】：
 * 1. 值对象用于封装具有业务含义的基本数据类型
 * 2. 值对象必须是不可变的 - 使用record关键字可以自动实现
 * 3. 值对象应该包含业务验证逻辑，确保数据的有效性
 * 4. 标识符值对象实现Identifier接口，用于标识聚合根
 * 
 * 【学习目标】：
 * - 理解值对象的核心特征：不可变性、相等性基于值比较
 * - 掌握record语法和紧凑构造函数的使用
 * - 学会在构造时进行业务规则验证
 * - 理解静态工厂方法的作用和优势
 * 
 * 【TODO任务】：
 * 请根据以下要求完成CustomerId值对象的实现
 * 
 * @param value 客户标识值
 */
public record CustomerId(String value) implements Identifier {
    
    /**
     * TODO 1: 完成紧凑构造函数
     * 
     * 要求：
     * 1. 验证value不能为null
     * 2. 去除前后空格
     * 3. 验证去空格后不能为empty
     * 4. 如果是UUID格式（长度36且包含"-"），验证格式正确性
     * 
     * 提示：
     * - 使用Objects.requireNonNull()进行null检查
     * - 使用value.trim()去除空格  
     * - 使用UUID.fromString()验证UUID格式
     * - 在验证失败时抛出IllegalArgumentException
     */
    public CustomerId {
        // TODO: 在这里实现参数验证逻辑
        // 参考教学版本或者根据上面的提示独立实现
    }
    
    /**
     * TODO 2: 实现静态工厂方法 - generate()
     * 
     * 要求：
     * 1. 生成新的UUID作为客户ID
     * 2. 返回新的CustomerId实例
     * 
     * 提示：
     * - 使用UUID.randomUUID().toString()生成UUID字符串
     * - 调用CustomerId构造函数创建实例
     */
    public static CustomerId generate() {
        // TODO: 实现ID生成逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 3: 实现静态工厂方法 - fromString()
     * 
     * 要求：
     * 1. 从字符串创建CustomerId
     * 2. 用于外部系统导入、数据库加载等场景
     * 
     * @param value 客户ID字符串值
     * @return 客户ID对象
     */
    public static CustomerId fromString(String value) {
        // TODO: 实现从字符串创建的逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 4: 实现业务方法 - isSystemGenerated()
     * 
     * 要求：
     * 1. 检查是否是系统生成的ID（UUID格式）
     * 2. 返回boolean值
     * 
     * 业务规则：UUID格式的特征是长度36且包含"-"
     * 
     * @return 如果是系统生成ID返回true
     */
    public boolean isSystemGenerated() {
        // TODO: 实现系统生成ID判断逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 5: 实现业务方法 - getDisplayFormat()
     * 
     * 要求：
     * 1. 为长ID提供友好的显示格式
     * 2. 对于UUID：显示前8位+后4位，中间用"..."
     * 3. 对于其他ID：超过12位则截取，格式为"前9位..."
     * 
     * @return 用于显示的客户ID格式
     */
    public String getDisplayFormat() {
        // TODO: 实现显示格式转换逻辑
        return null; // 替换为实际实现
    }
    
    /**
     * 实现Identifier接口的方法
     * 
     * @return 客户ID的字符串表示
     */
    @Override
    public String asString() {
        return value;
    }
}