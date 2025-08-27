package com.wiseconsult.legacy.util;

/**
 * 统一返回结果封装类 - 遗留系统中的通用模式
 * 
 * 这是遗留系统中非常常见的Result包装模式：
 * 1. 统一返回格式：成功/失败状态、数据、错误信息
 * 2. 类型安全：使用泛型支持不同的数据类型
 * 3. 链式调用：提供静态工厂方法便于创建
 * 4. 状态检查：提供便捷的成功/失败检查方法
 * 
 * 优点：
 * - 统一的API返回格式
 * - 明确的成功/失败状态
 * - 类型安全的数据承载
 * 
 * 缺点：
 * - 增加了代码复杂度
 * - 可能被过度使用
 * - 错误信息表达力有限
 */
public class Result<T> {
    
    /**
     * 是否成功
     */
    private boolean success;
    
    /**
     * 返回数据
     */
    private T data;
    
    /**
     * 错误代码
     */
    private String errorCode;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 时间戳
     */
    private long timestamp;
    
    // ============================================
    // 私有构造函数 - 强制使用工厂方法
    // ============================================
    
    private Result() {
        this.timestamp = System.currentTimeMillis();
    }
    
    private Result(boolean success, T data, String errorCode, String errorMessage) {
        this.success = success;
        this.data = data;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.timestamp = System.currentTimeMillis();
    }
    
    // ============================================
    // 静态工厂方法 - 创建成功结果
    // ============================================
    
    /**
     * 创建成功结果（无数据）
     * 
     * @param <T> 数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.success = true;
        return result;
    }
    
    /**
     * 创建成功结果（带数据）
     * 
     * @param data 返回数据
     * @param <T> 数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.success = true;
        result.data = data;
        return result;
    }
    
    // ============================================
    // 静态工厂方法 - 创建失败结果
    // ============================================
    
    /**
     * 创建失败结果（仅错误信息）
     * 
     * @param errorMessage 错误信息
     * @param <T> 数据类型
     * @return 失败结果
     */
    public static <T> Result<T> error(String errorMessage) {
        Result<T> result = new Result<>();
        result.success = false;
        result.errorMessage = errorMessage;
        return result;
    }
    
    /**
     * 创建失败结果（错误代码和错误信息）
     * 
     * @param errorCode 错误代码
     * @param errorMessage 错误信息
     * @param <T> 数据类型
     * @return 失败结果
     */
    public static <T> Result<T> error(String errorCode, String errorMessage) {
        Result<T> result = new Result<>();
        result.success = false;
        result.errorCode = errorCode;
        result.errorMessage = errorMessage;
        return result;
    }
    
    /**
     * 创建失败结果（从异常）
     * 
     * @param exception 异常对象
     * @param <T> 数据类型
     * @return 失败结果
     */
    public static <T> Result<T> error(Exception exception) {
        Result<T> result = new Result<>();
        result.success = false;
        result.errorMessage = exception.getMessage();
        return result;
    }
    
    // ============================================
    // 便捷的状态检查方法
    // ============================================
    
    /**
     * 检查是否成功
     * 
     * @return 成功返回true，失败返回false
     */
    public boolean isSuccess() {
        return success;
    }
    
    /**
     * 检查是否失败
     * 
     * @return 失败返回true，成功返回false
     */
    public boolean isFailure() {
        return !success;
    }
    
    /**
     * 检查是否有数据
     * 
     * @return 有数据返回true，无数据返回false
     */
    public boolean hasData() {
        return data != null;
    }
    
    /**
     * 检查是否有错误信息
     * 
     * @return 有错误信息返回true，无错误信息返回false
     */
    public boolean hasErrorMessage() {
        return errorMessage != null && !errorMessage.trim().isEmpty();
    }
    
    // ============================================
    // Getter/Setter方法
    // ============================================
    
    public boolean getSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public T getData() {
        return data;
    }
    
    public void setData(T data) {
        this.data = data;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public String getMessage() {
        return errorMessage; // 为了兼容性，提供getMessage方法
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    // ============================================
    // 便捷的数据获取方法
    // ============================================
    
    /**
     * 获取数据，如果失败则返回null
     * 
     * @return 成功时返回数据，失败时返回null
     */
    public T getDataOrNull() {
        return isSuccess() ? data : null;
    }
    
    /**
     * 获取数据，如果失败则返回默认值
     * 
     * @param defaultValue 默认值
     * @return 成功时返回数据，失败时返回默认值
     */
    public T getDataOrDefault(T defaultValue) {
        return isSuccess() ? data : defaultValue;
    }
    
    /**
     * 获取数据，如果失败则抛出异常
     * 
     * @return 成功时返回数据
     * @throws RuntimeException 失败时抛出运行时异常
     */
    public T getDataOrThrow() {
        if (isSuccess()) {
            return data;
        } else {
            throw new RuntimeException("操作失败：" + errorMessage);
        }
    }
    
    // ============================================
    // 对象方法重写
    // ============================================
    
    @Override
    public String toString() {
        if (success) {
            return String.format("Result{success=true, data=%s, timestamp=%d}", 
                               data, timestamp);
        } else {
            return String.format("Result{success=false, errorCode='%s', errorMessage='%s', timestamp=%d}", 
                               errorCode, errorMessage, timestamp);
        }
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Result<?> result = (Result<?>) obj;
        
        if (success != result.success) return false;
        if (data != null ? !data.equals(result.data) : result.data != null) return false;
        if (errorCode != null ? !errorCode.equals(result.errorCode) : result.errorCode != null) return false;
        return errorMessage != null ? errorMessage.equals(result.errorMessage) : result.errorMessage == null;
    }
    
    @Override
    public int hashCode() {
        int result = success ? 1 : 0;
        result = 31 * result + (data != null ? data.hashCode() : 0);
        result = 31 * result + (errorCode != null ? errorCode.hashCode() : 0);
        result = 31 * result + (errorMessage != null ? errorMessage.hashCode() : 0);
        return result;
    }
}