package cn.edu.swu.je.api.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginResponse {
    //jwt token
    private String token;
    //token 类型
    private String type;
    private String username;
    private Long userId;
}
