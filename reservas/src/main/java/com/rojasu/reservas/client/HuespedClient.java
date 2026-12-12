package com.rojasu.reservas.client;

import com.rojasu.commons.configuration.FeingClientConfig;
import com.rojasu.commons.dto.HuespedResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "huesped", configuration = FeingClientConfig.class)
public interface HuespedClient {

    @GetMapping("/huespedes/{id}")
    HuespedResponse obtenerPorId(@PathVariable("id") Long id);
}
