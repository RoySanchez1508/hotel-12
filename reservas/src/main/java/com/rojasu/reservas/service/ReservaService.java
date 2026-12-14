package com.rojasu.reservas.service;

import com.rojasu.commons.dto.reservas.ReservasRequest;
import com.rojasu.commons.dto.reservas.ReservasResponse;
import com.rojasu.commons.service.CrudService;

import java.util.List;
import java.util.Map;

public interface ReservaService extends CrudService<ReservasRequest, ReservasResponse> {

    void actualizarEstado(Long idReserva, Long idEstado);

    boolean huespedTieneReservasActivas(Long idHuesped);

    boolean existeReservaSobreCapacidad(Long idHabitacion, Long capacidad);

    List<ReservasResponse> historico();

    Map<String, List<ReservasResponse>> listarPorEstado();
}
