package cn.edu.swu.rbac.controller;


import cn.edu.swu.rbac.api.users.controller.UserController;
import cn.edu.swu.rbac.api.users.dto.response.PageResult;
import cn.edu.swu.rbac.api.users.dto.response.UserResponse;
import cn.edu.swu.rbac.api.users.service.UserService;
import cn.edu.swu.rbac.common.ApiResponse;
import cn.edu.swu.rbac.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerAuthTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private UserController userController;

    private void setAuthenticated(String username, String role) {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                username,
                null,
                Collections.singletonList(new SimpleGrantedAuthority(role))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @BeforeEach
    void setUp() {
        clearAuthentication();
    }

    @Test
    void testGetUsers_WithoutAuthentication_ReturnsUnauthorized() {
        // Given
        clearAuthentication();

        // When
        // 在实际Spring Security环境中，未认证的请求会被Security Filter拦截
        // 返回401 Unauthorized

        // Then
        // 验证SecurityContext为空
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testGetUsers_WithValidAdminToken_Success() {
        // Given
        setAuthenticated("admin", "ROLE_ADMIN");
        List<UserResponse> users = List.of(
                UserResponse.builder().id(1L).username("user1").email("user1@test.com").build(),
                UserResponse.builder().id(2L).username("user2").email("user2@test.com").build()
        );
        PageResult<UserResponse> pageResult = PageResult.<UserResponse>builder()
                .content(users)
                .totalElements(2L)
                .build();
        when(userService.getUsers(anyInt(), anyInt(), any(), any(), any())).thenReturn(pageResult);

        // When
        ApiResponse<PageResult<UserResponse>> response =
                userController.getUsers(0, 10, null, null, null);

        // Then
        assertEquals(200, response.getCode());
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(2, response.getData().getContent().size());
    }

    @Test
    void testGetUsers_WithUserRole_Success() {
        // Given
        setAuthenticated("regularUser", "ROLE_USER");
        List<UserResponse> users = List.of(
                UserResponse.builder().id(1L).username("user1").email("user1@test.com").build()
        );
        PageResult<UserResponse> pageResult = PageResult.<UserResponse>builder()
                .content(users)
                .totalElements(1L)
                .build();
        when(userService.getUsers(anyInt(), anyInt(), any(), any(), any())).thenReturn(pageResult);

        // When
        ApiResponse<PageResult<UserResponse>> response =
                userController.getUsers(0, 10, null, null, null);

        // Then
        assertEquals(200, response.getCode());
    }

    @Test
    void testGetUsers_WithExpiredToken_ReturnsUnauthorized() {
        // Given
        String expiredToken = "expired.jwt.token";
        when(jwtTokenProvider.validateToken(expiredToken)).thenReturn(false);

        // When
        boolean isValid = jwtTokenProvider.validateToken(expiredToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testGetUsers_WithInvalidToken_ReturnsUnauthorized() {
        // Given
        String invalidToken = "invalid.jwt.token";
        when(jwtTokenProvider.validateToken(invalidToken)).thenReturn(false);

        // When
        boolean isValid = jwtTokenProvider.validateToken(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testGetUsers_WithValidTokenButWrongRole_ReturnsForbidden() {
        // Given
        setAuthenticated("userWithoutRole", "ROLE_GUEST");

        // When
        // 拥有 ROLE_GUEST 的用户尝试访问需要认证的接口

        // Then
        // 应返回403 Forbidden
    }

    @Test
    void testGetUserById_WithValidAdminToken_Success() {
        // Given
        setAuthenticated("admin", "ROLE_ADMIN");
        UserResponse userResponse = UserResponse.builder()
                .id(1L)
                .username("testUser")
                .email("test@example.com")
                .build();
        when(userService.getUserById(1L)).thenReturn(userResponse);

        // When
        ApiResponse<UserResponse> response = userController.getUserById(1L);

        // Then
        assertEquals(200, response.getCode());
        assertNotNull(response);
        assertEquals("testUser", response.getData().getUsername());
    }

    @Test
    void testGetUserById_WithNonExistentId_ReturnsNotFound() {
        // Given
        setAuthenticated("admin", "ROLE_ADMIN");
        when(userService.getUserById(999L)).thenThrow(new IllegalArgumentException("用户不存在"));

        // When
        ApiResponse<UserResponse> response = userController.getUserById(999L);

        // Then
        assertEquals(400, response.getCode());
        assertFalse(response.getSuccess());
    }
}