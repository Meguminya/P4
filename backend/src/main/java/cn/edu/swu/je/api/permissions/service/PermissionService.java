package cn.edu.swu.je.api.permissions.service;


import cn.edu.swu.je.api.permissions.dto.response.PermissionResponse;

import java.util.List;

public interface PermissionService {
    List<PermissionResponse> getAllPermissions();
    PermissionResponse getPermissionById(Long id);
}
