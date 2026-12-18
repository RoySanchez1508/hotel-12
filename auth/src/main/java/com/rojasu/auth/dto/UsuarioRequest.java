package com.rojasu.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UsuarioRequest(


        @NotBlank(message = "El username es requerido")
        @Size(min = 5, max = 20)
        @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Username solo admite letras, números, punto, guion y guion bajo")
        String username,

        @NotBlank(message = "La contraseña es requerida")
        @Size(min = 8, max = 64)
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "La contraseña debe incluir al menos una letra y un número")
        String password,

        @NotNull(message = "Los roles son requeridos")
        @Size(min = 1, message = "Debe haber al menos 1 rol")
        Set<String> roles
) {
    public UsuarioRequest {
        username = username == null ? null : username.trim();
    }
}
