package cn.edu.swu.rbac.controller;

import cn.edu.swu.rbac.api.auth.controller.AuthController;
import cn.edu.swu.rbac.api.auth.dto.request.UserRegisterRequest;
import cn.edu.swu.rbac.common.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthControllerTest {

    @Autowired
    private AuthController authController;

    @Test
    void testRegister_Success() {
        // Given - 创建一个唯一的用户名和邮箱
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("testuser_" + System.currentTimeMillis())
                .password("password123")
                .confirmPassword("password123")
                .email("test" + System.currentTimeMillis() + "@swu.edu.cn")
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("成功注册", response.getMessage());
        assertNotNull(response.getData());
        assertNotNull(response.getData().get("userID"));
        assertTrue(response.getData().get("userID") > 0);
    }

    @Test
    void testRegister_PasswordMismatch() {
        // Given - 两次密码不一致
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("testuser_mismatch")
                .password("password123")
                .confirmPassword("password456")
                .email("mismatch@swu.edu.cn")
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("两次密码不一致", response.getMessage());
    }

    @Test
    void testRegister_UsernameAlreadyExists() {
        // Given - 用户名已存在（admin 是 data.sql 中的初始用户）
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("admin")
                .password("password123")
                .confirmPassword("password123")
                .email("newadmin@swu.edu.cn")
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("用户名已存在", response.getMessage());
    }

    @Test
    void testRegister_EmailAlreadyExists() {
        // Given - 邮箱已被注册
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("newuniqueuser")
                .password("password123")
                .confirmPassword("password123")
                .email("admin@swu.edu.cn")  // admin@swu.edu.cn 是初始用户的邮箱
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("邮箱已存在", response.getMessage());
    }

    @Test
    void testRegister_UsernameTooShort() {
        // Given - 用户名太短（小于 3 字符）
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("ab")
                .password("password123")
                .confirmPassword("password123")
                .email("short@swu.edu.cn")
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then - Jakarta Validation 会在参数绑定时失败，返回 400
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testRegister_UsernameTooLong() {
        // Given - 用户名太长（大于 50 字符）
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("a".repeat(51))
                .password("password123")
                .confirmPassword("password123")
                .email("longuser@swu.edu.cn")
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testRegister_InvalidEmail() {
        // Given - 无效的邮箱格式
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("validuser")
                .password("password123")
                .confirmPassword("password123")
                .email("not-an-email")
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testRegister_PasswordTooShort() {
        // Given - 密码太短（小于 3 字符）
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("validuser")
                .password("ab")
                .confirmPassword("ab")
                .email("shortpwd@swu.edu.cn")
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testRegister_EmptyUsername() {
        // Given - 用户名为空
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("")
                .password("password123")
                .confirmPassword("password123")
                .email("emptyuser@swu.edu.cn")
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testRegister_EmptyPassword() {
        // Given - 密码为空
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("validuser")
                .password("")
                .confirmPassword("")
                .email("emptypwd@swu.edu.cn")
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testRegister_EmptyEmail() {
        // Given - 邮箱为空
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("validuser")
                .password("password123")
                .confirmPassword("password123")
                .email("")
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testRegister_EmailTooLong() {
        // Given - 邮箱太长（大于 100 字符）
        String longEmail = "a".repeat(90) + "@swu.edu.cn";  // 总长度 > 100
        UserRegisterRequest request = UserRegisterRequest.builder()
                .username("validuser")
                .password("password123")
                .confirmPassword("password123")
                .email(longEmail)
                .build();

        // When
        ApiResponse<Map<String, Long>> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }
}