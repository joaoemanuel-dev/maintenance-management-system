package com.joao.empresa.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI maintenanceManagementOpenAPI() {

        String securityScheme = "bearerAuth";

        return new OpenAPI()

                .info(
                        new Info()
                                .title("Maintenance Management API")
                                .description(
                                        "API REST para gerenciamento "
                                                + "de empresas, equipamentos, "
                                                + "usuários e manutenções."
                                )
                                .version("2.0.0")
                )

                .addSecurityItem(
                        new SecurityRequirement()
                                .addList(securityScheme)
                )

                .components(
                        new Components()
                                .addSecuritySchemes(

                                        securityScheme,

                                        new SecurityScheme()
                                                .name(securityScheme)
                                                .type(
                                                        SecurityScheme.Type.HTTP
                                                )
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                );
    }
}
