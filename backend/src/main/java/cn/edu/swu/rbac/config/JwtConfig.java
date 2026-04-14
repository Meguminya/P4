package cn.edu.swu.rbac.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    //jwt密钥 必须为256位
    private String secret;
    //JWT过期时间 设置为30min
    private Long expiration;
    //JWt请求头部 设置为authorization
    private String header;
    //jwt token前缀 设置为bear
    private String prefix;

}
