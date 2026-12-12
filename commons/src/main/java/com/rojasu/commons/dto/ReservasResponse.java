package com.rojasu.commons.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public record ReservasResponse(

        @Schema(example = "1")
        Long id,

        Long huespedId,

        Long habitacionId,

        LocalDate fechaInicio,

        LocalDate fechaFin,

        @Schema(description = "Estado de la reserva", example = "RESERVADA")
        String estado
) {
}
