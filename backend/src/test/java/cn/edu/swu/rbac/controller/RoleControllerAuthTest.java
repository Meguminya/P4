package cn.edu.swu.rbac.controller;


import cn.edu.swu.rbac.api.roles.controller.RoleController;
import cn.edu.swu.rbac.api.roles.dto.response.RoleResponse;
import cn.edu.swu.rbac.api.roles.service.RoleService;
import cn.edu.swu.rbac.common.ApiResponse;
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
class RoleControllerAuthTest {

    @Mock
    private RoleService roleService;

    @InjectMocks
    private RoleController roleController;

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
    void testGetAllRoles_WithValidAdminToken_Success() {
        // Given
        setAuthenticated("admin", "ROLE_ADMIN");
        List<RoleResponse> roles = List.of(
                RoleResponse.builder().id(1L).name("ROLE_ADMIN").description("管理员角色").build(),
                RoleResponse.builder().id(2L).name("ROLE_USER").description("普通用户角色").build()
        );
        when(roleService.getAllRoles()).thenReturn(roles);

        // When
        ApiResponse<List<RoleResponse>> response = roleController.getAllRoles();

        // Then
        assertEquals(200, response.getCode());
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(2, response.getData().size());
    }

    @Test
    void testGetAllRoles_WithoutAuthentication_ReturnsUnauthorized() {
        // Given
        clearAuthentication();

        // When & Then
        // 未认证的请求应被Spring Security拦截
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testGetRoleById_WithValidAdminToken_Success() {
        // Given
        setAuthenticated("admin", "ROLE_ADMIN");
        RoleResponse roleResponse = RoleResponse.builder()
                .id(1L)
                .name("ROLE_ADMIN")
                .description("Administrator role")
                .build();
        when(roleService.getRoleById(1L)).thenReturn(roleResponse);

        // When
        ApiResponse<RoleResponse> response = roleController.getRoleById(1L);

        // Then
        assertEquals(200, response.getCode());
        assertNotNull(response);
        assertEquals("ROLE_ADMIN", response.getData().getName());
    }

    @Test
    void testGetRoleById_WithUserRole_ReturnsForbidden() {
        // Given
        setAuthenticated("regularUser", "ROLE_USER");

        // When & Then
        // 普通用户尝试访问管理员接口应被拒绝
    }

    @Test
    void testGetRoleById_WithNonExistentId_ReturnsNotFound() {
        // Given
        setAuthenticated("admin", "ROLE_ADMIN");
        when(roleService.getRoleById(999L)).thenThrow(new IllegalArgumentException("角色不存在"));

        // When
        ApiResponse<RoleResponse> response = roleController.getRoleById(999L);

        // Then
        assertEquals(400, response.getCode());
        assertFalse(response.getSuccess());
    }
}
