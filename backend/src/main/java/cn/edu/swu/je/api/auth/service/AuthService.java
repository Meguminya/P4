package cn.edu.swu.je.api.auth.service;

import cn.edu.swu.je.api.auth.dto.request.UserLoginRequest;
import cn.edu.swu.je.api.auth.dto.request.UserRegisterRequest;

public interface AuthService {

    Long register(UserRegisterRequest registerRequest);

    String login(UserLoginRequest loginRequest);

}
