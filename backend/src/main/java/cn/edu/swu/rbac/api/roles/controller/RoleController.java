package cn.edu.swu.rbac.api.roles.controller;

import cn.edu.swu.rbac.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.rbac.api.roles.dto.response.RoleResponse;
import cn.edu.swu.rbac.api.roles.service.RoleService;
import cn.edu.swu.rbac.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/roles")
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;

    @Operation(summary = "获取角色列表")
    @GetMapping
    public ApiResponse<List<RoleResponse>> getAllRoles(){
        return ApiResponse.success("查询成功", roleService.getAllRoles());
    }

    @Operation(summary = "获取角色详情")
    @GetMapping("/{id}")
    public ApiResponse<RoleResponse> getRoleById(@PathVariable Long id){
        try {
            return ApiResponse.success("查询成功", roleService.getRoleById(id));
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }

    @Operation(summary = "获取角色权限列表")
    @GetMapping("/{id}/permissions")
    public ApiResponse<List<PermissionResponse>> getRolePermissions(
            @PathVariable Long id){
        try {
            return ApiResponse.success("查询成功", roleService.getRolePermissions(id));
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }
}