package cn.edu.swu.je.api.tasks.controller;

import cn.edu.swu.je.api.tasks.dto.request.TaskCreateRequest;
import cn.edu.swu.je.api.tasks.dto.response.TaskResponse;
import cn.edu.swu.je.api.tasks.service.TaskService;
import cn.edu.swu.je.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ApiResponse<TaskResponse> createTask(@RequestBody TaskCreateRequest request,
                                                 @RequestHeader("X-User-Id") Long userId) {
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            return ApiResponse.error(400, "任务标题不能为空");
        }
        TaskResponse response = taskService.createTask(userId, request);
        return ApiResponse.success("创建成功", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<TaskResponse> getTaskById(@PathVariable Long id) {
        try {
            TaskResponse response = taskService.getTaskById(id);
            return ApiResponse.success("查询成功", response);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @GetMapping("/my")
    public ApiResponse<List<TaskResponse>> getMyTasks(@RequestHeader("X-User-Id") Long userId) {
        List<TaskResponse> published = taskService.getTasksByPublisherId(userId);
        List<TaskResponse> accepted = taskService.getTasksByCoachUserId(userId);
        LinkedHashSet<TaskResponse> merged = new LinkedHashSet<>();
        merged.addAll(published);
        merged.addAll(accepted);
        return ApiResponse.success("查询成功", new ArrayList<>(merged));
    }

    @GetMapping
    public ApiResponse<List<TaskResponse>> getTasks(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "20") int size) {
        List<TaskResponse> tasks = taskService.getTasksByFilters(category, type, status, offset, size);
        return ApiResponse.success("查询成功", tasks);
    }
}
