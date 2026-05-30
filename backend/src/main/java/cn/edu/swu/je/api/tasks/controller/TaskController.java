package cn.edu.swu.je.api.tasks.controller;

import cn.edu.swu.je.api.tasks.dto.request.TaskCreateRequest;
import cn.edu.swu.je.api.tasks.dto.response.TaskResponse;
import cn.edu.swu.je.api.tasks.service.TaskService;
import cn.edu.swu.je.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "任务管理", description = "任务的创建、查询、筛选等操作")
public class TaskController {

    private final TaskService taskService;

    @Operation(summary = "创建任务", description = "发布一个新的运动指导或公益任务")
    @PostMapping
    public ApiResponse<TaskResponse> createTask(
            @RequestBody TaskCreateRequest request,
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            return ApiResponse.error(400, "任务标题不能为空");
        }
        TaskResponse response = taskService.createTask(userId, request);
        return ApiResponse.success("创建成功", response);
    }

    @Operation(summary = "获取任务详情", description = "根据任务ID查询任务详细信息")
    @GetMapping("/{id}")
    public ApiResponse<TaskResponse> getTaskById(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        try {
            TaskResponse response = taskService.getTaskById(id);
            return ApiResponse.success("查询成功", response);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @Operation(summary = "获取我的任务", description = "查询当前用户发布和接受的所有任务")
    @GetMapping("/my")
    public ApiResponse<List<TaskResponse>> getMyTasks(
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        List<TaskResponse> published = taskService.getTasksByPublisherId(userId);
        List<TaskResponse> accepted = taskService.getTasksByCoachUserId(userId);
        LinkedHashSet<TaskResponse> merged = new LinkedHashSet<>();
        merged.addAll(published);
        merged.addAll(accepted);
        return ApiResponse.success("查询成功", new ArrayList<>(merged));
    }

    @Operation(summary = "任务广场浏览", description = "分页查询任务列表，支持按分类、类型、状态筛选")
    @GetMapping
    public ApiResponse<List<TaskResponse>> getTasks(
            @Parameter(description = "运动分类") @RequestParam(required = false) String category,
            @Parameter(description = "任务类型") @RequestParam(required = false) String type,
            @Parameter(description = "任务状态") @RequestParam(required = false) String status,
            @Parameter(description = "分页偏移量") @RequestParam(defaultValue = "0") int offset,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int size) {
        List<TaskResponse> tasks = taskService.getTasksByFilters(category, type, status, offset, size);
        return ApiResponse.success("查询成功", tasks);
    }
}
