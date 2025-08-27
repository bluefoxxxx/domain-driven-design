package com.manufacturing.cqrs.query;

/**
 * 查询标记接口
 * 
 * CQRS查询设计原则：
 * - 只读操作：查询不会修改系统状态
 * - 优化导向：针对查询需求优化数据结构
 * - 缓存友好：支持各种缓存策略
 * - 投影定制：根据UI需求定制数据投影
 */
public interface Query {
}