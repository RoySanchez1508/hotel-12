package com.rojasu.habitacion.service;

import com.rojasu.commons.dto.habitacion.HabitacionRequest;
import com.rojasu.commons.dto.habitacion.HabitacionResponse;
import com.rojasu.commons.service.CrudService;

public interface HabitacionService extends CrudService<HabitacionRequest, HabitacionResponse> {

    // Uso interno entre microservicios: devuelve la habitacion sin filtrar estadoRegistro
    HabitacionResponse obtenerPorIdInterno(Long id);

    // PATCH manual (ADMIN) con la matriz de transiciones del prompt (catalogo 1-4)
    HabitacionResponse cambiarEstado(Long id, Integer idEstado);

    // Cambio automatico provocado por Reservas (crear/check-out/cancelar/compensar), sin matriz manual
    HabitacionResponse cambiarEstadoReserva(Long id, Integer idEstado);
}
