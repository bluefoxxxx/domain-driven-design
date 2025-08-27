package com.wiseconsult.application.shared;

/**
 * 命令接口
 * 
 * 所有应用层命令都应该实现此接口。
 * 命令代表用户意图，包含执行业务操作所需的所有数据。
 * 命令应该是不可变的值对象。
 */
public interface Command {
    
    /**
     * 验证命令的有效性
     * 默认实现返回true，子类可以重写以提供特定的验证逻辑
     * 
     * @return 如果命令有效返回true
     */
    default boolean isValid() {
        return true;
    }
    
    /**
     * 获取命令的唯一标识符
     * 默认使用对象的哈希码，子类可以重写以提供更有意义的标识符
     * 
     * @return 命令标识符
     */
    default String getCommandId() {
        return String.valueOf(this.hashCode());
    }
    
    /**
     * 获取命令类型名称
     * 
     * @return 命令类型名称
     */
    default String getCommandType() {
        return this.getClass().getSimpleName();
    }
}