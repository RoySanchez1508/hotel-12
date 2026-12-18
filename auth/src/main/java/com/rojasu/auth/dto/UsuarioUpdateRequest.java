package com.rojasu.auth.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UsuarioUpdateRequest(

        @NotBlank(message = "El username es requerido")
        @Size(min = 5, max = 20)
        @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Username solo admite letras, números, punto, guion y guion bajo")
        String username,

        // Opcional: si no viene (null), se conserva el password actual.
        // Si viene, debe cumplir las mismas reglas que al registrar (§9.A).
        @Size(min = 8, max = 64, message = "La contraseña debe tener entre 8 y 64 caracteres")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "La contraseña debe incluir al menos una letra y un número")
        String password,

        @NotEmpty(message = "Los roles son requeridos")
        Set<String> roles
) {
    public UsuarioUpdateRequest {
        username = username == null ? null : username.trim();
    }
}
