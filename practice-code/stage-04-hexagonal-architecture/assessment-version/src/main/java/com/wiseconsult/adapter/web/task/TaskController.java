package com.wiseconsult.adapter.web.task;

import com.wiseconsult.application.task.TaskManagementUseCase;
import com.wiseconsult.application.task.TaskQueryUseCase;
import com.wiseconsult.application.task.commands.CreateTaskCommand;
import com.wiseconsult.application.task.dto.TaskDto;
import com.wiseconsult.adapter.web.task.requests.CreateTaskRequest;
import com.wiseconsult.adapter.web.task.requests.UpdateTaskRequest;
import com.wiseconsult.adapter.web.task.responses.TaskResponse;
import com.wiseconsult.domain.shared.UserId;
import com.wiseconsult.domain.task.TaskId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 任务管理控制器（入站适配器）
 * 
 * 将HTTP请求转换为应用层的命令和查询。
 * 这是六边形架构中的入站适配器实现。
 * 
 * 职责：
 * 1. HTTP请求/响应处理
 * 2. 请求参数验证和转换
 * 3. 调用应用层用例
 * 4. 响应格式化和错误处理
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
@Tag(name = "任务管理", description = "任务管理相关API")
public class TaskController {
    
    private final TaskManagementUseCase taskManagementUseCase;
    private final TaskQueryUseCase taskQueryUseCase;
    
    // ==================== 任务创建和基本管理 ====================
    
    @PostMapping
    @Operation(summary = "创建新任务", description = "在系统中创建一个新的任务")
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.info("创建任务请求: title={}, assigneeId={}, projectId={}", 
            request.title(), request.assigneeId(), request.projectId());
        
        // 转换请求为命令对象
        CreateTaskCommand command = CreateTaskCommand.builder()
            .title(request.title())
            .description(request.description())
            .priority(request.priority())
            .assigneeId(UserId.of(request.assigneeId()))
            .projectId(com.wiseconsult.domain.task.ProjectId.of(request.projectId()))
            .deadline(request.deadline())
            .createdBy(currentUserId)
            .estimatedHours(request.estimatedHours())
            .build();
        
        // 调用用例
        TaskDto taskDto = taskManagementUseCase.createTask(command);
        
        // 转换响应
        TaskResponse response = TaskResponse.from(taskDto);
        
        log.info("任务创建成功: taskId={}", taskDto.id());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{taskId}")
    @Operation(summary = "获取任务详情", description = "根据ID获取任务的详细信息")
    public ResponseEntity<TaskResponse> getTask(
            @PathVariable @Parameter(description = "任务ID") String taskId) {
        
        log.debug("获取任务详情: taskId={}", taskId);
        
        TaskDto taskDto = taskQueryUseCase.getTaskById(TaskId.of(taskId));
        TaskResponse response = TaskResponse.from(taskDto);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{taskId}")
    @Operation(summary = "更新任务信息", description = "更新任务的基本信息")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable String taskId,
            @Valid @RequestBody UpdateTaskRequest request,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.info("更新任务请求: taskId={}, title={}", taskId, request.title());
        
        TaskDto taskDto;
        TaskId taskIdObj = TaskId.of(taskId);
        
        // 根据请求内容更新不同的字段
        if (request.title() != null && !request.title().trim().isEmpty()) {
            taskDto = taskManagementUseCase.updateTaskTitle(taskIdObj, request.title(), currentUserId);
        } else if (request.description() != null) {
            taskDto = taskManagementUseCase.updateTaskDescription(taskIdObj, request.description(), currentUserId);
        } else if (request.priority() != null) {
            taskDto = taskManagementUseCase.setTaskPriority(taskIdObj, request.priority(), currentUserId);
        } else {
            // 如果都没有，获取当前任务信息返回
            taskDto = taskQueryUseCase.getTaskById(taskIdObj);
        }
        
        TaskResponse response = TaskResponse.from(taskDto);
        
        log.info("任务更新成功: taskId={}", taskId);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{taskId}")
    @Operation(summary = "删除任务", description = "删除指定的任务")
    public ResponseEntity<Void> deleteTask(
            @PathVariable String taskId,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.info("删除任务请求: taskId={}, reason={}", taskId, reason);
        
        taskManagementUseCase.deleteTask(TaskId.of(taskId), currentUserId, reason);
        
        log.info("任务删除成功: taskId={}", taskId);
        
        return ResponseEntity.noContent().build();
    }
    
    // ==================== 任务分配管理 ====================
    
    @PutMapping("/{taskId}/assign")
    @Operation(summary = "分配任务", description = "将任务分配给指定用户")
    public ResponseEntity<TaskResponse> assignTask(
            @PathVariable String taskId,
            @RequestParam @Parameter(description = "分配用户ID") String assigneeId,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.info("分配任务请求: taskId={}, assigneeId={}, reason={}", taskId, assigneeId, reason);
        
        TaskDto taskDto = taskManagementUseCase.assignTask(
            TaskId.of(taskId), 
            UserId.of(assigneeId), 
            currentUserId, 
            reason
        );
        
        TaskResponse response = TaskResponse.from(taskDto);
        
        log.info("任务分配成功: taskId={}", taskId);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== 任务状态管理 ====================
    
    @PutMapping("/{taskId}/start")
    @Operation(summary = "开始任务", description = "将任务状态变更为进行中")
    public ResponseEntity<TaskResponse> startTask(
            @PathVariable String taskId,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.info("开始任务请求: taskId={}", taskId);
        
        TaskDto taskDto = taskManagementUseCase.startTask(TaskId.of(taskId), currentUserId);
        TaskResponse response = TaskResponse.from(taskDto);
        
        log.info("任务开始成功: taskId={}", taskId);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{taskId}/pause")
    @Operation(summary = "暂停任务", description = "暂停任务的执行")
    public ResponseEntity<TaskResponse> pauseTask(
            @PathVariable String taskId,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.info("暂停任务请求: taskId={}, reason={}", taskId, reason);
        
        TaskDto taskDto = taskManagementUseCase.pauseTask(TaskId.of(taskId), currentUserId, reason);
        TaskResponse response = TaskResponse.from(taskDto);
        
        log.info("任务暂停成功: taskId={}", taskId);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{taskId}/resume")
    @Operation(summary = "恢复任务", description = "恢复暂停的任务")
    public ResponseEntity<TaskResponse> resumeTask(
            @PathVariable String taskId,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.info("恢复任务请求: taskId={}", taskId);
        
        TaskDto taskDto = taskManagementUseCase.resumeTask(TaskId.of(taskId), currentUserId);
        TaskResponse response = TaskResponse.from(taskDto);
        
        log.info("任务恢复成功: taskId={}", taskId);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{taskId}/complete")
    @Operation(summary = "完成任务", description = "将任务标记为已完成")
    public ResponseEntity<TaskResponse> completeTask(
            @PathVariable String taskId,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.info("完成任务请求: taskId={}", taskId);
        
        TaskDto taskDto = taskManagementUseCase.completeTask(TaskId.of(taskId), currentUserId);
        TaskResponse response = TaskResponse.from(taskDto);
        
        log.info("任务完成成功: taskId={}", taskId);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{taskId}/cancel")
    @Operation(summary = "取消任务", description = "取消任务的执行")
    public ResponseEntity<TaskResponse> cancelTask(
            @PathVariable String taskId,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.info("取消任务请求: taskId={}, reason={}", taskId, reason);
        
        TaskDto taskDto = taskManagementUseCase.cancelTask(TaskId.of(taskId), currentUserId, reason);
        TaskResponse response = TaskResponse.from(taskDto);
        
        log.info("任务取消成功: taskId={}", taskId);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== 任务查询 ====================
    
    @GetMapping
    @Operation(summary = "查询任务列表", description = "根据条件查询任务列表")
    public ResponseEntity<Page<TaskResponse>> getTasks(
            @RequestParam(required = false) String assigneeId,
            @RequestParam(required = false) String projectId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.debug("查询任务列表: assigneeId={}, projectId={}, status={}, priority={}, keyword={}", 
            assigneeId, projectId, status, priority, keyword);
        
        // 构建查询条件
        UserId assigneeIdObj = assigneeId != null ? UserId.of(assigneeId) : null;
        com.wiseconsult.domain.task.ProjectId projectIdObj = projectId != null ? 
            com.wiseconsult.domain.task.ProjectId.of(projectId) : null;
        com.wiseconsult.domain.task.TaskStatus statusObj = status != null ? 
            com.wiseconsult.domain.task.TaskStatus.fromCode(status) : null;
        com.wiseconsult.domain.task.Priority priorityObj = priority != null ? 
            com.wiseconsult.domain.task.Priority.fromCode(priority) : null;
        
        // 调用查询用例
        Page<TaskDto> taskDtos = taskQueryUseCase.searchTasks(
            assigneeIdObj, projectIdObj, statusObj, priorityObj, keyword, pageable
        );
        
        // 转换响应
        Page<TaskResponse> responses = taskDtos.map(TaskResponse::from);
        
        return ResponseEntity.ok(responses);
    }
    
    @GetMapping("/my")
    @Operation(summary = "获取我的任务", description = "获取当前用户分配的任务列表")
    public ResponseEntity<Page<TaskResponse>> getMyTasks(
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.debug("获取我的任务: userId={}, status={}", currentUserId.asString(), status);
        
        Page<TaskDto> taskDtos;
        if (status != null) {
            com.wiseconsult.domain.task.TaskStatus statusObj = 
                com.wiseconsult.domain.task.TaskStatus.fromCode(status);
            taskDtos = taskQueryUseCase.findTasksByAssigneeAndStatus(currentUserId, statusObj, pageable);
        } else {
            taskDtos = taskQueryUseCase.findTasksByAssignee(currentUserId, pageable);
        }
        
        Page<TaskResponse> responses = taskDtos.map(TaskResponse::from);
        
        return ResponseEntity.ok(responses);
    }
    
    @GetMapping("/overdue")
    @Operation(summary = "获取过期任务", description = "获取已经过期的任务列表")
    public ResponseEntity<Page<TaskResponse>> getOverdueTasks(
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.debug("获取过期任务");
        
        Page<TaskDto> taskDtos = taskQueryUseCase.findOverdueTasks(pageable);
        Page<TaskResponse> responses = taskDtos.map(TaskResponse::from);
        
        return ResponseEntity.ok(responses);
    }
    
    @GetMapping("/due-soon")
    @Operation(summary = "获取即将到期的任务", description = "获取24小时内到期的任务列表")
    public ResponseEntity<Page<TaskResponse>> getTasksDueSoon(
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.debug("获取即将到期的任务");
        
        Page<TaskDto> taskDtos = taskQueryUseCase.findTasksDueSoon(pageable);
        Page<TaskResponse> responses = taskDtos.map(TaskResponse::from);
        
        return ResponseEntity.ok(responses);
    }
    
    // ==================== 任务评论管理 ====================
    
    @PostMapping("/{taskId}/comments")
    @Operation(summary = "添加任务评论", description = "为任务添加评论")
    public ResponseEntity<TaskResponse> addComment(
            @PathVariable String taskId,
            @RequestParam @Parameter(description = "评论内容") String content,
            @AuthenticationPrincipal UserId currentUserId) {
        
        log.info("添加任务评论: taskId={}, content={}", taskId, content);
        
        TaskDto taskDto = taskManagementUseCase.addTaskComment(TaskId.of(taskId), content, currentUserId);
        TaskResponse response = TaskResponse.from(taskDto);
        
        log.info("任务评论添加成功: taskId={}", taskId);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}