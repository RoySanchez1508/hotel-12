package com.rojasu.reservas.client;

import com.rojasu.commons.dto.habitacion.HabitacionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "habitacion")
public interface HabitacionClient {
    @GetMapping("/habitacion/id-habitacion/{id}")
    HabitacionResponse obtenerHabitacionSinFiltrarEstado(@PathVariable("id") Long id);

    @PatchMapping("/habitacion/{id}/estado-reserva/{idEstado}")
    HabitacionResponse cambiarEstado(@PathVariable("id") Long id,
                                     @PathVariable("idEstado") Long idEstado);
}
