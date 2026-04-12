package cn.edu.swu.rbac.api.permissions.controller;

import cn.edu.swu.rbac.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.rbac.api.permissions.service.PermissionService;
import cn.edu.swu.rbac.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
@Tag(name = "权限管理", description = "权限的增删改查操作")
public class PermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "获取权限列表", description = "查询所有权限信息")
    @GetMapping
    public ApiResponse<List<PermissionResponse>> getAllPermissions() {
        return ApiResponse.success("查询成功", permissionService.getAllPermissions());
    }

    @Operation(summary = "获取权限详情", description = "根据ID查询权限详细信息")
    @GetMapping("/{id}")
    public ApiResponse<PermissionResponse> getPermissionById(
            @PathVariable Long id) {
        try {
            return ApiResponse.success("查询成功", permissionService.getPermissionById(id));
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }
}