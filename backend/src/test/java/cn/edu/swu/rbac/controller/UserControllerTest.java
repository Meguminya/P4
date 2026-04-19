package cn.edu.swu.rbac.controller;

import cn.edu.swu.rbac.api.users.controller.UserController;
import cn.edu.swu.rbac.api.users.dto.response.PageResult;
import cn.edu.swu.rbac.api.users.dto.response.UserResponse;
import cn.edu.swu.rbac.common.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserControllerTest {

    @Autowired
    private UserController userController;

    @Test
    void testGetUsers_Success() {
        // When
        ApiResponse<PageResult<UserResponse>> response =
                userController.getUsers(0, 10, null, null, null);

        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("查询成功", response.getMessage());
        assertNotNull(response.getData());
        assertNotNull(response.getData().getContent());
        assertFalse(response.getData().getContent().isEmpty());
    }

    @Test
    void testGetUsers_ReturnCorrectPagination() {
        // When
        ApiResponse<PageResult<UserResponse>> response =
                userController.getUsers(0, 10, null, null, null);

        // Then
        PageResult<UserResponse> result = response.getData();
        assertEquals(10, result.getPageSize());
        assertTrue(result.getTotalElements() > 0);
        assertTrue(result.getTotalPages() > 0);
    }

    @Test
    void testGetUsers_DefaultPagination() {
        // When - 使用默认参数
        ApiResponse<PageResult<UserResponse>> response =
                userController.getUsers(0, 10, null, null, null);

        // Then
        assertNotNull(response.getData());
        assertEquals(10, response.getData().getPageSize());
    }

    @Test
    void testGetUsers_WithUsernameFilter() {
        // When
        ApiResponse<PageResult<UserResponse>> response =
                userController.getUsers(0, 10, "admin", null, null);

        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
    }

    @Test
    void testGetUsers_WithEmailFilter() {
        // When
        ApiResponse<PageResult<UserResponse>> response =
                userController.getUsers(0, 10, null, "swu.edu.cn", null);

        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
    }

    @Test
    void testGetUsers_WithEnabledFilter() {
        // When
        ApiResponse<PageResult<UserResponse>> response =
                userController.getUsers(0, 10, null, null, true);

        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
    }

    @Test
    void testGetUsers_InvalidPageSize() {
        // When - size 过大
        ApiResponse<PageResult<UserResponse>> response =
                userController.getUsers(0, 1000, null, null, null);

        // Then - 应该被限制为 100
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(100, response.getData().getPageSize());
    }

    @Test
    void testGetUsers_NegativePageSize() {
        // When - size 为负数
        ApiResponse<PageResult<UserResponse>> response =
                userController.getUsers(0, -1, null, null, null);

        // Then - 应该默认为 10
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(10, response.getData().getPageSize());
    }

    @Test
    void testGetUserById_Success() {
        // Given
        Long userId = 1L;

        // When
        ApiResponse<UserResponse> response = userController.getUserById(userId);

        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("查询成功", response.getMessage());
        assertNotNull(response.getData());
        assertEquals(userId, response.getData().getId());
        assertNotNull(response.getData().getUsername());
        assertNotNull(response.getData().getEmail());
    }

    @Test
    void testGetUserById_ReturnAllFields() {
        // Given
        Long userId = 1L;

        // When
        ApiResponse<UserResponse> response = userController.getUserById(userId);

        // Then
        UserResponse user = response.getData();
        assertNotNull(user.getId());
        assertNotNull(user.getUsername());
        assertNotNull(user.getEmail());
        assertNotNull(user.getEnabled());
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getRoles());
    }

    @Test
    void testGetUserById_NotFound() {
        // Given
        Long userId = 9999L;

        // When
        ApiResponse<UserResponse> response = userController.getUserById(userId);

        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("用户不存在", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    void testGetUserById_NegativeId() {
        // Given
        Long userId = -1L;

        // When
        ApiResponse<UserResponse> response = userController.getUserById(userId);

        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testGetUserById_ZeroId() {
        // Given
        Long userId = 0L;

        // When
        ApiResponse<UserResponse> response = userController.getUserById(userId);

        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testDeleteUser_Success() {
        // Given - 先检查用户是否存在
        Long userId = 2L;

        // When
        ApiResponse<Void> response = userController.deleteUser(userId);

        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("删除成功", response.getMessage());
    }

    @Test
    void testDeleteUser_NotFound() {
        // Given
        Long userId = 9999L;

        // When
        ApiResponse<Void> response = userController.deleteUser(userId);

        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("用户不存在", response.getMessage());
    }

    @Test
    void testDeleteUser_NegativeId() {
        // Given
        Long userId = -1L;

        // When
        ApiResponse<Void> response = userController.deleteUser(userId);

        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testDeleteUser_ZeroId() {
        // Given
        Long userId = 0L;

        // When
        ApiResponse<Void> response = userController.deleteUser(userId);

        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }
    @Test
    void testUpdateUser_Success() {
        // Given
        Long userId = 1L;
        
        // When
        ApiResponse<Void> response = userController.updateUser(userId, null, "updated@swu.edu.cn", null);
        
        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("更新成功", response.getMessage());
    }

    @Test
    void testUpdateUser_NotFound() {
        // Given
        Long userId = 9999L;
        
        // When
        ApiResponse<Void> response = userController.updateUser(userId, "newuser", "new@swu.edu.cn", true);
        
        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("用户不存在", response.getMessage());
    }

    @Test
    void testUpdateUser_NegativeId() {
        // Given
        Long userId = -1L;
        
        // When
        ApiResponse<Void> response = userController.updateUser(userId, "newuser", "new@swu.edu.cn", true);
        
        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testUpdateUser_ZeroId() {
        // Given
        Long userId = 0L;
        
        // When
        ApiResponse<Void> response = userController.updateUser(userId, "newuser", "new@swu.edu.cn", true);
        
        // Then
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }
}