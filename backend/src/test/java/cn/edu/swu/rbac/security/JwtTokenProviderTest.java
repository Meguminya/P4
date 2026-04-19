package cn.edu.swu.rbac.security;


import cn.edu.swu.rbac.config.JwtConfig;
import cn.edu.swu.rbac.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        JwtConfig jwtConfig = new JwtConfig();
        jwtConfig.setSecret("404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        jwtConfig.setExpiration(86400000L); // 24小时
        jwtConfig.setHeader("Authorization");
        jwtConfig.setPrefix("Bearer");
        
        jwtTokenProvider = new JwtTokenProvider(jwtConfig);
        jwtTokenProvider.init();
    }

    private Authentication createMockAuthentication() {
        UserDetails userDetails = new User(
                "admin",
                "password",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }

    @Test
    void testGenerateToken() {
        // Given
        Authentication authentication = createMockAuthentication();

        // When
        String token = jwtTokenProvider.generateToken(authentication);

        // Then
        assertNotNull(token);
        assertEquals(3, token.split("\\.").length); // JWT由3部分组成
    }

    @Test
    void testGenerateToken_WithDifferentUsers() {
        // Given
        Authentication auth1 = createMockAuthentication();
        UserDetails userDetails2 = new User(
                "user1",
                "password",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );
        Authentication auth2 = new UsernamePasswordAuthenticationToken(
                userDetails2, null, userDetails2.getAuthorities()
        );

        // When
        String token1 = jwtTokenProvider.generateToken(auth1);
        String token2 = jwtTokenProvider.generateToken(auth2);

        // Then
        assertNotNull(token1);
        assertNotNull(token2);
        assertNotEquals(token1, token2); // 不同用户应生成不同token
    }

    @Test
    void testValidateToken_ValidToken_Success() {
        // Given
        Authentication authentication = createMockAuthentication();
        String token = jwtTokenProvider.generateToken(authentication);

        // When
        boolean isValid = jwtTokenProvider.validateToken(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    void testValidateToken_InvalidToken_Failure() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        boolean isValid = jwtTokenProvider.validateToken(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testValidateToken_ExpiredToken_Failure() {
        // Given - 创建一个过期的token
        JwtConfig expiredConfig = new JwtConfig();
        expiredConfig.setSecret("404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        expiredConfig.setExpiration(-1000L); // 负数表示已过期
        expiredConfig.setHeader("Authorization");
        expiredConfig.setPrefix("Bearer");

        JwtTokenProvider expiredProvider = new JwtTokenProvider(expiredConfig);
        expiredProvider.init();

        Authentication authentication = createMockAuthentication();
        String token = expiredProvider.generateToken(authentication);

        // When
        boolean isValid = expiredProvider.validateToken(token);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testValidateToken_TamperedToken_Failure() {
        // Given
        Authentication authentication = createMockAuthentication();
        String token = jwtTokenProvider.generateToken(authentication);
        String tamperedToken = token.substring(0, token.length() - 5) + "xxxxx";

        // When
        boolean isValid = jwtTokenProvider.validateToken(tamperedToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testGetAuthentication_FromValidToken() {
        // Given
        Authentication originalAuth = createMockAuthentication();
        String token = jwtTokenProvider.generateToken(originalAuth);

        // When
        Authentication resultAuth = jwtTokenProvider.getAuthentication(token);

        // Then
        assertNotNull(resultAuth);
        assertEquals("admin", resultAuth.getName());
        assertTrue(resultAuth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void testGetUsername_FromToken() {
        // Given
        Authentication authentication = createMockAuthentication();
        String token = jwtTokenProvider.generateToken(authentication);

        // When
        String username = jwtTokenProvider.getUsernameFromToken(token);

        // Then
        assertEquals("admin", username);
    }
}