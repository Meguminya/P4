package cn.edu.swu.rbac.controller;

import cn.edu.swu.rbac.api.permissions.controller.PermissionController;
import cn.edu.swu.rbac.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.rbac.common.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PermissionControllerTest {

    @Autowired
    private PermissionController permissionController;

    @Test
    void testGetAllPermissions_Success() {
        // Given - 数据库已有初始数据（data.sql）

        // When - 调用接口
        ApiResponse<List<PermissionResponse>> response =
                permissionController.getAllPermissions();

        // Then - 验证成功
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("查询成功", response.getMessage());
        assertNotNull(response.getData());
        assertFalse(response.getData().isEmpty());
    }

    @Test
    void testGetAllPermissions_ReturnExpectedFormat() {
        // When
        ApiResponse<List<PermissionResponse>> response =
                permissionController.getAllPermissions();

        // Then - 验证返回数据格式
        assertNotNull(response.getData());
        PermissionResponse firstPermission = response.getData().get(0);
        assertNotNull(firstPermission.getId());
        assertNotNull(firstPermission.getName());
        assertNotNull(firstPermission.getResource());
        assertNotNull(firstPermission.getAction());
    }

    @Test
    void testGetPermissionById_Success() {
        // Given - 存在的权限 ID
        Long permissionId = 1L;

        // When
        ApiResponse<PermissionResponse> response =
                permissionController.getPermissionById(permissionId);

        // Then - 验证成功
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("查询成功", response.getMessage());
        assertNotNull(response.getData());
        assertEquals(permissionId, response.getData().getId());
        assertNotNull(response.getData().getName());
        assertNotNull(response.getData().getResource());
        assertNotNull(response.getData().getAction());
    }

    @Test
    void testGetPermissionById_NotFound() {
        // Given - 不存在的 ID
        Long permissionId = 9999L;

        // When
        ApiResponse<PermissionResponse> response =
                permissionController.getPermissionById(permissionId);

        // Then - 应该返回 400（业务异常）
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("权限不存在", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    void testGetPermissionById_NegativeId() {
        // Given - 负数 ID
        Long permissionId = -1L;

        // When
        ApiResponse<PermissionResponse> response =
                permissionController.getPermissionById(permissionId);

        // Then - 应该返回 400
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testGetPermissionById_ZeroId() {
        // Given - 零 ID
        Long permissionId = 0L;

        // When
        ApiResponse<PermissionResponse> response =
                permissionController.getPermissionById(permissionId);

        // Then - 应该返回 400
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }
}