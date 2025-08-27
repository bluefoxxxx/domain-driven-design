package com.wiseconsult.adapter.web.task.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 变更任务状态请求对象
 * 
 * TODO: 实现状态变更请求的完整功能
 */
@Data
public class ChangeTaskStatusRequest {
    
    @NotBlank(message = "新状态不能为空")
    private String newStatus;
    
    private String reason;
    
    private boolean forceChange = false;
    
    // TODO: 实现验证和转换方法
}