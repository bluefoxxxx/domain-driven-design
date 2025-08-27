package com.wiseconsult.adapter.web.task;

import com.wiseconsult.adapter.web.task.request.CreateTaskRequest;
import com.wiseconsult.adapter.web.task.request.UpdateTaskRequest;
import com.wiseconsult.adapter.web.task.request.ChangeTaskStatusRequest;
import com.wiseconsult.adapter.web.task.response.TaskResponse;
import com.wiseconsult.adapter.web.task.response.TaskListResponse;
import com.wiseconsult.adapter.web.common.ApiResponse;
import com.wiseconsult.adapter.web.common.PagedResponse;
import com.wiseconsult.application.task.TaskManagementUseCase;
import com.wiseconsult.application.task.TaskQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import javax.validation.Valid;

/**
 * 任务控制器（输入适配器）
 * 
 * 处理任务相关的HTTP请求，将Web请求转换为应用层的用例调用。
 * 这是六边形架构中的输入适配器，负责协议转换和参数验证。
 * 
 * 学习要点：
 * 1. 输入适配器在六边形架构中的作用
 * 2. REST API的设计最佳实践
 * 3. 请求响应对象的设计
 * 4. 异常处理和错误响应
 * 5. 安全认证和授权
 * 
 * 设计原则：
 * - 薄适配器：只负责协议转换，不包含业务逻辑
 * - 输入验证：使用Bean Validation进行参数验证
 * - 统一响应：使用统一的响应格式
 * - 错误处理：适当的HTTP状态码和错误信息
 * - 文档化：使用Swagger/OpenAPI注解
 * 
 * TODO: 实现任务控制器的完整功能
 */
@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {
    
    private final TaskManagementUseCase taskManagementUseCase;
    private final TaskQueryUseCase taskQueryUseCase;
    
    /**
     * TODO: 实现创建任务接口
     * 
     * POST /api/v1/tasks
     * 
     * 业务流程：
     * 1. 验证请求参数
     * 2. 转换请求对象为命令对象
     * 3. 调用用例创建任务
     * 4. 转换DTO为响应对象
     * 5. 返回HTTP响应
     * 
     * @param request 创建任务请求
     * @param currentUserId 当前用户ID（通过Spring Security注入）
     * @return 创建的任务响应
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            @AuthenticationPrincipal String currentUserId) {
        // TODO: 实现创建任务逻辑
        throw new UnsupportedOperationException("请实现创建任务接口逻辑");
    }
    
    /**
     * TODO: 实现获取任务详情接口
     * 
     * GET /api/v1/tasks/{taskId}
     * 
     * @param taskId 任务ID
     * @param currentUserId 当前用户ID
     * @return 任务详情响应
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<ApiResponse<TaskResponse>> getTask(
            @PathVariable String taskId,
            @AuthenticationPrincipal String currentUserId) {
        // TODO: 实现获取任务详情逻辑
        throw new UnsupportedOperationException("请实现获取任务详情接口逻辑");
    }
    
    /**
     * TODO: 实现更新任务接口
     * 
     * PUT /api/v1/tasks/{taskId}
     * 
     * @param taskId 任务ID
     * @param request 更新任务请求
     * @param currentUserId 当前用户ID
     * @return 更新后的任务响应
     */
    @PutMapping("/{taskId}")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable String taskId,
            @Valid @RequestBody UpdateTaskRequest request,
            @AuthenticationPrincipal String currentUserId) {
        // TODO: 实现更新任务逻辑
        throw new UnsupportedOperationException("请实现更新任务接口逻辑");
    }
    
    /**
     * TODO: 实现变更任务状态接口
     * 
     * PATCH /api/v1/tasks/{taskId}/status
     * 
     * @param taskId 任务ID
     * @param request 状态变更请求
     * @param currentUserId 当前用户ID
     * @return 更新后的任务响应
     */
    @PatchMapping("/{taskId}/status")
    public ResponseEntity<ApiResponse<TaskResponse>> changeTaskStatus(
            @PathVariable String taskId,
            @Valid @RequestBody ChangeTaskStatusRequest request,
            @AuthenticationPrincipal String currentUserId) {
        // TODO: 实现变更任务状态逻辑
        throw new UnsupportedOperationException("请实现变更任务状态接口逻辑");
    }
    
    /**
     * TODO: 实现分配任务接口
     * 
     * PATCH /api/v1/tasks/{taskId}/assign
     * 
     * @param taskId 任务ID
     * @param assigneeId 新负责人ID
     * @param currentUserId 当前用户ID
     * @return 更新后的任务响应
     */
    @PatchMapping("/{taskId}/assign")
    public ResponseEntity<ApiResponse<TaskResponse>> assignTask(
            @PathVariable String taskId,
            @RequestParam String assigneeId,
            @AuthenticationPrincipal String currentUserId) {
        // TODO: 实现分配任务逻辑
        throw new UnsupportedOperationException("请实现分配任务接口逻辑");
    }
    
    /**
     * TODO: 实现添加任务评论接口
     * 
     * POST /api/v1/tasks/{taskId}/comments
     * 
     * @param taskId 任务ID
     * @param comment 评论内容
     * @param currentUserId 当前用户ID
     * @return 更新后的任务响应
     */
    @PostMapping("/{taskId}/comments")
    public ResponseEntity<ApiResponse<TaskResponse>> addComment(
            @PathVariable String taskId,
            @RequestBody String comment,
            @AuthenticationPrincipal String currentUserId) {
        // TODO: 实现添加评论逻辑
        throw new UnsupportedOperationException("请实现添加评论接口逻辑");
    }
    
    /**
     * TODO: 实现删除任务接口
     * 
     * DELETE /api/v1/tasks/{taskId}
     * 
     * @param taskId 任务ID
     * @param currentUserId 当前用户ID
     * @return 删除结果响应
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<ApiResponse<Void>> deleteTask(
            @PathVariable String taskId,
            @AuthenticationPrincipal String currentUserId) {
        // TODO: 实现删除任务逻辑
        throw new UnsupportedOperationException("请实现删除任务接口逻辑");
    }
    
    /**
     * TODO: 实现查询用户任务列表接口
     * 
     * GET /api/v1/tasks/my
     * 
     * @param page 页码
     * @param size 页面大小
     * @param currentUserId 当前用户ID
     * @return 分页任务列表响应
     */
    @GetMapping("/my")
    public ResponseEntity<PagedResponse<TaskListResponse>> getMyTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal String currentUserId) {
        // TODO: 实现查询用户任务列表逻辑
        throw new UnsupportedOperationException("请实现查询用户任务列表接口逻辑");
    }
    
    /**
     * TODO: 实现搜索任务接口
     * 
     * GET /api/v1/tasks/search
     * 
     * @param keyword 搜索关键词
     * @param status 任务状态
     * @param priority 任务优先级
     * @param page 页码
     * @param size 页面大小
     * @param currentUserId 当前用户ID
     * @return 搜索结果响应
     */
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<TaskListResponse>> searchTasks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal String currentUserId) {
        // TODO: 实现搜索任务逻辑
        throw new UnsupportedOperationException("请实现搜索任务接口逻辑");
    }
    
    /**
     * TODO: 实现获取任务统计接口
     * 
     * GET /api/v1/tasks/statistics
     * 
     * @param projectId 项目ID（可选）
     * @param currentUserId 当前用户ID
     * @return 任务统计响应
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<Object>> getTaskStatistics(
            @RequestParam(required = false) String projectId,
            @AuthenticationPrincipal String currentUserId) {
        // TODO: 实现获取任务统计逻辑
        throw new UnsupportedOperationException("请实现获取任务统计接口逻辑");
    }
    
    /**
     * TODO: 实现私有方法 - 验证用户权限
     * 
     * 检查用户是否有权限操作指定任务
     * 
     * @param taskId 任务ID
     * @param userId 用户ID
     * @param operation 操作类型
     * @return 如果有权限返回true
     */
    private boolean hasPermission(String taskId, String userId, String operation) {
        // TODO: 实现权限验证逻辑
        throw new UnsupportedOperationException("请实现权限验证逻辑");
    }
    
    /**
     * TODO: 实现私有方法 - 处理业务异常
     * 
     * 将业务异常转换为适当的HTTP响应
     * 
     * @param ex 业务异常
     * @return HTTP错误响应
     */
    private ResponseEntity<ApiResponse<Object>> handleBusinessException(Exception ex) {
        // TODO: 实现业务异常处理逻辑
        throw new UnsupportedOperationException("请实现业务异常处理逻辑");
    }
}