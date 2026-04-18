package cn.edu.swu.rbac.api.auth.service;

import cn.edu.swu.rbac.api.auth.dto.request.UserLoginRequest;
import cn.edu.swu.rbac.api.auth.dto.request.UserRegisterRequest;
import cn.edu.swu.rbac.mapper.RoleMapper;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.mapper.UserRoleMapper;
import cn.edu.swu.rbac.model.Role;
import cn.edu.swu.rbac.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import cn.edu.swu.rbac.security.jwt.JwtTokenProvider;

import java.util.HashSet;

@Slf4j//日志依赖
@Service//告诉SpringBoot这是业务逻辑类
@RequiredArgsConstructor//给final字段生成构造方法
public class AuthServiceImpl implements AuthService {

    private final RoleMapper roleMapper;
    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public Long register(UserRegisterRequest registerRequest){
        log.info("User registration attempt",registerRequest.getUsername());

        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())){
            throw new IllegalArgumentException("两次密码不一致");
        }

        //检测用户名是否存在
        User existingUser = userMapper.selectByUsername(registerRequest.getUsername());
        if (existingUser != null){
            throw new IllegalArgumentException("用户名已存在");
        }

        //检测邮箱是否被注册
        existingUser = userMapper.selectByEmail(registerRequest.getEmail());
        if (existingUser != null){
            throw new IllegalArgumentException("邮箱已存在");
        }
        //创建新用户并插入提示插入数据库
        User user = User.builder()
                .username(registerRequest.getUsername())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .email(registerRequest.getEmail())
                .enabled(true)
                .roles(new HashSet<>())//hashset可以自动去重
                .build();

        userMapper.insert(user);
        log.info("User created with ID:",user.getId());

        //创建默认角色
        Role defaultRole = roleMapper.selectByName("ROLE_USER");
        if (defaultRole == null){
            throw new IllegalArgumentException("默认角色ROLE_USER不存在");
        }

        //关联角色与用户
        userRoleMapper.insert(user.getId(), defaultRole.getId());
        log.info("Default role ROLE_USER assign to", user.getUsername());

        return user.getId();
    }

    @Override
    public String login(UserLoginRequest loginRequest){
        log.info("User login attempt{}", loginRequest.getUsername());

        //1.创建认证token
        Authentication authenticationToken = new UsernamePasswordAuthenticationToken(
                loginRequest.getUsername(),
                loginRequest.getPassword()
        );

        //2.使用authenticationManager进行认证
        // - 验证用户名是否存在
        // - 验证密码是否正确
        // - 加载用户的权限信息
        // - 认证失败会抛出BadCredentialsException
        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        //3.将认证信息设置到SecurityContextHolder中
        // 这样后续的代码就可以访问当前用户的认证信息
        SecurityContextHolder.getContext().setAuthentication(authentication);

        //4.生成并返回jwtToken
        return jwtTokenProvider.generateToken(authentication);
    }


}
