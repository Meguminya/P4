package cn.edu.swu.rbac.auth.service;

import cn.edu.swu.rbac.auth.dto.request.UserRegisterRequest;

public interface AuthService {

    Long register(UserRegisterRequest registerRequest);

}
