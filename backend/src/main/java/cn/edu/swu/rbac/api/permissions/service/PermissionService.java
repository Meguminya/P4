package cn.edu.swu.rbac.api.permissions.service;


import cn.edu.swu.rbac.api.permissions.dto.response.PermissionResponse;

import java.util.List;

public interface PermissionService {
    List<PermissionResponse> getAllPermissions();
    PermissionResponse getPermissionById(Long id);
}
