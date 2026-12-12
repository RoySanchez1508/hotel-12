package com.rojasu.reservas.controller;

import com.rojasu.commons.controller.CrudController;
import com.rojasu.commons.dto.ReservasRequest;
import com.rojasu.commons.dto.ReservasResponse;
import com.rojasu.reservas.service.ReservasService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reservas")
@Tag(name = "Reservas", description = "Gestión de reservas del hotel")
public class ReservasController extends CrudController<ReservasRequest, ReservasResponse, ReservasService> {

    public ReservasController(ReservasService service) {
        super(service);
    }
}
