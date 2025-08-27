package com.wiseconsult.application.common;

import lombok.Getter;

import java.util.List;

/**
 * 分页结果对象
 * 
 * 封装分页查询的结果信息。
 * 
 * TODO: 实现分页结果的完整功能
 */
@Getter
public final class PagedResult<T> {
    
    private final List<T> items;
    private final long totalCount;
    private final int page;
    private final int size;
    private final int totalPages;
    private final boolean hasNext;
    private final boolean hasPrevious;
    
    public PagedResult(List<T> items, long totalCount, int page, int size) {
        this.items = items != null ? List.copyOf(items) : List.of();
        this.totalCount = totalCount;
        this.page = page;
        this.size = size;
        this.totalPages = (int) Math.ceil((double) totalCount / size);
        this.hasNext = page + 1 < totalPages;
        this.hasPrevious = page > 0;
    }
    
    // TODO: 实现静态工厂方法和业务方法
}