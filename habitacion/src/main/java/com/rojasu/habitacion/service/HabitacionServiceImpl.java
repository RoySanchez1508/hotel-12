package com.rojasu.habitacion.service;

import com.rojasu.commons.dto.habitacion.HabitacionRequest;
import com.rojasu.commons.dto.habitacion.HabitacionResponse;
import com.rojasu.commons.enums.EstadoHabitacion;
import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.exceptions.RecursoNoEncontradoException;
import com.rojasu.habitacion.entity.Habitacion;
import com.rojasu.habitacion.mapper.HabitacionMapper;
import com.rojasu.habitacion.repository.HabitacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HabitacionServiceImpl implements HabitacionService {

    private static final Map<EstadoHabitacion, Set<EstadoHabitacion>> TRANSICIONES_MANUALES =
            new EnumMap<>(EstadoHabitacion.class);

    static {
        TRANSICIONES_MANUALES.put(EstadoHabitacion.DISPONIBLE, EnumSet.of(EstadoHabitacion.LIMPIEZA, EstadoHabitacion.MANTENIMIENTO));
        TRANSICIONES_MANUALES.put(EstadoHabitacion.LIMPIEZA, EnumSet.of(EstadoHabitacion.DISPONIBLE, EstadoHabitacion.MANTENIMIENTO));
        TRANSICIONES_MANUALES.put(EstadoHabitacion.MANTENIMIENTO, EnumSet.of(EstadoHabitacion.DISPONIBLE, EstadoHabitacion.LIMPIEZA));
        TRANSICIONES_MANUALES.put(EstadoHabitacion.OCUPADA, EnumSet.noneOf(EstadoHabitacion.class));
    }

    private final HabitacionRepository repository;
    private final HabitacionMapper mapper;

    @Override
    public List<HabitacionResponse> listar() {
        return repository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(mapper::entidadAResponse)
                .toList();
    }

    @Override
    public HabitacionResponse obtenerPorId(Long id) {
        return mapper.entidadAResponse(obtenerActiva(id));
    }

    @Override
    public HabitacionResponse obtenerPorIdInterno(Long id) {
        Habitacion habitacion = repository.findById(id).orElseThrow(
                () -> new RecursoNoEncontradoException("No existe la habitacion con id: " + id));
        return mapper.entidadAResponse(habitacion);
    }

    @Override
    @Transactional
    public HabitacionResponse registrar(HabitacionRequest request) {
        Habitacion nueva = mapper.requestAEntidad(request);

        validarNumeroUnico(nueva.getNumero(), null);

        // estado = DISPONIBLE y estadoRegistro = ACTIVO por @Builder.Default de la entidad
        return mapper.entidadAResponse(repository.save(nueva));
    }

    @Override
    @Transactional
    public HabitacionResponse actualizar(HabitacionRequest request, Long id) {
        Habitacion actual = obtenerActiva(id);
        Habitacion cambios = mapper.requestAEntidad(request);

        // PUT ignora el estado: se conserva el estado y estadoRegistro vigente
        validarNumeroUnico(cambios.getNumero(), id);

        // TODO: al reducir capacidad, validar via Feign contra Reservas que no sea
        //  inferior al numeroPersonas de una reserva vigente (409). Bloqueado hasta el
        //  microservicio de Reservas exponer ese endpoint.

        Habitacion actualizada = Habitacion.builder()
                .id(actual.getId())
                .numero(cambios.getNumero())
                .tipoHabitacion(cambios.getTipoHabitacion())
                .precio(cambios.getPrecio())
                .capacidad(cambios.getCapacidad())
                .estadoHabitacion(actual.getEstadoHabitacion())
                .estadoRegistro(actual.getEstadoRegistro())
                .build();

        return mapper.entidadAResponse(repository.save(actualizada));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Habitacion actual = obtenerActiva(id);

        if (EstadoHabitacion.OCUPADA == actual.getEstadoHabitacion()) {
            throw new ConflictoException("No se puede eliminar una habitacion OCUPADA");
        }

        // Borrado logico: nunca se elimina fisicamente el registro
        Habitacion eliminada = Habitacion.builder()
                .id(actual.getId())
                .numero(actual.getNumero())
                .tipoHabitacion(actual.getTipoHabitacion())
                .precio(actual.getPrecio())
                .capacidad(actual.getCapacidad())
                .estadoHabitacion(actual.getEstadoHabitacion())
                .estadoRegistro(EstadoRegistro.ELIMINADO)
                .build();

        repository.save(eliminada);
    }

    @Override
    @Transactional
    public HabitacionResponse cambiarEstado(Long id, Integer idEstado) {
        Habitacion actual = obtenerActiva(id);
        EstadoHabitacion destino = estadoPorCodigo(idEstado);

        if (destino == actual.getEstadoHabitacion()) {
            throw new ConflictoException("La habitacion ya esta en estado " + destino);
        }
        if (EstadoHabitacion.OCUPADA == destino) {
            throw new ConflictoException("El estado OCUPADA solo se asigna automaticamente por una reserva");
        }
        if (!TRANSICIONES_MANUALES.get(actual.getEstadoHabitacion()).contains(destino)) {
            throw new ConflictoException(
                    "Transicion invalida: " + actual.getEstadoHabitacion() + " -> " + destino);
        }

        Habitacion cambiada = Habitacion.builder()
                .id(actual.getId())
                .numero(actual.getNumero())
                .tipoHabitacion(actual.getTipoHabitacion())
                .precio(actual.getPrecio())
                .capacidad(actual.getCapacidad())
                .estadoHabitacion(destino)
                .estadoRegistro(actual.getEstadoRegistro())
                .build();

        return mapper.entidadAResponse(repository.save(cambiada));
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
