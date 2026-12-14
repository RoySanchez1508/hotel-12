package com.rojasu.huesped.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "reservas")
public interface ReservasClient {

    @GetMapping("/huesped/{idHuesped}/reservas-activas")
    boolean huespedTieneReservasActivas(@PathVariable("idHuesped") Long idHuesped);
}
