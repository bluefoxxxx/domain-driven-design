package com.ddd.framework.domain;

/**
 * DDD标识符标记接口
 * 
 * 作用说明：
 * - 标记所有用作实体ID的类型
 * - 提供类型安全保障
 * - 便于框架统一处理标识符
 * 
 * 实现要求：
 * 1. 实现类必须是不可变的（推荐使用record）
 * 2. 必须正确实现equals()和hashCode()方法
 * 3. 必须有合适的toString()方法用于调试
 * 4. 建议提供静态工厂方法用于创建
 * 
 * 使用示例：
 * <pre>
 * public record CustomerId(String value) implements Identifier {
 *     public CustomerId {
 *         Objects.requireNonNull(value, "客户ID不能为空");
 *         if (value.isBlank()) {
 *             throw new IllegalArgumentException("客户ID不能为空字符串");
 *         }
 *     }
 *     
 *     public static CustomerId generate() {
 *         return new CustomerId(UUID.randomUUID().toString());
 *     }
 * }
 * </pre>
 */
public interface Identifier {
    
    /**
     * 获取标识符的字符串表示
     * 用于持久化、日志记录、调试等场景
     * 
     * @return 标识符字符串值
     */
    default String asString() {
        return toString();
    }
}