package cn.edu.swu.rbac.security.jwt;


import cn.edu.swu.rbac.config.JwtConfig;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;



//Jwt 令牌提供者 负责令牌的生成 验证 解析等核心操作
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {
    private final JwtConfig jwtConfig;
    private  SecretKey secretKey;


    //初始化密钥
    //使用@PostConstruct确保在Bean初始化后执行
    @PostConstruct
    public void init(){
        byte[] keyBytes = jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        log.info("Jwt密钥已初始化");
    }

    //生成JwtToken
    public String generateToken(Authentication authentication){
        //提取用户名
        String username = authentication.getName();
        // 提取用户权限列表并转换为字符串列表
        List<String> authorties = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        //计算过期时间
        Date now = new Date();
        Date expriyDate = new Date(now.getTime() + jwtConfig.getExpiration());

        //构建并签名Jwt 使用build方法
        // subject: 用户名
        // authorities: 权限列表（角色和权限）
        // iat: 签发时间
        // exp: 过期时间
        String token = Jwts.builder()
                .subject(username)
                .claim("authorities", authorties)
                .issuedAt(now)
                .expiration(expriyDate)
                .signWith(secretKey)
                .compact();
        //.builder() 创建一个建造者，开始构建 JWT
        // .compact() 压缩并生成最终的 JWT 字符串
        return token;
    }

    //解析Token令牌
/**JWT = Header(头部) . Claims(数据) . Signature(签名)
                        ↑
                    在这里存储
 */
    private Claims parseToken(String token){
        return Jwts.parser()
                .verifyWith(secretKey)      // 1. 设置验证密钥
                .build()                    // 2. 构建解析器
                .parseSignedClaims(token)   // 3. 解析JWT
                .getPayload();              // 4. 获取数据
    }


    //从令牌中获取用户名
    public String getUsernameFromToken(String token){
        Claims claims = parseToken(token);
        return claims.getSubject();
    }


    //从令牌中获取认证消息
    public Authentication getAuthentication(String token) {
        //解析令牌获取声明
        Claims claims = parseToken(token);
        //获取用户名-subject
        String username = getUsernameFromToken(token);
        //获取权限列表-authorities
        @SuppressWarnings("unchecked")
        List<String> authorities = (List<String>) claims.get("authorities", List.class);
        //转换为GrantedAuthorities
        List<SimpleGrantedAuthority> grantedAuthorities = authorities.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        // 构建认证对象
        // principal: 用户名
        // credentials: 密码（为空，因为已验证过）
        // authorities: 权限列表
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                username,
                null,
                grantedAuthorities
        );
        return authentication;
    }

    /**
     * 验证JWT令牌是否有效
     * 检查令牌签名和过期时间
     *
     * @param token JWT令牌字符串
     * @return true-令牌有效，false-令牌无效
     */
    public boolean validateToken(String token){
        try{
            parseToken(token);
            return true;
        }catch (SignatureException e){
            //签名不匹配,可能密钥错误或令牌被篡改
            log.error("Invalid JWT signature :{}",e.getMessage());
        }catch (MalformedJwtException e){
            //令牌格式错误
            log.error("Invalid JWT token: {}", e.getMessage());
        }catch (ExpiredJwtException e){
            //令牌已过期
            log.error("Invalid JWT token: {}", e.getMessage());
        }catch (IllegalArgumentException e){
            //参数不合法或令牌为空
            log.error("JWT claims string is empty: {}",e.getMessage());
        }catch (UnsupportedJwtException e){
            //令牌格式不支持
            log.error("Unsupport JWT token: {}",e.getMessage());
        }
        return false;
    }



}
