package com.rojasu.commons.dto.habitacion;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Informacion de una habitacion")
public record HabitacionResponse(

        @Schema(description = "Id de la Habitación", example = "1")
        Long id,

        @Schema(description = "Numero de la habitación",example = "211")
        Long numeroHabitacion,

        @Schema(description = "Tipo de habitación", example = "Suite")
        String tipoDeHabitacion,

        @Schema(description = "Precio de la habitación",example = "800")
        BigDecimal precioHabitacion,

        @Schema(description = "Capacidad de la habitación", example = "4")
        Long capacidadHabitacion,

        @Schema(description = "Estado de la habitación", example = "Disponible")
        String estadoHabitacion,

        @Schema(description = "Estado Registro", example = "Activo")
        String estadoRegistro

) {
}
