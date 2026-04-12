package cn.edu.swu.rbac.api.permissions.service;

import cn.edu.swu.rbac.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.model.Permission;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService{
    private final PermissionMapper permissionMapper;

    private PermissionResponse convert(Permission p){
        return PermissionResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .resource(p.getResource())
                .action(p.getAction())
                .description(p.getDescription())
                .createdAt(p.getCreatedAt())
                .build();
    }

    @Override
    public List<PermissionResponse> getAllPermissions(){
        List<Permission> permissions = permissionMapper.selectAll();
        return permissions.stream().map(this::convert).collect(Collectors.toList());
    }

    @Override
    public PermissionResponse getPermissionById(Long id){
        Permission permission = permissionMapper.selectById(id);
        if (permission == null){
            throw new IllegalArgumentException("权限不存在");
        }
        return convert(permission);
    }

}
