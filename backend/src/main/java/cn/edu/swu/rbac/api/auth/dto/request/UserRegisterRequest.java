package cn.edu.swu.rbac.api.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户注册请求")
public class UserRegisterRequest {
    
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度应在3-50字符之间")
    @Schema(description = "用户名", example = "john_doe", minLength = 3, maxLength = 50)
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 3, max = 100, message = "密码长度应在3-100字符之间")
    @Schema(description = "密码", example = "password123", minLength = 3, maxLength = 100)
    private String password;

    @NotBlank(message = "确认密码不能为空")
    @Schema(description = "确认密码", example = "password123")
    private String confirmPassword;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度过长")
    @Schema(description = "邮箱地址", example = "john@example.com", maxLength = 100)
    private String email;
}