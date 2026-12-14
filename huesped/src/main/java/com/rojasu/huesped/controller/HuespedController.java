package com.rojasu.huesped.controller;

import com.rojasu.commons.controller.CrudController;
import com.rojasu.commons.docs.ProblemaDoc;
import com.rojasu.commons.dto.huesped.HuespedRequest;
import com.rojasu.commons.dto.huesped.HuespedResponse;
import com.rojasu.huesped.service.HuespedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@Tag(name = "API Huéspedes", description = "Métodos para la gestión de huéspedes")
public class HuespedController extends CrudController<HuespedRequest, HuespedResponse, HuespedService> {

    public HuespedController(HuespedService service) {
        super(service);
    }

    @GetMapping("/id-huesped/{id}")
    @Operation(summary = "Obtener huésped por id sin importar el estado del registro")
    @ApiResponse(responseCode = "200", description = "Huésped encontrado")
    @ApiResponse(responseCode = "404", description = "El huésped no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<HuespedResponse> obtenerHuespedPorIdSinEstado(
            @PathVariable @Positive(message = "El id debe ser positivo") Long id
    ) {
        return ResponseEntity.ok(service.obtenerHuespedPorIdSinEstado(id));
    }
}
