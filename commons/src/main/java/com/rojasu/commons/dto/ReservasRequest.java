package com.rojasu.commons.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record ReservasRequest(

        @Schema(example = "1")
        @NotNull(message = "El huésped es requerido")
        @Positive(message = "El ID del huésped debe ser positivo")
        Long huespedId,

        @Schema(example = "1")
        @NotNull(message = "La habitación es requerida")
        @Positive(message = "El ID de la habitación debe ser positivo")
        Long habitacionId,

        @Schema(example = "2026-12-20")
        @NotNull(message = "La fecha de ingreso es requerida")
        LocalDate fechaInicio,

        @Schema(example = "2026-12-25")
        @NotNull(message = "La fecha de salida es requerida")
        LocalDate fechaFin
) {
}
