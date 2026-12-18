package com.rojasu.reservas.mapper;

import com.rojasu.commons.dto.habitacion.HabitacionResponse;
import com.rojasu.commons.dto.huesped.HuespedResponse;
import com.rojasu.commons.dto.reservas.ReservasRequest;
import com.rojasu.commons.dto.reservas.ReservasResponse;
import com.rojasu.reservas.entity.Reserva;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ReservaMapper {

    public Reserva requestAEntidad(ReservasRequest request, BigDecimal precioNoche) {
        return Reserva.crear(
                request.idHuesped(),
                request.idHabitacion(),
                request.fechaEntrada(),
                request.fechaSalida(),
                request.numeroPersonas(),
                precioNoche);
    }

    public ReservasResponse entidadAResponse(Reserva reserva,
                                              HuespedResponse huesped,
                                              HabitacionResponse habitacion) {
        return new ReservasResponse(
                reserva.getId(),
                reserva.getIdHuesped(),
                reserva.getIdHabitacion(),
                String.join(" ", huesped.nombre(), huesped.apellidoPaterno(), huesped.apellidoMaterno()),
                huesped.email(),
                habitacion.numeroHabitacion(),
                habitacion.tipoDeHabitacion(),
                reserva.getFechaEntrada(),
                reserva.getFechaSalida(),
                reserva.getNumeroPersonas(),
                reserva.getPrecioNoche(),
                reserva.getPrecioTotal(),
                reserva.getEstadoReserva().name(),
                reserva.getEstadoRegistro().name());
    }
}
