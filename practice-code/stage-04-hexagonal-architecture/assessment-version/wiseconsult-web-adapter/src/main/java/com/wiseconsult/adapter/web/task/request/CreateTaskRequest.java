package com.wiseconsult.adapter.web.task.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.constraints.Min;
import javax.validation.constraints.Future;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 创建任务请求对象
 * 
 * 封装HTTP请求中创建任务所需的参数。
 * 使用Bean Validation进行参数验证。
 * 
 * 学习要点：
 * 1. 请求对象的设计原则
 * 2. Bean Validation的使用
 * 3. 数据绑定和类型转换
 * 4. 输入验证的重要性
 * 
 * TODO: 实现创建任务请求的完整功能
 */
@Data
public class CreateTaskRequest {
    
    /**
     * 任务标题
     */
    @NotBlank(message = "任务标题不能为空")
    @Size(max = 100, message = "任务标题长度不能超过100个字符")
    private String title;
    
    /**
     * 任务描述
     */
    @Size(max = 2000, message = "任务描述长度不能超过2000个字符")
    private String description;
    
    /**
     * 任务优先级
     */
    private String priority = "NORMAL";
    
    /**
     * 任务负责人ID
     */
    @NotBlank(message = "任务负责人不能为空")
    private String assigneeId;
    
    /**
     * 所属项目ID
     */
    @NotBlank(message = "所属项目不能为空")
    private String projectId;
    
    /**
     * 任务截止时间
     */
    @Future(message = "截止时间必须是未来时间")
    private LocalDateTime deadline;
    
    /**
     * 是否为硬性截止时间
     */
    private boolean isHardDeadline = false;
    
    /**
     * 任务标签列表
     */
    @Size(max = 10, message = "标签数量不能超过10个")
    private List<String> tags;
    
    /**
     * 预估工作时间（小时）
     */
    @Min(value = 1, message = "预估工作时间必须大于0")
    private Integer estimatedHours;
    
    /**
     * 任务模板ID（可选）
     */
    private String templateId;
    
    // TODO: 实现验证方法和转换方法
}