package cn.edu.swu.rbac.security.jwt;


import cn.edu.swu.rbac.config.JwtConfig;
import jakarta.servlet.FilterChain;
import jakarta.servlet.Servlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtConfig jwtConfig;
    private final JwtTokenProvider jwtTokenProvider;

    /*
     * 过滤器核心方法
     * 对每个请求只执行一次
     *
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param filterChain 过滤器链
     */
    /*
    浏览器请求
        ↓
    JwtAuthenticationFilter.doFilterInternal()
        ↓
        ├── 提取JWT
        ├── 验证JWT
        ├── 存入SecurityContext
        ↓
    filterChain.doFilter(request, response)  ← 继续往下执行
        ↓
    其他过滤器 → Controller
    */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)throws ServletException, IOException {
        try {
            //1.从http头部提取JWT令牌
            String jwt = extractJwtFromRequest(request);
            //2.验证jwt令牌并获取认证消息
            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)){
                //解析令牌并获取认证消息
                Authentication authentication = jwtTokenProvider.getAuthentication(jwt);
                //将认证消息设置到SecurityContext
                // 后续的请求处理可以通过SecurityContextHolder获取当前用户信息
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

        }catch (Exception e){
            // 记录异常但不阻止请求继续处理
            // 认证失败时，请求仍会继续，但无法访问受保护资源
            log.error("Cannot set user authentication: {}", e.getMessage());

        }
        //3.继续执行过滤器链
        // 即使认证失败，请求仍会继续到达目标资源
        // Spring Security会根据SecurityContext中的认证信息决定是否允许访问
        filterChain.doFilter(request, response);
    }

    private String extractJwtFromRequest(HttpServletRequest request){
        //从配置的请求头获取值
        String bearerToken = request.getHeader(jwtConfig.getHeader());
        //检查令牌是否存在且是否符合bearer格式
        if(StringUtils.hasText(bearerToken)
                && bearerToken.startsWith(jwtConfig.getPrefix() + " ")){
            //提取bearer令牌不分
            return bearerToken.substring(jwtConfig.getPrefix().length() + 1);
        }
        return null;
    }
}
