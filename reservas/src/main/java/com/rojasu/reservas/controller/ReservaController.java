package com.rojasu.reservas.controller;

import com.rojasu.commons.controller.CrudController;
import com.rojasu.commons.docs.ProblemaDoc;
import com.rojasu.commons.dto.reservas.ReservasRequest;
import com.rojasu.commons.dto.reservas.ReservasResponse;
import com.rojasu.reservas.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@Validated
@Tag(name = "API Reservas", description = "Operaciones y reportes de reservas")
public class ReservaController extends CrudController<ReservasRequest, ReservasResponse, ReservaService> {

    public ReservaController(ReservaService service) {
        super(service);
    }

    @PatchMapping("/{idReserva}/estado/{idEstado}")
    @Operation(summary = "Cambiar el estado de una reserva")
    @ApiResponse(responseCode = "204", description = "Estado actualizado")
    @ApiResponse(responseCode = "400", description = "Código de estado inválido",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "404", description = "Reserva no encontrada",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "Transición de estado no permitida",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<Void> actualizarEstado(
            @PathVariable @Positive(message = "El id de la reserva debe ser positivo") Long idReserva,
            @PathVariable @Positive(message = "El id del estado debe ser positivo") Long idEstado) {
        service.actualizarEstado(idReserva, idEstado);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/huesped/{idHuesped}/reservas-activas")
    @Operation(summary = "Verificar reservas CONFIRMADAS o EN_CURSO de un huésped")
    public ResponseEntity<Boolean> huespedTieneReservasActivas(
            @PathVariable @Positive(message = "El id del huésped debe ser positivo") Long idHuesped) {
        return ResponseEntity.ok(service.huespedTieneReservasActivas(idHuesped));
    }

    @GetMapping("/habitacion/{idHabitacion}/reservas-sobre-capacidad/{capacidad}")
    @Operation(summary = "Verificar reservas vigentes que exceden una capacidad propuesta")
    public ResponseEntity<Boolean> existeReservaSobreCapacidad(
            @PathVariable @Positive(message = "El id de la habitación debe ser positivo") Long idHabitacion,
            @PathVariable @Positive(message = "La capacidad debe ser positiva") Long capacidad) {
        return ResponseEntity.ok(service.existeReservaSobreCapacidad(idHabitacion, capacidad));
    }

    @GetMapping("/reportes/historico")
    @Operation(summary = "Consultar todas las reservas, incluidas canceladas y eliminadas")
    public ResponseEntity<List<ReservasResponse>> historico() {
        return ResponseEntity.ok(service.historico());
    }

    @GetMapping("/reportes/por-estado")
    @Operation(summary = "Consultar reservas agrupadas por estado")
    public ResponseEntity<Map<String, List<ReservasResponse>>> listarPorEstado() {
        return ResponseEntity.ok(service.listarPorEstado());
    }
}
