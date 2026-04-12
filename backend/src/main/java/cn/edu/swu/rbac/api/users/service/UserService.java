package cn.edu.swu.rbac.api.users.service;

import cn.edu.swu.rbac.api.users.dto.response.PageResult;
import cn.edu.swu.rbac.api.users.dto.response.UserResponse;

public interface UserService {
    PageResult<UserResponse> getUsers(int page, int size,
            String username, String email, Boolean enable);

    UserResponse getUserById(Long id);
    
    void deleteUser(Long id);
    
    // 添加用户更新接口
    void updateUser(Long id, String username, String email, Boolean enabled);
}