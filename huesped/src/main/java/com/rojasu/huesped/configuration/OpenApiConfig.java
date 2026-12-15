package com.rojasu.huesped.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI huespedOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API de Huéspedes")
                .description("Microservicio de gestión de huéspedes del hotel"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8090/api/huespedes")
                                .description("Servidor de API Gateway"),
                        new Server()
                                .url("http://localhost:8082")
                                .description("Servidor de localhost")
                ));
    }
}
