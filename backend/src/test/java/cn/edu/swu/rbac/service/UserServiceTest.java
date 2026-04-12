package cn.edu.swu.rbac.service;

import cn.edu.swu.rbac.api.users.dto.response.PageResult;
import cn.edu.swu.rbac.api.users.dto.response.UserResponse;
import cn.edu.swu.rbac.api.users.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    void testGetUsers_BasicPagination() {
        // When
        PageResult<UserResponse> result = userService.getUsers(0, 10, null, null, null);

        // Then
        assertNotNull(result);
        assertNotNull(result.getContent());
        assertFalse(result.getContent().isEmpty());
        assertTrue(result.getTotalElements() > 0);
        assertTrue(result.getTotalPages() > 0);
        assertEquals(10, result.getPageSize());
    }

    @Test
    void testGetUsers_DefaultPageSize() {
        // When - size < 1 时应该默认为 10
        PageResult<UserResponse> result = userService.getUsers(0, 0, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(10, result.getPageSize());
    }

    @Test
    void testGetUsers_MaxPageSizeLimited() {
        // When - size > 100 时应该限制为 100
        PageResult<UserResponse> result = userService.getUsers(0, 500, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(100, result.getPageSize());
    }

    @Test
    void testGetUsers_WithUsernameFilter() {
        // When - 按用户名筛选
        PageResult<UserResponse> result = userService.getUsers(0, 10, "admin", null, null);

        // Then
        assertNotNull(result);
        // 如果有匹配的用户，应该只返回包含 "admin" 的用户
        if (!result.getContent().isEmpty()) {
            assertTrue(result.getContent().stream()
                    .allMatch(u -> u.getUsername().contains("admin")));
        }
    }

    @Test
    void testGetUsers_WithEmailFilter() {
        // When - 按邮箱筛选
        PageResult<UserResponse> result = userService.getUsers(0, 10, null, "swu.edu.cn", null);

        // Then
        assertNotNull(result);
        if (!result.getContent().isEmpty()) {
            assertTrue(result.getContent().stream()
                    .allMatch(u -> u.getEmail().contains("swu.edu.cn")));
        }
    }

    @Test
    void testGetUsers_WithEnabledFilter() {
        // When - 按启用状态筛选
        PageResult<UserResponse> result = userService.getUsers(0, 10, null, null, true);

        // Then
        assertNotNull(result);
        if (!result.getContent().isEmpty()) {
            assertTrue(result.getContent().stream()
                    .allMatch(u -> Boolean.TRUE.equals(u.getEnabled())));
        }
    }

    @Test
    void testGetUsers_WithAllFilters() {
        // When - 组合筛选
        PageResult<UserResponse> result = userService.getUsers(0, 10, "admin", "swu.edu.cn", true);

        // Then
        assertNotNull(result);
        assertTrue(result.getPageSize() == 10);
    }

    @Test
    void testGetUsers_PageCalculation() {
        // When - 查询第 2 页
        PageResult<UserResponse> result = userService.getUsers(1, 10, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getCurrentPages());  // 注意：代码中 currentPages 有拼写问题
    }

    @Test
    void testGetUsers_ReturnCorrectFields() {
        // When
        PageResult<UserResponse> result = userService.getUsers(0, 10, null, null, null);

        // Then - 验证返回的用户字段
        if (!result.getContent().isEmpty()) {
            UserResponse user = result.getContent().get(0);
            assertNotNull(user.getId());
            assertNotNull(user.getUsername());
            assertNotNull(user.getEmail());
            assertNotNull(user.getEnabled());
        }
    }

    @Test
    void testGetUserById_Success() {
        // Given - 存在的用户 ID
        Long userId = 1L;

        // When
        UserResponse user = userService.getUserById(userId);

        // Then
        assertNotNull(user);
        assertEquals(userId, user.getId());
        assertNotNull(user.getUsername());
        assertNotNull(user.getEmail());
        assertNotNull(user.getEnabled());
    }

    @Test
    void testGetUserById_ReturnAllFields() {
        // Given
        Long userId = 1L;

        // When
        UserResponse user = userService.getUserById(userId);

        // Then - 验证所有字段
        assertNotNull(user.getId());
        assertNotNull(user.getUsername());
        assertNotNull(user.getEmail());
        assertNotNull(user.getEnabled());
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getRoles());  // 应该包含角色列表
    }

    @Test
    void testGetUserById_NotFound() {
        // Given - 不存在的 ID
        Long userId = 9999L;

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.getUserById(userId)
        );

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testGetUserById_NegativeId() {
        // Given
        Long userId = -1L;

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> userService.getUserById(userId));
    }

    @Test
    void testGetUserById_ZeroId() {
        // Given
        Long userId = 0L;

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> userService.getUserById(userId));
    }

    @Test
    void testDeleteUser_Success() {
        // Given - 需要一个存在且可以删除的用户
        // 先创建一个用户，或者使用一个我们知道存在的用户
        Long userId = 2L;  // 假设 ID=2 存在且可删除

        // When & Then - 不应该抛出异常
        assertDoesNotThrow(() -> userService.deleteUser(userId));
    }

    @Test
    void testDeleteUser_NotFound() {
        // Given - 不存在的 ID
        Long userId = 9999L;

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.deleteUser(userId)
        );

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testDeleteUser_NegativeId() {
        // Given
        Long userId = -1L;

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> userService.deleteUser(userId));
    }

    @Test
    void testDeleteUser_ZeroId() {
        // Given
        Long userId = 0L;

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> userService.deleteUser(userId));
    }
    @Test
    void testUpdateUser_Success() {
        // Given - 更新已存在的用户
        Long userId = 1L;
        String newUsername = null;  // 不更新用户名
        String newEmail = "newemail@swu.edu.cn";
        Boolean newEnabled = true;
        
        // When & Then - 不应该抛出异常
        assertDoesNotThrow(() -> userService.updateUser(userId, newUsername, newEmail, newEnabled));
    }

    @Test
    void testUpdateUser_NotFound() {
        // Given - 不存在的用户ID
        Long userId = 9999L;
        
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUser(userId, "newuser", "new@swu.edu.cn", true)
        );
        
        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testUpdateUser_NegativeId() {
        // Given
        Long userId = -1L;
        
        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(userId, "newuser", "new@swu.edu.cn", true));
    }

    @Test
    void testUpdateUser_ZeroId() {
        // Given
        Long userId = 0L;
        
        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(userId, "newuser", "new@swu.edu.cn", true));
    }
        
}