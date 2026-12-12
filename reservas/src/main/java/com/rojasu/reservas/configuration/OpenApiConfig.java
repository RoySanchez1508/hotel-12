package com.rojasu.reservas.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI reservasOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API de Reservas")
                .description("Microservicio de gestión de reservas del hotel")
                .version("1.0.0")
                .contact(new Contact().name("rojasu")));
    }
}
