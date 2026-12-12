package com.rojasu.habitacion.service;

import com.rojasu.commons.dto.habitacion.HabitacionRequest;
import com.rojasu.commons.dto.habitacion.HabitacionResponse;
import com.rojasu.commons.service.CrudService;

public interface HabitacionService extends CrudService<HabitacionRequest, HabitacionResponse> {

    // Endpoint interno: devuelve la habitacion sin importar su estadoRegistro
    HabitacionResponse obtenerPorIdInterno(Long id);

    // Cambio manual de estado con la matriz de transiciones (catalogo 1-4)
    HabitacionResponse cambiarEstado(Long id, Integer idEstado);
}
