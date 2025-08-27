package com.wiseconsult.adapter.web.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 分页响应格式
 * 
 * 用于API的分页响应，包含数据和分页信息。
 * 
 * TODO: 实现分页响应的完整功能
 */
@Data
@AllArgsConstructor
public class PagedResponse<T> {
    
    private List<T> items;
    private long totalCount;
    private int page;
    private int size;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;
    
    // TODO: 实现静态工厂方法
    public static <T> PagedResponse<T> from(Object pagedResult) {
        throw new UnsupportedOperationException("请实现从分页结果创建响应的逻辑");
    }
}