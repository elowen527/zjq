package com.example.damai0213zjq.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / Knife4j 接口文档配置。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI digitalBlindBoxOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("数码潮玩盲盒系统 API")
                        .description("数码潮玩盲盒系统（网站）后端接口文档，支持 JWT 调试")
                        .version("1.0.0"))
                .components(new Components().addSecuritySchemes("BearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"));
    }
}
