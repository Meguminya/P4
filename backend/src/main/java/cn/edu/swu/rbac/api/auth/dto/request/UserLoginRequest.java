package cn.edu.swu.rbac.api.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginRequest {
    @Schema(
            description = "用户名"
            ,example = "admin"
            ,required = true
    )
    @NotBlank(message = "账户名不能为空")
    private String username;

    @Schema(
            description = "密码"
            ,example = "password123"
            ,required = true
            ,minLength = 6
            ,maxLength = 100
    )
    @NotBlank(message = "密码不能为空")
    private String password;
}
