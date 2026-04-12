package cn.edu.swu.rbac.api.auth.controller;

import cn.edu.swu.rbac.api.auth.dto.request.UserRegisterRequest;
import cn.edu.swu.rbac.api.auth.service.AuthService;
import cn.edu.swu.rbac.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("api/auth/")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "用户注册、登录等认证相关接口")
public class AuthController {
    private final AuthService authService;

    @Operation(summary = "用户注册", description = "注册新用户，默认分配 ROLE_USER 角色")
    @PostMapping("/register")
    public ApiResponse<Map<String, Long>> register(
            @Valid @RequestBody UserRegisterRequest registerRequest) {
        try {
            // 手动验证
            if (registerRequest.getUsername() == null || registerRequest.getUsername().isBlank()) {
                return ApiResponse.badRequest("用户名不能为空");
            }
            if (registerRequest.getUsername().length() < 3 || registerRequest.getUsername().length() > 50) {
                return ApiResponse.badRequest("用户名长度应在3-50字符之间");
            }
            if (registerRequest.getPassword() == null || registerRequest.getPassword().isBlank()) {
                return ApiResponse.badRequest("密码不能为空");
            }
            if (registerRequest.getPassword().length() < 3 || registerRequest.getPassword().length() > 100) {
                return ApiResponse.badRequest("密码长度应在3-100字符之间");
            }
            if (registerRequest.getEmail() == null || registerRequest.getEmail().isBlank()) {
                return ApiResponse.badRequest("邮箱不能为空");
            }
            if (!registerRequest.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                return ApiResponse.badRequest("邮箱格式不正确");
            }
            if (registerRequest.getEmail().length() > 100) {
                return ApiResponse.badRequest("邮箱长度过长");
            }

            log.info("User registration request:{}", registerRequest.getUsername());
            Long userID = authService.register(registerRequest);
            return ApiResponse.success("成功注册", Map.of("userID", userID));
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }
}