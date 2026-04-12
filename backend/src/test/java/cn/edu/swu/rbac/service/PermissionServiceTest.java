package cn.edu.swu.rbac.service;

import cn.edu.swu.rbac.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.rbac.api.permissions.service.PermissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PermissionServiceTest {

    @Autowired
    private PermissionService permissionService;

    @Test
    void testGetAllPermissions_Success() {
        // When
        List<PermissionResponse> permissions = permissionService.getAllPermissions();

        // Then
        assertNotNull(permissions);
        assertFalse(permissions.isEmpty());
        assertTrue(permissions.size() >= 13);  // 根据 data.sql，至少有 13 个权限
    }

    @Test
    void testGetAllPermissions_ReturnCorrectFields() {
        // When
        List<PermissionResponse> permissions = permissionService.getAllPermissions();

        // Then - 验证每个权限都有必要字段
        for (PermissionResponse permission : permissions) {
            assertNotNull(permission.getId());
            assertNotNull(permission.getName());
            assertNotNull(permission.getResource());
            assertNotNull(permission.getAction());
        }
    }

    @Test
    void testGetAllPermissions_ContainsExpectedPermissions() {
        // When
        List<PermissionResponse> permissions = permissionService.getAllPermissions();

        // Then - 验证包含常见的权限
        boolean hasUserPermission = permissions.stream()
                .anyMatch(p -> p.getName().contains("user"));
        boolean hasRolePermission = permissions.stream()
                .anyMatch(p -> p.getName().contains("role"));
        boolean hasSystemPermission = permissions.stream()
                .anyMatch(p -> p.getName().contains("system"));

        assertTrue(hasUserPermission, "应该包含用户相关权限");
        assertTrue(hasRolePermission, "应该包含角色相关权限");
        assertTrue(hasSystemPermission, "应该包含系统相关权限");
    }

    @Test
    void testGetPermissionById_Success() {
        // Given - 存在的权限 ID
        Long permissionId = 1L;

        // When
        PermissionResponse permission = permissionService.getPermissionById(permissionId);

        // Then
        assertNotNull(permission);
        assertEquals(permissionId, permission.getId());
        assertNotNull(permission.getName());
        assertNotNull(permission.getResource());
        assertNotNull(permission.getAction());
        assertNotNull(permission.getDescription());
    }

    @Test
    void testGetPermissionById_ReturnAllFields() {
        // Given
        Long permissionId = 1L;

        // When
        PermissionResponse permission = permissionService.getPermissionById(permissionId);

        // Then - 验证所有字段都不为 null
        assertNotNull(permission.getId());
        assertNotNull(permission.getName());
        assertNotNull(permission.getResource());
        assertNotNull(permission.getAction());
        assertNotNull(permission.getDescription());
        assertNotNull(permission.getCreatedAt());
    }

    @Test
    void testGetPermissionById_NotFound() {
        // Given - 不存在的 ID
        Long permissionId = 9999L;

        // When & Then - 应该抛出异常
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> permissionService.getPermissionById(permissionId)
        );

        assertEquals("权限不存在", exception.getMessage());
    }

    @Test
    void testGetPermissionById_NegativeId() {
        // Given - 负数 ID
        Long permissionId = -1L;

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> permissionService.getPermissionById(permissionId));
    }

    @Test
    void testGetPermissionById_ZeroId() {
        // Given - 零 ID
        Long permissionId = 0L;

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> permissionService.getPermissionById(permissionId));
    }

    @Test
    void testGetPermissionById_NullId() {
        // Given - null ID
        Long permissionId = null;

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> permissionService.getPermissionById(permissionId));
    }

    @Test
    void testGetPermissionById_LargeId() {
        // Given - 很大的 ID
        Long permissionId = 999999999L;

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> permissionService.getPermissionById(permissionId));
    }
}