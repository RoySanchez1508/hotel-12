package com.rojasu.gateway.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class GatewaySecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {

        // Mismo contrato de roles que emite el Authorization Server:
        // claim "roles" con valores ya prefijados (ROLE_ADMIN / ROLE_USER).
        JwtGrantedAuthoritiesConverter grantedAuthorities = new JwtGrantedAuthoritiesConverter();
        grantedAuthorities.setAuthoritiesClaimName("roles");
        grantedAuthorities.setAuthorityPrefix("");

        ReactiveJwtAuthenticationConverter jwtConverter = new ReactiveJwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(
                jwt -> reactor.core.publisher.Flux.fromIterable(grantedAuthorities.convert(jwt)));

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                // CORS: Angular en desarrollo (4200). Igual que el gateway de Citas_Medicas.
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration corsConfiguration = new CorsConfiguration();
                    corsConfiguration.setAllowedOrigins(List.of("http://localhost:4200"));
                    corsConfiguration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                    corsConfiguration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
                    corsConfiguration.setAllowCredentials(true);
                    return corsConfiguration;
                }))
                .authorizeExchange(exchanges -> exchanges
                        // Login: unico acceso anonimo (el user se autentica contra auth)
                        .pathMatchers(HttpMethod.POST, "/api/login").permitAll()

                        // Documentacion (Swagger) sin token: no expone datos, solo contratos
                        .pathMatchers("/api/huespedes/swagger-ui/**", "/api/huespedes/v3/api-docs/**",
                                "/api/huespedes/swagger-ui.html",
                                "/api/habitaciones/swagger-ui/**", "/api/habitaciones/v3/api-docs/**",
                                "/api/habitaciones/swagger-ui.html",
                                "/api/reservas/swagger-ui/**", "/api/reservas/v3/api-docs/**",
                                "/api/reservas/swagger-ui.html").permitAll()

                        // Endpoints internos entre microservicios: NUNCA desde el frontend
                        .pathMatchers("/api/huespedes/id-huesped/**",
                                "/api/habitaciones/id-habitacion/**",
                                "/api/habitaciones/*/estado-reserva/**",
                                "/api/habitacion/id-habitacion/**",
                                "/api/habitacion/*/estado-reserva/**",
                                "/api/reservas/huesped/**",
                                "/api/reservas/habitacion/**").denyAll()

                        // Reportes: exclusivos de ADMIN (§11)
                        .pathMatchers("/api/reservas/reportes/**").hasRole("ADMIN")

                        // /api/usuarios: gestion de usuarios, solo ADMIN
                        .pathMatchers("/api/usuarios/**").hasRole("ADMIN")

                        // Habitaciones: consultas USER/ADMIN, escrituras solo ADMIN (ruta oficial plural)
                        .pathMatchers(HttpMethod.GET, "/api/habitaciones/**").authenticated()
                        .pathMatchers("/api/habitaciones/**").hasRole("ADMIN")

                        // huesped: borrar solo ADMIN
                        .pathMatchers(HttpMethod.DELETE, "/api/huespedes/**").hasRole("ADMIN")

                        // reservas: borrar solo ADMIN
                        .pathMatchers(HttpMethod.DELETE, "/api/reservas/**").hasRole("ADMIN")

                        // El resto de la API: cualquier usuario autenticado
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter)))
                .build();
    }
}
