package com.wiseconsult.application.task.command;

import com.wiseconsult.domain.task.Priority;
import com.wiseconsult.domain.user.UserId;
import com.wiseconsult.domain.project.ProjectId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 创建任务命令
 * 
 * 封装创建任务用例所需的所有输入参数。
 * 使用命令模式将复杂的参数组织成结构化的对象。
 * 
 * 学习要点：
 * 1. 命令对象的设计原则
 * 2. 不可变对象的创建模式
 * 3. 建造者模式的应用
 * 4. 输入参数的验证策略
 * 5. DTO与命令对象的区别
 * 
 * 设计原则：
 * - 不可变性：命令一旦创建不可修改
 * - 自验证：命令对象负责验证自身的完整性
 * - 意图明确：清晰表达业务操作的意图
 * - 参数完整：包含用例执行所需的所有参数
 * 
 * TODO: 实现创建任务命令的完整功能
 */
@Getter
@Builder
public final class CreateTaskCommand {
    
    /**
     * 任务标题
     */
    private final String title;
    
    /**
     * 任务描述
     */
    private final String description;
    
    /**
     * 任务优先级
     */
    @Builder.Default
    private final Priority priority = Priority.NORMAL;
    
    /**
     * 任务负责人ID
     */
    private final UserId assigneeId;
    
    /**
     * 所属项目ID
     */
    private final ProjectId projectId;
    
    /**
     * 任务截止时间
     */
    private final LocalDateTime deadline;
    
    /**
     * 是否为硬性截止时间
     */
    @Builder.Default
    private final boolean isHardDeadline = false;
    
    /**
     * 任务创建者ID
     */
    private final UserId createdBy;
    
    /**
     * 任务标签列表
     */
    @Builder.Default
    private final List<String> tags = List.of();
    
    /**
     * 预估工作时间（小时）
     */
    private final Integer estimatedHours;
    
    /**
     * 任务模板ID（可选，如果基于模板创建）
     */
    private final String templateId;
    
    /**
     * TODO: 实现私有构造函数
     * 
     * 确保只能通过Builder创建实例，并在构造时进行验证
     * 
     * @param title 任务标题
     * @param description 任务描述
     * @param priority 任务优先级
     * @param assigneeId 负责人ID
     * @param projectId 项目ID
     * @param deadline 截止时间
     * @param isHardDeadline 是否硬性截止
     * @param createdBy 创建者ID
     * @param tags 标签列表
     * @param estimatedHours 预估时间
     * @param templateId 模板ID
     */
    private CreateTaskCommand(String title, String description, Priority priority,
                             UserId assigneeId, ProjectId projectId, LocalDateTime deadline,
                             boolean isHardDeadline, UserId createdBy, List<String> tags,
                             Integer estimatedHours, String templateId) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.assigneeId = assigneeId;
        this.projectId = projectId;
        this.deadline = deadline;
        this.isHardDeadline = isHardDeadline;
        this.createdBy = createdBy;
        this.tags = tags != null ? List.copyOf(tags) : List.of();
        this.estimatedHours = estimatedHours;
        this.templateId = templateId;
        
        // TODO: 调用验证方法
        validate();
    }
    
    /**
     * TODO: 实现验证方法
     * 
     * 验证规则：
     * 1. 标题不能为空且不超过100个字符
     * 2. 描述如果提供则不能超过2000个字符
     * 3. 创建者ID不能为null
     * 4. 项目ID不能为null
     * 5. 如果设置了截止时间，不能是过去的时间
     * 6. 预估时间如果提供必须大于0
     * 7. 标签数量不能超过10个
     * 8. 每个标签长度不能超过20个字符
     * 
     * @throws IllegalArgumentException 如果验证失败
     */
    private void validate() {
        // TODO: 实现命令验证逻辑
        throw new UnsupportedOperationException("请实现创建任务命令验证逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否有截止时间
     * 
     * @return 如果设置了截止时间返回true
     */
    public boolean hasDeadline() {
        // TODO: 实现截止时间检查逻辑
        throw new UnsupportedOperationException("请实现截止时间检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否有预估时间
     * 
     * @return 如果设置了预估时间返回true
     */
    public boolean hasEstimatedHours() {
        // TODO: 实现预估时间检查逻辑
        throw new UnsupportedOperationException("请实现预估时间检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否有标签
     * 
     * @return 如果设置了标签返回true
     */
    public boolean hasTags() {
        // TODO: 实现标签检查逻辑
        throw new UnsupportedOperationException("请实现标签检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否基于模板创建
     * 
     * @return 如果基于模板创建返回true
     */
    public boolean isFromTemplate() {
        // TODO: 实现模板检查逻辑
        throw new UnsupportedOperationException("请实现模板检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为自分配任务
     * 
     * 自分配：创建者和负责人是同一人
     * 
     * @return 如果是自分配任务返回true
     */
    public boolean isSelfAssigned() {
        // TODO: 实现自分配检查逻辑
        throw new UnsupportedOperationException("请实现自分配检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 检查是否为高优先级任务
     * 
     * @return 如果是高优先级任务返回true
     */
    public boolean isHighPriority() {
        // TODO: 实现高优先级检查逻辑
        throw new UnsupportedOperationException("请实现高优先级检查逻辑");
    }
    
    /**
     * TODO: 实现业务方法 - 获取命令摘要信息
     * 
     * 用于日志记录和调试
     * 
     * @return 命令摘要字符串
     */
    public String getSummary() {
        // TODO: 实现命令摘要生成逻辑
        throw new UnsupportedOperationException("请实现命令摘要生成逻辑");
    }
    
    /**
     * TODO: 实现静态方法 - 从现有任务复制创建命令
     * 
     * 用于任务复制功能，基于现有任务的信息创建新的创建命令
     * 
     * @param originalTitle 原任务标题
     * @param originalDescription 原任务描述
     * @param originalPriority 原任务优先级
     * @param originalTags 原任务标签
     * @param newAssigneeId 新负责人ID
     * @param copyBy 复制操作者ID
     * @param newProjectId 新项目ID（可选）
     * @return 复制的创建命令
     */
    public static CreateTaskCommand copyFrom(String originalTitle, String originalDescription,
                                           Priority originalPriority, List<String> originalTags,
                                           UserId newAssigneeId, UserId copyBy, ProjectId newProjectId) {
        // TODO: 实现从现有任务复制创建命令逻辑
        throw new UnsupportedOperationException("请实现从现有任务复制创建命令逻辑");
    }
    
    /**
     * TODO: 实现Builder的自定义方法
     * 
     * 在Builder类中添加便利方法
     */
    public static class CreateTaskCommandBuilder {
        
        /**
         * TODO: 设置为高优先级任务
         * 
         * @return Builder实例
         */
        public CreateTaskCommandBuilder asHighPriority() {
            // TODO: 实现设置高优先级逻辑
            throw new UnsupportedOperationException("请实现设置高优先级逻辑");
        }
        
        /**
         * TODO: 设置为紧急任务
         * 
         * @return Builder实例
         */
        public CreateTaskCommandBuilder asUrgent() {
            // TODO: 实现设置紧急优先级逻辑
            throw new UnsupportedOperationException("请实现设置紧急优先级逻辑");
        }
        
        /**
         * TODO: 添加多个标签
         * 
         * @param tags 标签数组
         * @return Builder实例
         */
        public CreateTaskCommandBuilder withTags(String... tags) {
            // TODO: 实现添加多个标签逻辑
            throw new UnsupportedOperationException("请实现添加多个标签逻辑");
        }
        
        /**
         * TODO: 设置硬性截止时间
         * 
         * @param deadline 截止时间
         * @return Builder实例
         */
        public CreateTaskCommandBuilder withHardDeadline(LocalDateTime deadline) {
            // TODO: 实现设置硬性截止时间逻辑
            throw new UnsupportedOperationException("请实现设置硬性截止时间逻辑");
        }
    }
}