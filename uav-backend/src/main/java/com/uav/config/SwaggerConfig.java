package com.uav.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/*这段代码配置了Swagger/OpenAPI文档。它定义了API基本信息（标题、描述、版本），配置JWT认证支持，并将接口分为"用户认证模块"和"无人机管理模块"两个分组。访问
/swagger-ui.html即可查看交互式API文档，方便前端开发和接口测试。*/
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("无人机信息管理系统 API")
                        .description("基于 Spring Boot 3 + JWT 的无人机信息管理系统接口文档")
                        .version("1.0.0")
                        .contact(new Contact().name("UAV Team").email("admin@uav.com")))
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("BearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("请输入 JWT Token")));
    }

    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("用户认证模块")
                .pathsToMatch("/auth/**")
                .build();
    }

    @Bean
    public GroupedOpenApi uavApi() {
        return GroupedOpenApi.builder()
                .group("无人机管理模块")
                .pathsToMatch("/uav/**")
                .build();
    }
}
