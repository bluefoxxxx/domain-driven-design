package com.manufacturing.cqrs.command;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * 命令执行结果
 * 
 * 封装命令执行的结果信息，支持成功和失败两种状态。
 * 采用不可变对象设计，确保线程安全性。
 * 
 * 使用示例：
 * ```java
 * // 成功结果
 * CommandResult.success(commandId, deviceId);
 * 
 * // 失败结果  
 * CommandResult.failure(commandId, "设备已存在");
 * 
 * // 使用Builder
 * CommandResult.builder(commandId)
 *     .success(true)
 *     .data(result)
 *     .executionTime(duration.toMillis())
 *     .build();
 * ```
 */
public class CommandResult {
    
    private final UUID commandId;
    private final boolean success;
    private final String message;
    private final Object data;
    private final Throwable error;
    private final Instant executedAt;
    private final long executionTimeMs;
    
    private CommandResult(Builder builder) {
        this.commandId = builder.commandId;
        this.success = builder.success;
        this.message = builder.message;
        this.data = builder.data;
        this.error = builder.error;
        this.executedAt = builder.executedAt;
        this.executionTimeMs = builder.executionTimeMs;
    }
    
    /**
     * 创建成功结果
     */
    public static CommandResult success(UUID commandId) {
        return new Builder(commandId)
            .success(true)
            .message("命令执行成功")
            .executedAt(Instant.now())
            .build();
    }
    
    /**
     * 创建成功结果（带数据）
     */
    public static CommandResult success(UUID commandId, Object data) {
        return new Builder(commandId)
            .success(true)
            .data(data)
            .message("命令执行成功")
            .executedAt(Instant.now())
            .build();
    }
    
    /**
     * 创建失败结果
     */
    public static CommandResult failure(UUID commandId, String message) {
        return new Builder(commandId)
            .success(false)
            .message(message)
            .executedAt(Instant.now())
            .build();
    }
    
    /**
     * 创建失败结果（带异常）
     */
    public static CommandResult failure(UUID commandId, Throwable error) {
        return new Builder(commandId)
            .success(false)
            .error(error)
            .message(error.getMessage())
            .executedAt(Instant.now())
            .build();
    }
    
    /**
     * 创建Builder实例
     */
    public static Builder builder(UUID commandId) {
        return new Builder(commandId);
    }
    
    // Getter方法
    public UUID getCommandId() { return commandId; }
    public boolean isSuccess() { return success; }
    public boolean isFailure() { return !success; }
    public String getMessage() { return message; }
    public Instant getExecutedAt() { return executedAt; }
    public long getExecutionTimeMs() { return executionTimeMs; }
    
    /**
     * 获取返回数据（如果存在）
     */
    public <T> Optional<T> getData(Class<T> type) {
        if (data != null && type.isInstance(data)) {
            return Optional.of(type.cast(data));
        }
        return Optional.empty();
    }
    
    /**
     * 获取异常信息（如果存在）
     */
    public Optional<Throwable> getError() {
        return Optional.ofNullable(error);
    }
    
    /**
     * 函数式操作：成功时执行
     */
    public CommandResult ifSuccess(Runnable action) {
        if (success) {
            action.run();
        }
        return this;
    }
    
    /**
     * 函数式操作：失败时执行
     */
    public CommandResult ifFailure(Runnable action) {
        if (!success) {
            action.run();
        }
        return this;
    }
    
    @Override
    public String toString() {
        return String.format("CommandResult{commandId=%s, success=%s, message='%s', executionTime=%dms}", 
            commandId, success, message, executionTimeMs);
    }
    
    /**
     * Builder模式实现
     */
    public static class Builder {
        private final UUID commandId;
        private boolean success = false;
        private String message = "";
        private Object data;
        private Throwable error;
        private Instant executedAt = Instant.now();
        private long executionTimeMs = 0;
        
        public Builder(UUID commandId) {
            this.commandId = commandId;
        }
        
        public Builder success(boolean success) {
            this.success = success;
            return this;
        }
        
        public Builder message(String message) {
            this.message = message;
            return this;
        }
        
        public Builder data(Object data) {
            this.data = data;
            return this;
        }
        
        public Builder error(Throwable error) {
            this.error = error;
            return this;
        }
        
        public Builder executedAt(Instant executedAt) {
            this.executedAt = executedAt;
            return this;
        }
        
        public Builder executionTime(long executionTimeMs) {
            this.executionTimeMs = executionTimeMs;
            return this;
        }
        
        public CommandResult build() {
            return new CommandResult(this);
        }
    }
}