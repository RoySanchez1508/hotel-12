package com.rojasu.habitacion.service;

import com.rojasu.commons.dto.habitacion.HabitacionRequest;
import com.rojasu.commons.dto.habitacion.HabitacionResponse;
import com.rojasu.commons.enums.EstadoHabitacion;
import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.exceptions.RecursoNoEncontradoException;
import com.rojasu.habitacion.client.ReservasClient;
import com.rojasu.habitacion.entity.Habitacion;
import com.rojasu.habitacion.mapper.HabitacionMapper;
import com.rojasu.habitacion.repository.HabitacionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class HabitacionServiceImpl implements HabitacionService {

    private final HabitacionRepository repository;
    private final HabitacionMapper mapper;
    private final ReservasClient reservasClient;

    @Override
    @Transactional(readOnly = true)
    public List<HabitacionResponse> listar() {
        log.info("Listando habitaciones activas");
        return repository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(mapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HabitacionResponse obtenerPorId(Long id) {
        return mapper.entidadAResponse(obtenerActiva(id));
    }

    @Override
    @Transactional(readOnly = true)
    public HabitacionResponse obtenerPorIdInterno(Long id) {
        log.info("Buscando habitacion por id sin filtrar estadoRegistro: {}", id);
        Habitacion habitacion = repository.findById(id).orElseThrow(
                () -> new RecursoNoEncontradoException("No existe la habitacion con id: " + id));
        return mapper.entidadAResponse(habitacion);
    }

    @Override
    public HabitacionResponse registrar(HabitacionRequest request) {
        validarRequest(request);
        Habitacion nueva = mapper.requestAEntidad(request);

        validarNumeroUnico(nueva.getNumero(), null);

        log.info("Registrando habitacion numero {}", nueva.getNumero());
        repository.saveAndFlush(nueva);
        return mapper.entidadAResponse(nueva);
    }

    @Override
    public HabitacionResponse actualizar(HabitacionRequest request, Long id) {
        validarRequest(request);
        Habitacion actual = obtenerActiva(id);
        Habitacion cambios = mapper.requestAEntidad(request);

        validarNumeroUnico(cambios.getNumero(), id);
        validarCapacidadConReservasVigentes(actual, cambios.getCapacidad());

        log.info("Actualizando habitacion activa con id: {}", id);
        actual.actualizar(cambios.getNumero(), cambios.getTipoHabitacion(),
                cambios.getPrecio(), cambios.getCapacidad());

        repository.saveAndFlush(actual);
        return mapper.entidadAResponse(actual);
    }

    @Override
    public void eliminar(Long id) {
        Habitacion actual = obtenerActiva(id);

        log.info("Eliminando logicamente habitacion activa con id: {}", id);
        actual.eliminar();
        repository.saveAndFlush(actual);
    }

    @Override
    public HabitacionResponse cambiarEstado(Long id, Integer idEstado) {
        Habitacion actual = obtenerActiva(id);

        log.info("Cambio manual de estado: habitacion {} -> codigo {}", id, idEstado);
        actual.cambiarEstadoManual(estadoPorCodigo(idEstado));
        repository.saveAndFlush(actual);
        return mapper.entidadAResponse(actual);
    }

    @Override
    public HabitacionResponse cambiarEstadoReserva(Long id, Integer idEstado) {
        Habitacion actual = obtenerActiva(id);

        log.info("Cambio automatico de estado (reserva): habitacion {} -> codigo {}", id, idEstado);
        actual.cambiarEstadoReserva(estadoPorCodigo(idEstado));
        repository.saveAndFlush(actual);
        return mapper.entidadAResponse(actual);
    }

    private Habitacion obtenerActiva(Long id) {
        return repository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(
                () -> new RecursoNoEncontradoException("No existe la habitacion con id: " + id));
    }

    private void validarNumeroUnico(Integer numero, Long idPropia) {
        repository.findByNumeroAndEstadoRegistro(numero, EstadoRegistro.ACTIVO)
                .filter(encontrada -> !encontrada.getId().equals(idPropia))
                .ifPresent(encontrada -> {
                    throw new ConflictoException("Ya existe una habitacion ACTIVA con el numero: " + numero);
                });
    }

    // Prompt 6.B: no reducir la capacidad por debajo del numeroPersonas de una reserva vigente (409)
    private void validarCapacidadConReservasVigentes(Habitacion actual, Integer nuevaCapacidad) {
        if (nuevaCapacidad >= actual.getCapacidad()) {
            return;
        }
        log.info("Validando contra Reservas: habitacion {} con capacidad reducida a {}",
                actual.getId(), nuevaCapacidad);
        if (reservasClient.existeReservaSobreCapacidad(actual.getId(), nuevaCapacidad.longValue())) {
            throw new ConflictoException(
                    "No se puede reducir la capacidad por debajo del numero de personas de una reserva vigente");
        }
    }

    private void validarRequest(HabitacionRequest request) {
        if (request == null)
            throw new DatoInvalidoException("Los datos de la habitacion son requeridos");
    }

    // Catalogo del prompt: 1=DISPONIBLE, 2=OCUPADA, 3=LIMPIEZA, 4=MANTENIMIENTO
    private EstadoHabitacion estadoPorCodigo(Integer idEstado) {
        if (idEstado == null) {
            throw new DatoInvalidoException("El id del estado es requerido");
        }
        return switch (idEstado) {
            case 1 -> EstadoHabitacion.DISPONIBLE;
            case 2 -> EstadoHabitacion.OCUPADA;
            case 3 -> EstadoHabitacion.LIMPIEZA;
            case 4 -> EstadoHabitacion.MANTENIMIENTO;
            default -> throw new DatoInvalidoException("Estado no valido: " + idEstado + ". Valores permitidos: 1-4");
        };
    }
}
