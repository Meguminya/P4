package cn.edu.swu.rbac.api.roles.service;

import cn.edu.swu.rbac.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.rbac.api.roles.dto.response.RoleResponse;

import java.util.List;

public interface RoleService {
    List<RoleResponse> getAllRoles();
    RoleResponse getRoleById(Long id);
    List<PermissionResponse> getRolePermissions(Long id);
}
