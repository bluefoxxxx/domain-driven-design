package com.wiseconsult.adapter.web.task.request;

import lombok.Data;

import javax.validation.constraints.Size;
import javax.validation.constraints.Min;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 更新任务请求对象
 * 
 * TODO: 实现更新任务请求的完整功能
 */
@Data
public class UpdateTaskRequest {
    
    @Size(max = 100, message = "任务标题长度不能超过100个字符")
    private String title;
    
    @Size(max = 2000, message = "任务描述长度不能超过2000个字符")
    private String description;
    
    private String priority;
    
    private LocalDateTime deadline;
    
    private Boolean isHardDeadline;
    
    @Size(max = 10, message = "标签数量不能超过10个")
    private List<String> tags;
    
    @Min(value = 1, message = "预估工作时间必须大于0")
    private Integer estimatedHours;
    
    // TODO: 实现验证和转换方法
}