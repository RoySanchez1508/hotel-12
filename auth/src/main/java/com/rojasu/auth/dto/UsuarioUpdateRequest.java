package com.rojasu.auth.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UsuarioUpdateRequest(

        // Opcional: si no viene (null), se conserva el password actual.
        // Si viene, debe cumplir las mismas reglas que al registrar (§9.A).
        @Size(min = 8, max = 20, message = "La contraseña debe tener entre 8 y 20 caracteres")
        String password,

        @NotEmpty(message = "Los roles son requeridos")
        Set<String> roles
) {
}
