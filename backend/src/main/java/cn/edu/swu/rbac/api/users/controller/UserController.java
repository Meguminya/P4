package cn.edu.swu.rbac.api.users.controller;

import cn.edu.swu.rbac.api.users.dto.response.PageResult;
import cn.edu.swu.rbac.api.users.dto.response.UserResponse;
import cn.edu.swu.rbac.api.users.service.UserService;
import cn.edu.swu.rbac.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RequiredArgsConstructor
@RequestMapping("/api/users")
@RestController
@Tag(name = "用户管理", description = "用户的增删改查操作")
public class UserController {
    private final UserService userService;

    @Operation(summary = "获取用户列表", description = "分页查询用户，支持用户名、邮箱、状态筛选")
    @GetMapping
    public ApiResponse<PageResult<UserResponse>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Boolean enabled){
        return ApiResponse.success("查询成功", userService.getUsers(page, size,
                username, email, enabled));
    }

    @Operation(summary = "获取用户详情", description = "根据ID查询用户详细信息，包含角色列表")
    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getUserById(@PathVariable Long id) {
        try {
            return ApiResponse.success("查询成功", userService.getUserById(id));
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }

    @Operation(summary = "删除用户", description = "根据ID删除用户")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ApiResponse.success("删除成功", null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }
    
    @Operation(summary = "更新用户", description = "根据ID更新用户信息")
    @PutMapping("/{id}")
    public ApiResponse<Void> updateUser(
            @PathVariable Long id,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Boolean enabled) {
        try {
            userService.updateUser(id, username, email, enabled);
            return ApiResponse.success("更新成功", null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }
}