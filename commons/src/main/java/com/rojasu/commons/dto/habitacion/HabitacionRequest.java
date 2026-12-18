package com.rojasu.commons.dto.habitacion;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;

@Schema(description = "Datos de la habitacion")
public record HabitacionRequest(

        @Schema(description = "Número de la  habitación", example = "211")
        @NotNull(message = "El numero de la habitacion es requerido")
        @Min(value = 1, message = "El numero minimo de la habitacion es de 1 ")
        Integer numeroHabitacion,

        @Schema(description = "Tipo de habitación", example = "Suite")
        @NotBlank(message = "El tipo de habitación es requerida")
        @Size(min = 3, max = 20, message = "El tipo de habitación debe tener máximo 20 caracteres")
        String tipoDeHabitacion,

        @Schema(description = "Precio de la habitación", example = "800")
        @NotNull(message = "El precio de la habitacion es requerido")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        @Digits(integer = 8, fraction = 2, message = "El precio admite hasta 2 decimales")
        BigDecimal precioHabitacion,

        @Schema(description = "Capacidad de la habitación", example = "4")
        @NotNull(message = "La capacidad de la habitación es requerida")
        @Min(value = 1,message = "La capacidad debe ser minimo de 1 persona")
        Integer capacidadHabitacion
) {
    public HabitacionRequest {
        tipoDeHabitacion = tipoDeHabitacion == null ? null : tipoDeHabitacion.trim();
    }
}
