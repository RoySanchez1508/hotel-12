package com.rojasu.commons.dto.reservas;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

@Schema(description = "Datos para crear o modificar una reserva")
public record ReservasRequest(

        @Schema(description = "Identificador del huésped", example = "1")
        @NotNull(message = "El id del huésped es requerido")
        @Positive(message = "El id del huésped debe ser positivo")
        Long idHuesped,

        @Schema(description = "Identificador de la habitación", example = "5")
        @NotNull(message = "El id de la habitación es requerido")
        @Positive(message = "El id de la habitación debe ser positivo")
        Long idHabitacion,

        @Schema(description = "Fecha de entrada", example = "2026-12-12")
        @NotNull(message = "La fecha de entrada es requerida")
        LocalDate fechaEntrada,

        @Schema(description = "Fecha de salida", example = "2026-12-20")
        @NotNull(message = "La fecha de salida es requerida")
        LocalDate fechaSalida,

        @Schema(description = "Cantidad de personas", example = "2")
        @NotNull(message = "El número de personas es requerido")
        @Min(value = 1, message = "Debe haber al menos una persona")
        Long numeroPersonas
) { }
