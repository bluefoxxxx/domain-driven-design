package com.ddd.framework.domain;

/**
 * DDD值对象标记接口
 * 
 * 核心概念：
 * - 值对象描述事物的特征，关注"是什么"而非"是谁"
 * - 值对象是不可变的，创建后不能修改
 * - 值对象的相等性基于所有属性值，而非标识
 * - 值对象可以自由复制和传递，无生命周期概念
 * 
 * 设计原则：
 * 1. 不变性：一旦创建，对象状态不可改变
 * 2. 相等性：基于值比较，而非引用比较
 * 3. 无副作用：所有方法都不应该改变对象状态
 * 4. 自验证：在构造时验证业务规则
 * 
 * 实现建议：
 * - 使用Java 17+ record实现值对象
 * - 在构造函数中进行业务规则验证
 * - 提供有意义的业务方法
 * - 确保所有字段都是final的
 * 
 * 使用示例：
 * <pre>
 * public record ProjectName(String value) implements ValueObject {
 *     public ProjectName {
 *         Objects.requireNonNull(value, "项目名称不能为空");
 *         if (value.trim().length() < 5) {
 *             throw new IllegalArgumentException("项目名称长度不能少于5个字符");
 *         }
 *     }
 *     
 *     public String abbreviate(int maxLength) {
 *         return value.length() <= maxLength ? 
 *             value : value.substring(0, maxLength - 3) + "...";
 *     }
 * }
 * </pre>
 * 
 * 常见的值对象类型：
 * - 基本值：姓名、邮箱、电话号码、ISBN等
 * - 数量值：金额、重量、长度、时间段等  
 * - 复合值：地址、坐标、范围、规格等
 * - 枚举值：状态、类型、等级、分类等
 */
public interface ValueObject {
    
    /**
     * 验证值对象是否有效
     * 
     * 说明：
     * - 默认实现返回true，子类可以覆盖提供具体验证逻辑
     * - 建议在构造函数中直接验证，而不是依赖此方法
     * - 此方法主要用于运行时动态验证场景
     * 
     * @return 如果值对象有效返回true，否则返回false
     */
    default boolean isValid() {
        return true;
    }
    
    /**
     * 获取值对象的描述性表示
     * 
     * 说明：
     * - 用于日志记录、调试输出、用户界面展示等
     * - 应该返回人类可读的格式
     * - 不应该包含敏感信息
     * 
     * @return 值对象的描述字符串
     */
    default String describe() {
        return toString();
    }
}