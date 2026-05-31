package cn.edu.swu.je.api.admin.controller;

import cn.edu.swu.je.api.admin.service.AdminService;
import cn.edu.swu.je.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "管理后台", description = "用户管理、内容审核、数据统计")
public class AdminController {

    private final AdminService adminService;

    @Operation(summary = "数据统计")
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getStats() {
        return ApiResponse.success("查询成功", adminService.getStats());
    }

    @Operation(summary = "用户列表")
    @GetMapping("/users")
    public ApiResponse<List<Map<String, Object>>> getUsers() {
        return ApiResponse.success("查询成功", (List<Map<String, Object>>) adminService.getUsers());
    }

    @Operation(summary = "任务列表")
    @GetMapping("/tasks")
    public ApiResponse<List<Map<String, Object>>> getTasks(@RequestParam(required = false) String status) {
        return ApiResponse.success("查询成功", (List<Map<String, Object>>) adminService.getTasks(status));
    }
}