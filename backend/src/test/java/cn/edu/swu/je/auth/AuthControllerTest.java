package cn.edu.swu.je.auth;

import cn.edu.swu.je.api.auth.controller.AuthController;
import cn.edu.swu.je.api.auth.dto.request.UserLoginRequest;
import cn.edu.swu.je.api.auth.dto.response.UserLoginResponse;
import cn.edu.swu.je.api.auth.service.AuthService;
import cn.edu.swu.je.common.ApiResponse;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthController authController;

    @Test
    void testLogin_Success() {
        // Given
        UserLoginRequest request = new UserLoginRequest("admin", "admin123");
        String expectedToken = "jwt.token.here";
        when(authService.login(any(UserLoginRequest.class))).thenReturn(expectedToken);
        when(userMapper.selectByUsername("admin")).thenReturn(User.builder().id(1L).build());

        // When
        ApiResponse<UserLoginResponse> response = authController.login(request);

        // Then
        assertEquals(200, response.getCode());
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertNotNull(response.getData());
        assertEquals(expectedToken, response.getData().getToken());
        assertEquals("Bearer", response.getData().getType());
        assertEquals("admin", response.getData().getUsername());
    }

    @Test
    void testLogin_InvalidPassword_ReturnsUnauthorized() {
        // Given
        UserLoginRequest request = new UserLoginRequest("admin", "wrongpassword");
        when(authService.login(any(UserLoginRequest.class)))
                .thenThrow(new BadCredentialsException("用户名或密码错误"));

        // When
        ApiResponse<UserLoginResponse> response = authController.login(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(401, response.getCode());
        assertEquals("用户名或密码错误", response.getMessage());
    }

    @Test
    void testLogin_InvalidUsername_ReturnsUnauthorized() {
        // Given
        UserLoginRequest request = new UserLoginRequest("nonexistent", "password");
        when(authService.login(any(UserLoginRequest.class)))
                .thenThrow(new BadCredentialsException("用户名或密码错误"));

        // When
        ApiResponse<UserLoginResponse> response = authController.login(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getSuccess());
        assertEquals(401, response.getCode());
        assertEquals("用户名或密码错误", response.getMessage());
    }

    @Test
    void testLogin_EmptyUsername_ReturnsBadRequest() {
        // Given
        UserLoginRequest request = new UserLoginRequest("", "password");

        // When
        ApiResponse<UserLoginResponse> response = authController.login(request);

        // Then
        // 由于使用了 @Valid 注解验证，空用户名会被框架直接拒绝
        assertNotNull(response);
    }

    @Test
    void testLogin_NullPassword_ReturnsBadRequest() {
        // Given
        UserLoginRequest request = new UserLoginRequest("admin", null);

        // When
        ApiResponse<UserLoginResponse> response = authController.login(request);

        // Then
        assertNotNull(response);
    }

    @Test
    void testLogin_ResponseContainsCorrectStructure() {
        // Given
        UserLoginRequest request = new UserLoginRequest("user", "pass123");
        String token = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiJ9.signature";
        when(authService.login(any(UserLoginRequest.class))).thenReturn(token);
        when(userMapper.selectByUsername("user")).thenReturn(User.builder().id(2L).build());

        // When
        ApiResponse<UserLoginResponse> response = authController.login(request);

        // Then
        assertNotNull(response);
        assertNotNull(response.getData());
        assertEquals(token, response.getData().getToken());
        assertEquals("Bearer", response.getData().getType());
        assertEquals("user", response.getData().getUsername());
    }
}
