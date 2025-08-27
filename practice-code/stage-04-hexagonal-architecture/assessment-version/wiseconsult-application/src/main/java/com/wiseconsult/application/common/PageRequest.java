package com.wiseconsult.application.common;

import lombok.Getter;

/**
 * 分页请求对象
 * 
 * 封装分页查询的参数信息。
 * 
 * TODO: 实现分页请求的完整功能
 */
@Getter
public final class PageRequest {
    
    private final int page;
    private final int size;
    private final String sortBy;
    private final SortDirection direction;
    
    public PageRequest(int page, int size) {
        this(page, size, null, SortDirection.ASC);
    }
    
    public PageRequest(int page, int size, String sortBy, SortDirection direction) {
        // TODO: 实现参数验证
        this.page = Math.max(0, page);
        this.size = Math.min(Math.max(1, size), 100); // 限制最大页面大小
        this.sortBy = sortBy;
        this.direction = direction != null ? direction : SortDirection.ASC;
    }
    
    public int getOffset() {
        return page * size;
    }
    
    public enum SortDirection {
        ASC, DESC
    }
}