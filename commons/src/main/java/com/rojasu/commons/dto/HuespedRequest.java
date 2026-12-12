package com.rojasu.commons.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record HuespedRequest(

        @Schema(example = "Carlos")
        @NotBlank(message = "Los nombres son requeridos")
        @Size(min = 2, max = 50, message = "Los nombres deben tener entre 2 y 50 caracteres")
        String nombres,

        @Schema(example = "Rojas Nuñez")
        @NotBlank(message = "Los apellidos son requeridos")
        @Size(min = 2, max = 80, message = "Los apellidos deben tener entre 2 y 80 caracteres")
        String apellidos,

        @Schema(example = "70123456")
        @NotBlank(message = "El DNI es requerido")
        @Pattern(regexp = "^[0-9]{8}$", message = "El DNI debe tener 8 dígitos")
        String dni,

        @Schema(example = "carlos@mail.com")
        @NotBlank(message = "El correo es requerido")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 100, message = "El correo no debe superar los 100 caracteres")
        String correo,

        @Schema(example = "987654321")
        @NotBlank(message = "El teléfono es requerido")
        @Pattern(regexp = "^[0-9]{9}$", message = "El teléfono debe tener 9 dígitos")
        String telefono,

        @Schema(example = "1990-05-20")
        @NotNull(message = "La fecha de nacimiento es requerida")
        LocalDate fechaNacimiento
) {
}
