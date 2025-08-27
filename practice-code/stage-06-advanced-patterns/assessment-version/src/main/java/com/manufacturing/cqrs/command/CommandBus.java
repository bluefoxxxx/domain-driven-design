package com.manufacturing.cqrs.command;

import java.util.concurrent.CompletableFuture;

/**
 * 命令总线接口
 * 
 * 命令总线是CQRS架构中的核心组件，负责：
 * - 命令的路由和分发
 * - 命令处理的协调
 * - 横切关注点的统一处理（日志、监控、事务等）
 * 
 * TODO 任务：实现DefaultCommandBus
 * 位置：com.manufacturing.cqrs.command.impl.DefaultCommandBus
 * 
 * 实现要点：
 * 1. 维护命令处理器的注册表
 * 2. 实现命令到处理器的路由逻辑
 * 3. 支持同步和异步命令处理
 * 4. 集成命令拦截器链
 * 5. 提供完整的异常处理和日志记录
 */
public interface CommandBus {
    
    /**
     * 同步执行命令
     * 
     * TODO：实现命令处理流程
     * 1. 命令验证：检查命令格式和权限
     * 2. 处理器路由：找到对应的命令处理器
     * 3. 前置拦截：执行命令拦截器（日志、监控等）
     * 4. 命令执行：调用处理器执行业务逻辑
     * 5. 后置处理：执行后置拦截器和结果处理
     * 
     * @param command 要执行的命令
     * @return 命令执行结果
     */
    CommandResult send(Command command);
    
    /**
     * 异步执行命令
     * 
     * TODO：实现异步处理机制
     * - 使用线程池执行命令处理
     * - 支持背压控制
     * - 提供执行状态监控
     * 
     * @param command 要执行的命令
     * @return 包含执行结果的Future
     */
    CompletableFuture<CommandResult> sendAsync(Command command);
    
    /**
     * 注册命令处理器
     * 
     * TODO：实现处理器注册机制
     * - 支持运行时动态注册
     * - 验证处理器的正确性
     * - 处理重复注册的情况
     * 
     * @param handler 命令处理器
     * @param <T> 命令类型
     */
    <T extends Command> void registerHandler(CommandHandler<T> handler);
    
    /**
     * 取消注册命令处理器
     * 
     * @param commandType 命令类型
     */
    void unregisterHandler(Class<? extends Command> commandType);
    
    /**
     * 检查是否存在指定命令的处理器
     * 
     * @param commandType 命令类型
     * @return 是否存在处理器
     */
    boolean hasHandler(Class<? extends Command> commandType);
    
    /**
     * 获取注册的处理器数量
     * 用于监控和调试
     */
    int getHandlerCount();
}