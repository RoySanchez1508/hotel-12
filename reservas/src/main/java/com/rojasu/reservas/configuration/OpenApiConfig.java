package com.rojasu.reservas.configuration;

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
    public OpenAPI reservasOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API de Reservas")
                .version("1.0.0")
                .description("Microservicio de gestión de reservas del hotel"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8090/api/reservas")
                                .description("Servidor de API Gateway"),
                        new Server()
                                .url("http://localhost:8083")
                                .description("Servidor de localhost")
                ));
    }
}
