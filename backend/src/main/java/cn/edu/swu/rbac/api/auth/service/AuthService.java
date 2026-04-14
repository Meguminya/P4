package cn.edu.swu.rbac.api.auth.service;

import cn.edu.swu.rbac.api.auth.dto.request.UserLoginRequest;
import cn.edu.swu.rbac.api.auth.dto.request.UserRegisterRequest;

public interface AuthService {

    Long register(UserRegisterRequest registerRequest);

    String login(UserLoginRequest loginRequest);

}
