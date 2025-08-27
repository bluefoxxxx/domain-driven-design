package com.manufacturing.cqrs.query;

import java.util.concurrent.CompletableFuture;

/**
 * 查询总线接口
 * 
 * CQRS查询总线职责：
 * - 查询路由：将查询请求路由到合适的处理器
 * - 缓存管理：提供查询结果缓存机制
 * - 性能优化：支持批量查询和异步处理
 * - 监控审计：记录查询执行情况
 */
public interface QueryBus {
    
    /**
     * 执行查询
     *
     * @param query 查询对象
     * @param <R> 查询结果类型
     * @return 查询结果
     */
    <R> R execute(Query query);
    
    /**
     * 异步执行查询
     *
     * @param query 查询对象
     * @param <R> 查询结果类型
     * @return 包含查询结果的Future
     */
    <R> CompletableFuture<R> executeAsync(Query query);
    
    /**
     * 注册查询处理器
     *
     * @param queryType 查询类型
     * @param handler 查询处理器
     * @param <Q> 查询类型
     * @param <R> 结果类型
     */
    <Q extends Query, R> void registerHandler(Class<Q> queryType, QueryHandler<Q, R> handler);
}