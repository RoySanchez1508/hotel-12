package com.rojasu.reservas.mapper;

import com.rojasu.commons.dto.ReservasRequest;
import com.rojasu.commons.dto.ReservasResponse;
import com.rojasu.commons.mapper.CommonMapper;
import com.rojasu.reservas.entity.Reservas;
import org.springframework.stereotype.Component;

@Component
public class ReservasMapper implements CommonMapper<ReservasRequest, ReservasResponse, Reservas> {

    @Override
    public Reservas requestAEntidad(ReservasRequest request) {
        return Reservas.builder()
                .huespedId(request.huespedId())
                .habitacionId(request.habitacionId())
                .fechaInicio(request.fechaInicio())
                .fechaFin(request.fechaFin())
                .build();
    }

    @Override
    public ReservasResponse entidadAResponse(Reservas entidad) {
        return new ReservasResponse(
                entidad.getId(),
                entidad.getHuespedId(),
                entidad.getHabitacionId(),
                entidad.getFechaInicio(),
                entidad.getFechaFin(),
                entidad.getEstado()
        );
    }
}
