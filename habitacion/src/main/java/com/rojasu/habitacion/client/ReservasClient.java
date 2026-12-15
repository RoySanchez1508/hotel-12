package com.rojasu.habitacion.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "reservas")
public interface ReservasClient {

    @GetMapping("/habitacion/{idHabitacion}/reservas-sobre-capacidad/{capacidad}")
    boolean existeReservaSobreCapacidad(@PathVariable("idHabitacion") Long idHabitacion,
                                        @PathVariable("capacidad") Long capacidad);
}
