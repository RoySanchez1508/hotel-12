package com.rojasu.commons.dto.reservas;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Datos necesarios para reservar una habitación ")
public record ReservasRequest(

        @Schema(description = "Id del huesped", example = "1")
        @NotNull(message = "Id de Huesped requerida ")
        Long idHuesped,

        @Schema(description = "Id de la habitación", example = "5")
        @NotNull(message = "Id de habitación requerida")
        Long idHabitacion,

        @Schema(description = "Fecha de Ingreso", example = "12/12/26")
        @NotBlank(message = "La fecha de ingreso es requerida")
        LocalDateTime fechaIngreso,

        @Schema(description = "Fecha de Salida", example = "20/12/26")
        @NotBlank(message = "La fecha de salida es necesaria")
        LocalDateTime fechaSalida,

        @Schema(description = "Numero de personas ",example = "4")
        @NotNull(message = "El numero de personas es requerido")
        @Min(value = 1,message = "Debe haber mínimo una persona")
        Long numeroPersonas

) {
}
