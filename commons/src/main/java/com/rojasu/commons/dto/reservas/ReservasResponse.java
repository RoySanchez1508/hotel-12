package com.rojasu.commons.dto.reservas;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Informacion de la reserva")
public record ReservasResponse(

        @Schema(description = "Id de la reserva",example = "3")
        Long idReserva,

        @Schema(description = "Id del huesped",example = "1")
        Long idHuesped,

        @Schema(description = "Id de la habitacion", example = "2")
        Long idHabitacion,

        @Schema(description = "Nombre del huesped", example = "Alan Martinez Magaña")
        String nombreHuesped,

        @Schema(description = "Email del huesped",example = "AlanMartinez@Example.com")
        String email,

        @Schema(description = "Numero de habitación", example = "211")
        Long numeroHabitacion,

        @Schema(description = "Tipo de habitación", example = "Suite")
        String tipoDeHabitacion,

        @Schema(description = "Fecha de Ingreso", example = "12/12/26")
        LocalDateTime fechaIngreso,

        @Schema(description = "Fecha de Salida", example = "20/12/26")
        LocalDateTime fechaSalida,

        @Schema(description = "Numero de Personas",example = "4")
        Long numeroPersonas,

        @Schema(description = "Precio por noche", example = "800")
        Long precioHabitacion,

        @Schema(description = "Precio Total", example = " $6400")
        Long precioTotal,

        @Schema(description = "Estado de la habitacion", example = "Dsiponible")
        String estadoHabitacion,

        @Schema(description = "Estado Registro", example = "Activo")
        String estadoRegistro

) {
}
