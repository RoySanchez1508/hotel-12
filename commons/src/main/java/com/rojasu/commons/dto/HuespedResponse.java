package com.rojasu.commons.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public record HuespedResponse(

        @Schema(example = "1")
        Long id,

        String nombres,

        String apellidos,

        String dni,

        String correo,

        String telefono,

        LocalDate fechaNacimiento
) {
}
