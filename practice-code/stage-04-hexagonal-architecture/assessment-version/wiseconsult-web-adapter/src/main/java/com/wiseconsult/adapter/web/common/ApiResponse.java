package com.wiseconsult.adapter.web.common;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 统一API响应格式
 * 
 * 提供统一的HTTP响应格式，包含状态码、消息和数据。
 * 
 * TODO: 实现API响应的完整功能
 */
@Data
@AllArgsConstructor
public class ApiResponse<T> {
    
    private boolean success;
    private String message;
    private T data;
    private String errorCode;
    
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "操作成功", data, null);
    }
    
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, null);
    }
    
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, null);
    }
    
    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return new ApiResponse<>(false, message, null, errorCode);
    }
    
    // TODO: 添加更多便利方法
}