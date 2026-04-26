package cn.edu.swu.rbac.config;


import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfig {
    @Bean
    public OpenAPI customOpenAPI(){
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        //api基本信息
                        .title("健无忧-系统")
                        .description("基于SpringBoot的角色控制系统")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Megumin")
                                .url("http://116.62.139.106:8081/")
                                .email("15225981707@163.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .addSecurityItem(new SecurityRequirement()
                        .addList(securitySchemeName))
                .components(new Components()

                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("输入JWT Token,无需添加bearer前缀"))

                )
                .components(new Components()
                        // 添加全局参数
                        .addParameters("Authorization",
                                new Parameter()

                                        .name("Authorization")
                                        .description("JWT token")
                                        .required(false)
                                        .schema(new Schema().type("string"))
                        )
                );

    }
}
