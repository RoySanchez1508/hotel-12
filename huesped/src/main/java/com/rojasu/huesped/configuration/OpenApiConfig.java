package com.rojasu.huesped.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI huespedOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API de Huéspedes")
                .description("Microservicio de gestión de huéspedes del hotel")
                .version("1.0.0")
                .contact(new Contact().name("rojasu")));
    }
}
