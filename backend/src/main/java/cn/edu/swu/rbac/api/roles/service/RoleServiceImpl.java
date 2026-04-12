package cn.edu.swu.rbac.api.roles.service;


import cn.edu.swu.rbac.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.rbac.api.roles.dto.response.RoleResponse;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.RoleMapper;
import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;

    @Override
    public List<RoleResponse> getAllRoles() {
        // 1. roleMapper.selectAll(): 从数据库拿到所有“猪”(原始 Role 实体列表)
        // 2. .stream(): 开启自动化流水线，让“猪”排好队准备加工
        return roleMapper.selectAll().stream()
                // 3. .map(): 加工机器。把每一头“猪”(r) 转换成 “火腿肠”(RoleResponse)
                //    只提取前端需要的字段，包装进 DTO 盒子
                .map(r -> RoleResponse.builder()
                        .id(r.getId())
                        .name(r.getName())
                        .description(r.getDescription())
                        .build())
                // 4. .collect(): 打包装箱。把加工好的所有“火腿肠”重新收集成一个 List 返回
                .collect(Collectors.toList());
    }

    @Override
    public RoleResponse getRoleById(Long id){
        List<Role> roles = roleMapper.selectWithPermissions(id);
        if(roles == null || roles.isEmpty()){
            throw new IllegalArgumentException("角色不存在");

        }
        return convertToResponse(roles.get(0));
    }

    @Override
    public List<PermissionResponse> getRolePermissions(Long id) {
        return permissionMapper.selectByRole(id).stream()
                .map(this::convertPermission).collect(Collectors.toList());
    }

    private PermissionResponse convertPermission(Permission p){
        return PermissionResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .resource(p.getResource())
                .action(p.getAction())
                .description(p.getDescription())
                .createdAt(p.getCreatedAt())
                .build();
    }

    private RoleResponse convertToResponse(Role role){
        return RoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .description((role.getDescription()))
                // 嵌套流水线：把角色里的权限实体(Model) 全部加工成 权限响应对象(DTO)
                .permissions(role.getPermissions() != null
                        ?role.getPermissions().stream().map(this::convertPermission)
                        .collect(Collectors.toList())
                        : Collections.emptyList())
                .build();
    }

}
