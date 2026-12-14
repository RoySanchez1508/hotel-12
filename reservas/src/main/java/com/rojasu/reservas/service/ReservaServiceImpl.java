package com.rojasu.reservas.service;

import com.rojasu.commons.dto.habitacion.HabitacionResponse;
import com.rojasu.commons.dto.huesped.HuespedResponse;
import com.rojasu.commons.dto.reservas.ReservasRequest;
import com.rojasu.commons.dto.reservas.ReservasResponse;
import com.rojasu.commons.enums.EstadoHabitacion;
import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.enums.EstadoReserva;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.exceptions.RecursoNoEncontradoException;
import com.rojasu.reservas.client.HabitacionClient;
import com.rojasu.reservas.client.HuespedClient;
import com.rojasu.reservas.entity.Reserva;
import com.rojasu.reservas.mapper.ReservaMapper;
import com.rojasu.reservas.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ReservaServiceImpl implements ReservaService {

    private static final Set<EstadoReserva> ESTADOS_RESERVA_VIGENTES =
            EnumSet.of(EstadoReserva.CONFIRMADA, EstadoReserva.EN_CURSO);

    private final ReservaRepository reservaRepository;
    private final ReservaMapper reservaMapper;
    private final HuespedClient huespedClient;
    private final HabitacionClient habitacionClient;

    @Override
    @Transactional(readOnly = true)
    public List<ReservasResponse> listar() {
        log.info("Listando reservas activas");
        return reservaRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(this::crearResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReservasResponse obtenerPorId(Long id) {
        return crearResponse(obtenerReservaActiva(id));
    }

    @Override
    public ReservasResponse registrar(ReservasRequest request) {
        validarRequest(request);
        log.info("Registrando reserva para huésped {} en habitación {}",
                request.idHuesped(), request.idHabitacion());

        HuespedResponse huesped = obtenerHuespedActivo(request.idHuesped());
        HabitacionResponse habitacion = obtenerHabitacionActiva(request.idHabitacion());
        validarHabitacionDisponible(habitacion);
        validarSinReservaVigente(request.idHabitacion());
        validarCapacidad(request.numeroPersonas(), habitacion.capacidadHabitacion());

        habitacionClient.cambiarEstado(request.idHabitacion(), codigoEstado(EstadoHabitacion.OCUPADA));
        try {
            BigDecimal precioNoche = BigDecimal.valueOf(habitacion.precioHabitacion());
            Reserva reserva = reservaMapper.requestAEntidad(request, precioNoche);
            reservaRepository.saveAndFlush(reserva);
            log.info("Reserva {} creada y habitación {} ocupada", reserva.getId(), request.idHabitacion());
            return reservaMapper.entidadAResponse(reserva, huesped, habitacion);
        } catch (RuntimeException errorGuardado) {
            compensarEstadoHabitacion(request.idHabitacion(), EstadoHabitacion.DISPONIBLE, errorGuardado);
            throw errorGuardado;
        }
    }

    @Override
    public ReservasResponse actualizar(ReservasRequest request, Long id) {
        validarRequest(request);
        Reserva reserva = obtenerReservaActiva(id);
        reserva.actualizar(request.idHuesped(), request.idHabitacion(),
                request.fechaEntrada(), request.fechaSalida());
        reservaRepository.saveAndFlush(reserva);
        log.info("Reserva {} actualizada; total recalculado a {}", id, reserva.getPrecioTotal());
        return crearResponse(reserva);
    }

    @Override
    public void eliminar(Long id) {
        Reserva reserva = obtenerReservaActiva(id);
        reserva.eliminar();
        reservaRepository.saveAndFlush(reserva);
        log.info("Reserva {} marcada como eliminada", id);
    }

    @Override
    public void actualizarEstado(Long idReserva, Long idEstado) {
        Reserva reserva = obtenerReservaActiva(idReserva);
        EstadoReserva nuevoEstado = EstadoReserva.obtenerEstadoReserva(idEstado);
        reserva.validarTransicionA(nuevoEstado);

        EstadoHabitacion estadoHabitacionDestino = estadoHabitacionPorTransicion(nuevoEstado);
        if (estadoHabitacionDestino != null) {
            habitacionClient.cambiarEstado(
                    reserva.getIdHabitacion(), codigoEstado(estadoHabitacionDestino));
        }

        try {
            reserva.actualizarEstado(nuevoEstado);
            reservaRepository.saveAndFlush(reserva);
        } catch (RuntimeException errorGuardado) {
            if (estadoHabitacionDestino != null) {
                compensarEstadoHabitacion(reserva.getIdHabitacion(), EstadoHabitacion.OCUPADA,
                        errorGuardado);
            }
            throw errorGuardado;
        }
        log.info("Reserva {} cambió al estado {}", idReserva, nuevoEstado);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean huespedTieneReservasActivas(Long idHuesped) {
        return reservaRepository.existsByIdHuespedAndEstadoRegistroAndEstadoReservaIn(
                idHuesped, EstadoRegistro.ACTIVO, ESTADOS_RESERVA_VIGENTES);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeReservaSobreCapacidad(Long idHabitacion, Long capacidad) {
        return reservaRepository.existsByIdHabitacionAndEstadoRegistroAndEstadoReservaInAndNumeroPersonasGreaterThan(
                idHabitacion, EstadoRegistro.ACTIVO, ESTADOS_RESERVA_VIGENTES, capacidad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservasResponse> historico() {
        return reservaRepository.findAll().stream()
                .map(this::crearResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, List<ReservasResponse>> listarPorEstado() {
        return reservaRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        reserva -> reserva.getEstadoReserva().name(),
                        Collectors.mapping(this::crearResponse, Collectors.toList())));
    }

    private Reserva obtenerReservaActiva(Long id) {
        return reservaRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Reserva activa no encontrada con id: " + id));
    }

    private HuespedResponse obtenerHuespedActivo(Long id) {
        log.info("Validando huésped activo {} mediante Feign", id);
        HuespedResponse huesped = huespedClient.obtenerHuespedSinFiltrarEstado(id);
        if (!EstadoRegistro.ACTIVO.name().equals(huesped.estadoRegistro())) {
            throw new ConflictoException("El huésped está ELIMINADO y no se puede reservar");
        }
        return huesped;
    }

    private HabitacionResponse obtenerHabitacionActiva(Long id) {
        log.info("Validando habitación activa {} mediante Feign", id);
        HabitacionResponse habitacion = habitacionClient.obtenerHabitacionSinFiltrarEstado(id);
        if (!EstadoRegistro.ACTIVO.name().equals(habitacion.estadoRegistro())) {
            throw new ConflictoException("La habitación está ELIMINADA y no se puede reservar");
        }
        return habitacion;
    }

    private void validarHabitacionDisponible(HabitacionResponse habitacion) {
        if (!EstadoRegistro.ACTIVO.name().equals(habitacion.estadoRegistro())) {
            throw new ConflictoException("La habitación no está ACTIVA");
        }
        if (!EstadoHabitacion.DISPONIBLE.name().equals(habitacion.estadoHabitacion())) {
            throw new ConflictoException("La habitación debe estar DISPONIBLE para reservarse");
        }
    }

    private void validarSinReservaVigente(Long idHabitacion) {
        if (reservaRepository.existsByIdHabitacionAndEstadoRegistroAndEstadoReservaIn(
                idHabitacion, EstadoRegistro.ACTIVO, ESTADOS_RESERVA_VIGENTES)) {
            throw new ConflictoException(
                    "La habitación ya tiene una reserva CONFIRMADA o EN_CURSO");
        }
    }

    private void validarCapacidad(Long numeroPersonas, Long capacidad) {
        if (numeroPersonas == null || numeroPersonas < 1) {
            throw new DatoInvalidoException("El número de personas debe estar entre 1 y la capacidad");
        }
        if (capacidad == null || numeroPersonas > capacidad) {
            throw new ConflictoException(
                    "El número de personas excede la capacidad de la habitación");
        }
    }

    private EstadoHabitacion estadoHabitacionPorTransicion(EstadoReserva nuevoEstado) {
        return switch (nuevoEstado) {
            case FINALIZADA -> EstadoHabitacion.LIMPIEZA;
            case CANCELADA -> EstadoHabitacion.DISPONIBLE;
            case CONFIRMADA, EN_CURSO -> null;
        };
    }

    private Long codigoEstado(EstadoHabitacion estado) {
        return switch (estado) {
            case DISPONIBLE -> 1L;
            case OCUPADA -> 2L;
            case LIMPIEZA -> 3L;
            case MANTENIMIENTO -> 4L;
        };
    }

    private void compensarEstadoHabitacion(Long idHabitacion, EstadoHabitacion estadoAnterior,
                                            RuntimeException errorOriginal) {
        try {
            habitacionClient.cambiarEstado(idHabitacion, codigoEstado(estadoAnterior));
            log.info("Compensación aplicada: habitación {} vuelve a {}", idHabitacion, estadoAnterior);
        } catch (RuntimeException errorCompensacion) {
            errorOriginal.addSuppressed(errorCompensacion);
            log.error("No se pudo compensar el estado de la habitación {}", idHabitacion,
                    errorCompensacion);
        }
    }

    private ReservasResponse crearResponse(Reserva reserva) {
        HuespedResponse huesped = huespedClient.obtenerHuespedSinFiltrarEstado(reserva.getIdHuesped());
        HabitacionResponse habitacion = habitacionClient.obtenerHabitacionSinFiltrarEstado(
                reserva.getIdHabitacion());
        return reservaMapper.entidadAResponse(reserva, huesped, habitacion);
    }

    private void validarRequest(ReservasRequest request) {
        if (request == null)
            throw new DatoInvalidoException("Los datos de la reserva son requeridos");
    }
}
