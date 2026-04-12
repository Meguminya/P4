package cn.edu.swu.rbac.service;

import cn.edu.swu.rbac.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.rbac.api.roles.dto.response.RoleResponse;
import cn.edu.swu.rbac.api.roles.service.RoleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class RoleServiceTest {

    @Autowired
    private RoleService roleService;

    @Test
    void testGetAllRoles_Success() {
        // When
        List<RoleResponse> roles = roleService.getAllRoles();

        // Then
        assertNotNull(roles);
        assertFalse(roles.isEmpty());
        assertTrue(roles.size() >= 3);  // 根据 data.sql，至少有 3 个角色
    }

    @Test
    void testGetAllRoles_ReturnCorrectFields() {
        // When
        List<RoleResponse> roles = roleService.getAllRoles();

        // Then - 验证每个角色都有必要字段
        for (RoleResponse role : roles) {
            assertNotNull(role.getId());
            assertNotNull(role.getName());
            assertNotNull(role.getDescription());
        }
    }

    @Test
    void testGetAllRoles_ContainsExpectedRoles() {
        // When
        List<RoleResponse> roles = roleService.getAllRoles();

        // Then - 验证包含常见的角色
        boolean hasAdminRole = roles.stream()
                .anyMatch(r -> r.getName().contains("ADMIN"));
        boolean hasUserRole = roles.stream()
                .anyMatch(r -> r.getName().contains("USER"));
        boolean hasGuestRole = roles.stream()
                .anyMatch(r -> r.getName().contains("GUEST"));

        assertTrue(hasAdminRole, "应该包含管理员角色");
        assertTrue(hasUserRole, "应该包含用户角色");
        assertTrue(hasGuestRole, "应该包含访客角色");
    }

    @Test
    void testGetRoleById_Success() {
        // Given - 存在的角色 ID
        Long roleId = 1L;

        // When
        RoleResponse role = roleService.getRoleById(roleId);

        // Then
        assertNotNull(role);
        assertEquals(roleId, role.getId());
        assertNotNull(role.getName());
        assertNotNull(role.getDescription());
        assertNotNull(role.getPermissions());  // 权限列表不应该为 null
    }

    @Test
    void testGetRoleById_ReturnAllFields() {
        // Given
        Long roleId = 1L;

        // When
        RoleResponse role = roleService.getRoleById(roleId);

        // Then - 验证所有字段都不为 null
        assertNotNull(role.getId());
        assertNotNull(role.getName());
        assertNotNull(role.getDescription());
        assertNotNull(role.getPermissions());
    }

    @Test
    void testGetRoleById_NotFound() {
        // Given - 不存在的 ID
        Long roleId = 9999L;

        // When & Then - 应该抛出异常
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> roleService.getRoleById(roleId)
        );

        assertEquals("角色不存在", exception.getMessage());
    }

    @Test
    void testGetRoleById_NegativeId() {
        // Given - 负数 ID
        Long roleId = -1L;

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> roleService.getRoleById(roleId));
    }

    @Test
    void testGetRoleById_ZeroId() {
        // Given - 零 ID
        Long roleId = 0L;

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> roleService.getRoleById(roleId));
    }

    @Test
    void testGetRolePermissions_Success() {
        // Given - 存在的角色 ID
        Long roleId = 1L;

        // When
        List<PermissionResponse> permissions = roleService.getRolePermissions(roleId);

        // Then
        assertNotNull(permissions);
        // ROLE_ADMIN 应该有很多权限
        assertTrue(permissions.size() >= 10);
    }

    @Test
    void testGetRolePermissions_ReturnCorrectFields() {
        // Given
        Long roleId = 1L;

        // When
        List<PermissionResponse> permissions = roleService.getRolePermissions(roleId);

        // Then - 验证每个权限都有必要字段
        for (PermissionResponse permission : permissions) {
            assertNotNull(permission.getId());
            assertNotNull(permission.getName());
            assertNotNull(permission.getResource());
            assertNotNull(permission.getAction());
        }
    }

    @Test
    void testGetRolePermissions_RoleNotFound() {
        // Given - 不存在的角色 ID
        Long roleId = 9999L;

        // When & Then - 应该返回空列表而不是抛异常
        // 因为 selectByRole 使用 LEFT JOIN，找不到角色时返回空列表
        List<PermissionResponse> permissions = roleService.getRolePermissions(roleId);
        assertNotNull(permissions);
        assertTrue(permissions.isEmpty());
    }

    @Test
    void testGetRolePermissions_UserRole_HasFewerPermissions() {
        // Given - ROLE_USER (ID=2) 应该有较少权限
        Long roleId = 2L;

        // When
        List<PermissionResponse> permissions = roleService.getRolePermissions(roleId);

        // Then
        assertNotNull(permissions);
        // ROLE_USER 权限应该少于 ROLE_ADMIN
        assertTrue(permissions.size() < 13);
    }

    @Test
    void testGetRolePermissions_GuestRole_HasReadOnlyPermissions() {
        // Given - ROLE_GUEST (ID=3) 应该有很少权限
        Long roleId = 3L;

        // When
        List<PermissionResponse> permissions = roleService.getRolePermissions(roleId);

        // Then
        assertNotNull(permissions);
        // 访客角色应该只有少量只读权限
        assertTrue(permissions.size() <= 5);
    }
}