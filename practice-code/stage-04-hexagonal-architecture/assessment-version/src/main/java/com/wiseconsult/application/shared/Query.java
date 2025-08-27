package com.wiseconsult.application.shared;

/**
 * 查询接口
 * 
 * 所有应用层查询都应该实现此接口。
 * 查询代表数据检索请求，不应该修改系统状态。
 * 查询应该是不可变的值对象。
 */
public interface Query {
    
    /**
     * 验证查询的有效性
     * 默认实现返回true，子类可以重写以提供特定的验证逻辑
     * 
     * @return 如果查询有效返回true
     */
    default boolean isValid() {
        return true;
    }
    
    /**
     * 获取查询的唯一标识符
     * 默认使用对象的哈希码，子类可以重写以提供更有意义的标识符
     * 
     * @return 查询标识符
     */
    default String getQueryId() {
        return String.valueOf(this.hashCode());
    }
    
    /**
     * 获取查询类型名称
     * 
     * @return 查询类型名称
     */
    default String getQueryType() {
        return this.getClass().getSimpleName();
    }
}