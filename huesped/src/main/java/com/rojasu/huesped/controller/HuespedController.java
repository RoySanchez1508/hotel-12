package com.rojasu.huesped.controller;

import com.rojasu.commons.controller.CrudController;
import com.rojasu.commons.dto.HuespedRequest;
import com.rojasu.commons.dto.HuespedResponse;
import com.rojasu.huesped.service.HuespedService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/huespedes")
@Tag(name = "Huespedes", description = "Gestión de huéspedes del hotel")
public class HuespedController extends CrudController<HuespedRequest, HuespedResponse, HuespedService> {

    public HuespedController(HuespedService service) {
        super(service);
    }
}
