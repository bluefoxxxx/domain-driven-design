package com.wiseconsult.domain.shared;

/**
 * 领域异常基类
 * 
 * 所有业务规则违反和领域逻辑错误都应该抛出此异常的子类。
 * 领域异常表示业务逻辑层面的错误，而非技术层面的错误。
 */
public abstract class DomainException extends RuntimeException {
    
    /**
     * 错误代码，用于前端国际化和错误处理
     */
    private final String errorCode;
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误代码
     * @param message 错误消息
     */
    protected DomainException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误代码
     * @param message 错误消息
     * @param cause 异常原因
     */
    protected DomainException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    /**
     * 获取错误代码
     * 
     * @return 错误代码
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * 检查异常是否为业务规则违反
     * 
     * @return 如果是业务规则违反返回true
     */
    public boolean isBusinessRuleViolation() {
        return true;
    }
    
    /**
     * 检查异常是否可重试
     * 默认情况下，领域异常不可重试
     * 
     * @return 如果异常可重试返回true
     */
    public boolean isRetryable() {
        return false;
    }
}