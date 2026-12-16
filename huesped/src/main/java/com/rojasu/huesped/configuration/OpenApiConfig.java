package com.rojasu.huesped.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    private final String schemaName = "bearerAuth";

    @Bean
    public OpenAPI huespedOpenAPI() {
        return new OpenAPI().info(new Info()
                        .title("API de Huéspedes")
                        .version("1.0.0")
                        .description("Microservicio de gestión de huéspedes del hotel"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8090/api/huespedes")
                                .description("Servidor de API Gateway"),
                        new Server()
                                .url("http://localhost:8082")
                                .description("Servidor de localhost")
                ))
                .components(new Components().addSecuritySchemes(schemaName,
                        new SecurityScheme()
                                .name(schemaName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                )).addSecurityItem(new SecurityRequirement().addList(schemaName));
    }
}
