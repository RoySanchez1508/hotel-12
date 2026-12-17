package com.rojasu.reservas.client;

import com.rojasu.commons.dto.habitacion.HabitacionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "habitacion")
public interface HabitacionClient {
    @GetMapping("/habitacion/id-habitacion/{id}")
    HabitacionResponse obtenerHabitacionSinFiltrarEstado(@PathVariable("id") Long id);

    // POST (no PATCH) a proposito: el cliente por defecto de Feign (HttpURLConnection)
    // rechaza el metodo PATCH. El endpoint interno acepta ambos verbos.
    @PostMapping("/habitacion/{id}/estado-reserva/{idEstado}")
    HabitacionResponse cambiarEstado(@PathVariable("id") Long id,
                                     @PathVariable("idEstado") Long idEstado);
}
