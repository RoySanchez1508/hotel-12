package com.rojasu.habitacion.mapper;

import com.rojasu.commons.dto.habitacion.HabitacionRequest;
import com.rojasu.commons.dto.habitacion.HabitacionResponse;
import com.rojasu.commons.enums.TipoHabitacion;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.mapper.CommonMapper;
import com.rojasu.habitacion.entity.Habitacion;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;

@Component
public class HabitacionMapper implements CommonMapper<HabitacionRequest, HabitacionResponse, Habitacion> {

    @Override
    public Habitacion requestAEntidad(HabitacionRequest request) {
        return Habitacion.builder()
                .numero(request.numeroHabitacion().intValue())
                .tipoHabitacion(parseTipo(request.tipoDeHabitacion()))
                .precio(BigDecimal.valueOf(request.precioHabitacion()))
                .capacidad(request.capacidadHabitacion().intValue())
                .build();
    }

    @Override
    public HabitacionResponse entidadAResponse(Habitacion entidad) {
        return new HabitacionResponse(
                entidad.getId(),
                entidad.getNumero().longValue(),
                entidad.getTipoHabitacion().name(),
                entidad.getPrecio().longValue(),
                entidad.getCapacidad().longValue(),
                entidad.getEstadoHabitacion().name(),
                entidad.getEstadoRegistro().name()
        );
    }

    public TipoHabitacion parseTipo(String tipo) {
        try {
            return TipoHabitacion.valueOf(tipo.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new DatoInvalidoException("Tipo de habitacion no valido: " + tipo);
        }
    }
}
