package cn.edu.swu.rbac.controller;

import cn.edu.swu.rbac.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.rbac.api.roles.controller.RoleController;
import cn.edu.swu.rbac.api.roles.dto.response.RoleResponse;
import cn.edu.swu.rbac.common.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class RoleControllerTest {

    @Autowired
    private RoleController roleController;

    @Test
    void testGetAllRoles_Success() {
        // When
        ApiResponse<List<RoleResponse>> response = roleController.getAllRoles();

        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("查询成功", response.getMessage());
        assertNotNull(response.getData());
        assertFalse(response.getData().isEmpty());
    }

    @Test
    void testGetAllRoles_ReturnExpectedFormat() {
        // When
        ApiResponse<List<RoleResponse>> response = roleController.getAllRoles();

        // Then
        assertNotNull(response.getData());
        RoleResponse firstRole = response.getData().get(0);
        assertNotNull(firstRole.getId());
        assertNotNull(firstRole.getName());
        assertNotNull(firstRole.getDescription());
    }

    @Test
    void testGetAllRoles_ContainsAllRoles() {
        // When
        ApiResponse<List<RoleResponse>> response = roleController.getAllRoles();

        // Then - 应该包含所有 3 个角色
        assertEquals(3, response.getData().size());
    }

    @Test
    void testGetRoleById_Success() {
        // Given - 存在的角色 ID
        Long roleId = 1L;

        // When
        ApiResponse<RoleResponse> response = roleController.getRoleById(roleId);

        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("查询成功", response.getMessage());
        assertNotNull(response.getData());
        assertEquals(roleId, response.getData().getId());
        assertEquals("ROLE_ADMIN", response.getData().getName());
        assertNotNull(response.getData().getPermissions());
    }

    @Test
    void testGetRoleById_ReturnRoleWithPermissions() {
        // Given
        Long roleId = 1L;

        // When
        ApiResponse<RoleResponse> response = roleController.getRoleById(roleId);

        // Then - 角色应该包含权限列表
        assertNotNull(response.getData().getPermissions());
        assertFalse(response.getData().getPermissions().isEmpty());
    }

    @Test
    void testGetRoleById_NotFound() {
        // Given - 不存在的 ID
        Long roleId = 9999L;

        // When
        ApiResponse<RoleResponse> response = roleController.getRoleById(roleId);

        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("角色不存在", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    void testGetRoleById_NegativeId() {
        // Given - 负数 ID
        Long roleId = -1L;

        // When
        ApiResponse<RoleResponse> response = roleController.getRoleById(roleId);

        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testGetRoleById_ZeroId() {
        // Given - 零 ID
        Long roleId = 0L;

        // When
        ApiResponse<RoleResponse> response = roleController.getRoleById(roleId);

        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testGetRolePermissions_Success() {
        // Given - 存在的角色 ID
        Long roleId = 1L;

        // When
        ApiResponse<List<PermissionResponse>> response = roleController.getRolePermissions(roleId);

        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("查询成功", response.getMessage());
        assertNotNull(response.getData());
        assertFalse(response.getData().isEmpty());
    }

    @Test
    void testGetRolePermissions_ReturnCorrectFormat() {
        // Given
        Long roleId = 1L;

        // When
        ApiResponse<List<PermissionResponse>> response = roleController.getRolePermissions(roleId);

        // Then
        assertNotNull(response.getData());
        PermissionResponse firstPermission = response.getData().get(0);
        assertNotNull(firstPermission.getId());
        assertNotNull(firstPermission.getName());
        assertNotNull(firstPermission.getResource());
        assertNotNull(firstPermission.getAction());
    }

    @Test
    void testGetRolePermissions_NotFound() {
        // Given - 不存在的角色 ID
        Long roleId = 9999L;

        // When
        ApiResponse<List<PermissionResponse>> response = roleController.getRolePermissions(roleId);

        // Then - 应该返回空列表而不是错误
        // 因为 Service 层不会因为角色不存在而抛异常
        assertNotNull(response.getData());
        assertTrue(response.getData().isEmpty());
    }

    @Test
    void testGetRolePermissions_AdminRole_HasManyPermissions() {
        // Given - ROLE_ADMIN (ID=1)
        Long roleId = 1L;

        // When
        ApiResponse<List<PermissionResponse>> response = roleController.getRolePermissions(roleId);

        // Then
        assertTrue(response.getData().size() >= 10);
    }

    @Test
    void testGetRolePermissions_GuestRole_HasFewPermissions() {
        // Given - ROLE_GUEST (ID=3)
        Long roleId = 3L;

        // When
        ApiResponse<List<PermissionResponse>> response = roleController.getRolePermissions(roleId);

        // Then
        assertTrue(response.getData().size() <= 5);
    }
}