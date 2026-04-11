package cn.edu.swu.rbac.auth.service;


import cn.edu.swu.rbac.auth.dto.response.PermissionResponse;

import java.util.List;

public interface PermissionService {
    List<PermissionResponse> getAllPermissions();
    PermissionResponse getPermissionById(Long id);
}
