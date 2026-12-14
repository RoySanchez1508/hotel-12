package com.rojasu.commons.dto.reservas;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Información de una reserva con sus datos de huésped y habitación")
public record ReservasResponse(

        @Schema(description = "Identificador de la reserva", example = "3")
        Long idReserva,

        @Schema(description = "Identificador del huésped", example = "1")
        Long idHuesped,

        @Schema(description = "Identificador de la habitación", example = "2")
        Long idHabitacion,

        @Schema(description = "Nombre completo del huésped", example = "Alan Martínez Magaña")
        String nombreHuesped,

        @Schema(description = "Correo del huésped", example = "alan@example.com")
        String email,

        @Schema(description = "Número de habitación", example = "211")
        Long numeroHabitacion,

        @Schema(description = "Tipo de habitación", example = "SUITE")
        String tipoDeHabitacion,

        @Schema(description = "Fecha de entrada", example = "2026-12-12")
        LocalDate fechaEntrada,

        @Schema(description = "Fecha de salida", example = "2026-12-20")
        LocalDate fechaSalida,

        @Schema(description = "Cantidad de personas", example = "2")
        Long numeroPersonas,

        @Schema(description = "Precio por noche copiado al crear", example = "800.00")
        BigDecimal precioNoche,

        @Schema(description = "Precio total calculado por el backend", example = "6400.00")
        BigDecimal precioTotal,

        @Schema(description = "Estado de la reserva", example = "CONFIRMADA")
        String estadoReserva,

        @Schema(description = "Estado del registro", example = "ACTIVO")
        String estadoRegistro
) { }
