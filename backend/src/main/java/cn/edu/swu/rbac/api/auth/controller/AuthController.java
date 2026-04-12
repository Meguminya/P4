package cn.edu.swu.rbac.api.auth.controller;


import cn.edu.swu.rbac.api.auth.dto.request.UserRegisterRequest;
import cn.edu.swu.rbac.api.auth.service.AuthService;
import cn.edu.swu.rbac.common.ApiResponse;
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
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<Map<String, Long>> register(

            //@RequestBody	将 HTTP 请求体中的 JSON 数据反序列化为 Java 对象
            //@Valid	触发 Jakarta Validation 验证
            @Valid@RequestBody UserRegisterRequest registerRequest){

        log.info("User registration request:{}",registerRequest.getUsername() );
        //调用service层处理业务逻辑
        Long userID = authService.register(registerRequest);

        //返回成功响应
        //作用：一行代码快速创建一个只有一个键值对的 Map
        return ApiResponse.success("成功注册", Map.of("userID", userID));


    }
}
