package com.rojasu.reservas.service;

import com.rojasu.commons.dto.ReservasRequest;
import com.rojasu.commons.dto.ReservasResponse;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.exceptions.RecursoNoEncontradoException;
import com.rojasu.reservas.client.HuespedClient;
import com.rojasu.reservas.entity.Reservas;
import com.rojasu.reservas.mapper.ReservasMapper;
import com.rojasu.reservas.repository.ReservasRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservasServiceImpl implements ReservasService {

    private final ReservasRepository repository;
    private final ReservasMapper mapper;
    private final HuespedClient huespedClient;

    @Override
    @Transactional(readOnly = true)
    public List<ReservasResponse> listar() {
        return repository.findAll().stream()
                .map(mapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReservasResponse obtenerPorId(Long id) {
        return mapper.entidadAResponse(buscarEntidad(id));
    }

    @Override
    public ReservasResponse registrar(ReservasRequest request) {
        validarFechas(request);
        validarHuespedExiste(request.huespedId());
        validarHabitacionDisponible(request, null);

        Reservas reserva = mapper.requestAEntidad(request);
        reserva.setEstado(Reservas.ESTADO_RESERVADA);

        return mapper.entidadAResponse(repository.save(reserva));
    }

    @Override
    public ReservasResponse actualizar(ReservasRequest request, Long id) {
        validarFechas(request);
        validarHuespedExiste(request.huespedId());
        validarHabitacionDisponible(request, id);

        Reservas reserva = buscarEntidad(id);

        if (Reservas.ESTADO_FINALIZADA.equals(reserva.getEstado()))
            throw new ConflictoException("Una reserva finalizada no puede modificarse.");

        reserva.setHuespedId(request.huespedId());
        reserva.setHabitacionId(request.habitacionId());
        reserva.setFechaInicio(request.fechaInicio());
        reserva.setFechaFin(request.fechaFin());

        return mapper.entidadAResponse(repository.save(reserva));
    }

    @Override
    public void eliminar(Long id) {
        Reservas reserva = buscarEntidad(id);

        if (Reservas.ESTADO_EN_CURSO.equals(reserva.getEstado()))
            throw new ConflictoException("No se puede eliminar una reserva en curso. Cancele antes de eliminar.");

        repository.delete(reserva);
    }

    private Reservas buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada con id: " + id));
    }

    private void validarFechas(ReservasRequest request) {
        if (!request.fechaInicio().isBefore(request.fechaFin()))
            throw new DatoInvalidoException("La fecha de ingreso debe ser anterior a la fecha de salida.");

        if (request.fechaInicio().isBefore(LocalDate.now()))
            throw new DatoInvalidoException("La fecha de ingreso no puede ser pasada.");
    }

    private void validarHuespedExiste(Long huespedId) {
        try {
            huespedClient.obtenerPorId(huespedId);
        } catch (RecursoNoEncontradoException e) {
            throw new DatoInvalidoException("El huésped indicado no existe: " + huespedId);
        }
    }

    private void validarHabitacionDisponible(ReservasRequest request, Long idExcluir) {
        boolean choca = repository
                .existsByHabitacionIdAndEstadoNotAndFechaInicioLessThanAndFechaFinGreaterThan(
                        request.habitacionId(), Reservas.ESTADO_CANCELADA,
                        request.fechaFin(), request.fechaInicio());

        if (choca)
            throw new ConflictoException("La habitación " + request.habitacionId()
                    + " ya está reservada en ese rango de fechas.");
    }
}
