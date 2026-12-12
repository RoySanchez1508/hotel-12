package com.rojasu.commons.dto.reservas;

import io.swagger.v3.oas.annotations.media.Schema;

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
        String tipoDeHabitacion



) {
}
