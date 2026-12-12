package com.rojasu.commons.dto.habitacion;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos de la habitacion")
public record HabitacionRequest(

        @Schema(description = "Número de la  habitación", example = "211")
        @NotNull(message = "El numero de la habitacion es requerido")
        @Min(value = 1, message = "El numero minimo de la habitacion es de 1 ")
        Long numeroHabitacion,

        @Schema(description = "Tipo de habitación", example = "Suite")
        @NotBlank(message = "El tipo de habitación es requerida")
        @Size(min = 3, max = 20, message = "El tipo de habitación debe tener máximo 20 caracteres")
        String tipoDeHabitacion,

        @Schema(description = "Precio de la habitación", example = "800")
        @NotNull(message = "El precio de la habitacion es requerido")
        @Min(value = 1, message = "El precio minimo de la habitació debe ser 1 ")
        Long precioHabitacion,

        @Schema(description = "Capacidad de la habitación", example = "4")
        @NotNull(message = "La capacidad de la habitación es requerida")
        @Min(value = 1,message = "La capacidad debe ser minimo de 1 persona")
        Long capacidadHabitacion,



) {
}
