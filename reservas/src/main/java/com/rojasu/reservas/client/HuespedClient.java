package com.rojasu.reservas.client;

import com.rojasu.commons.dto.huesped.HuespedResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "huesped")
public interface HuespedClient {
    @GetMapping("/id-huesped/{id}")
    HuespedResponse obtenerHuespedSinFiltrarEstado(@PathVariable("id") Long id);
}
