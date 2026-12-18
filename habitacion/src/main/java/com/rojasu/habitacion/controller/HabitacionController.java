package com.rojasu.habitacion.controller;

import com.rojasu.commons.controller.CrudController;
import com.rojasu.commons.docs.ProblemaDoc;
import com.rojasu.commons.dto.habitacion.HabitacionRequest;
import com.rojasu.commons.dto.habitacion.HabitacionResponse;
import com.rojasu.habitacion.service.HabitacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/habitacion")
@Validated
@Tag(name = "API Habitaciones", description = "Operaciones de gestion y estado de habitaciones")
public class HabitacionController extends CrudController<HabitacionRequest, HabitacionResponse, HabitacionService> {

    public HabitacionController(HabitacionService service) {
        super(service);
    }

    @GetMapping("/id-habitacion/{id}")
    @Operation(summary = "Obtener habitacion por id sin filtrar estadoRegistro (uso interno entre microservicios)")
    @ApiResponse(responseCode = "200", description = "Habitacion encontrada")
    @ApiResponse(responseCode = "404", description = "La habitacion no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<HabitacionResponse> obtenerPorIdInterno(
            @Parameter(description = "Id de la habitacion", example = "1")
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id
    ) {
        return ResponseEntity.ok(service.obtenerPorIdInterno(id));
    }

    @PatchMapping("/{id}/estado/{idEstado}")
    @Operation(summary = "Cambiar manualmente el estado de una habitacion (transiciones permitidas)")
    @ApiResponse(responseCode = "200", description = "Estado actualizado")
    @ApiResponse(responseCode = "400", description = "idEstado fuera del catalogo 1-4",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "404", description = "La habitacion no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "Transicion de estado no permitida",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<HabitacionResponse> cambiarEstado(
            @Parameter(description = "Id de la habitacion", example = "1")
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id,

            @Parameter(description = "Codigo de estado: 1=DISPONIBLE, 2=OCUPADA, 3=LIMPIEZA, 4=MANTENIMIENTO", example = "3")
            @PathVariable Integer idEstado
    ) {
        return ResponseEntity.ok(service.cambiarEstado(id, idEstado));
    }

    // Un solo mapping con ambos metodos: anotar @PatchMapping + @PostMapping en el mismo
    // metodo NO registra los dos (Spring solo fusiona uno) y POST respondia 405.
    @RequestMapping(value = "/{id}/estado-reserva/{idEstado}",
            method = {RequestMethod.POST, RequestMethod.PATCH})
    @Operation(summary = "Cambio automatico de estado provocado por una reserva (uso interno entre microservicios)")
    @ApiResponse(responseCode = "200", description = "Estado actualizado")
    @ApiResponse(responseCode = "400", description = "idEstado fuera del catalogo 1-4",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "404", description = "La habitacion no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "Transicion de estado no permitida",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<HabitacionResponse> cambiarEstadoReserva(
            @Parameter(description = "Id de la habitacion", example = "1")
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id,

            @Parameter(description = "Codigo de estado: 1=DISPONIBLE, 2=OCUPADA, 3=LIMPIEZA, 4=MANTENIMIENTO", example = "2")
            @PathVariable Integer idEstado
    ) {
        return ResponseEntity.ok(service.cambiarEstadoReserva(id, idEstado));
    }
}
