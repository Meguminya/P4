package cn.edu.swu.je.api.auth.controller;

import cn.edu.swu.je.api.auth.dto.request.UserLoginRequest;
import cn.edu.swu.je.api.auth.dto.request.UserRegisterRequest;
import cn.edu.swu.je.api.auth.dto.response.UserLoginResponse;
import cn.edu.swu.je.api.auth.service.AuthService;
import cn.edu.swu.je.common.ApiResponse;
import cn.edu.swu.je.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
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
    private final UserMapper userMapper;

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

    // 添加到 AuthController 类中
    @Operation(summary = "用户登录", description = "验证用户凭据并返回JWT token")

    @PostMapping("/login")
    public ApiResponse<UserLoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
        try {
            log.info("User login attempt: {}", request.getUsername());

            // 调用 AuthService 的 login 方法 (如果你的 AuthService 还没写，请看下方提示)
            String token = authService.login(request);

            UserLoginResponse response = UserLoginResponse.builder()
                    .token(token)
                    .type("Bearer")
                    .username(request.getUsername())
                    .userId(userMapper.selectByUsername(request.getUsername()).getId())
                    .build();

            return ApiResponse.success("登录成功", response);
        } catch (BadCredentialsException e) {
            log.error("Login failed for user: {}", request.getUsername());
            return ApiResponse.error(401, "用户名或密码错误");
        } catch (Exception e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }
}