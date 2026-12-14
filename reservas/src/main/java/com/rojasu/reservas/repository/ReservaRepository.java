package com.rojasu.reservas.repository;

import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.enums.EstadoReserva;
import com.rojasu.reservas.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByEstadoRegistro(EstadoRegistro estadoRegistro);

    Optional<Reserva> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);

    boolean existsByIdHabitacionAndEstadoRegistroAndEstadoReservaIn(
            Long idHabitacion, EstadoRegistro estadoRegistro, Collection<EstadoReserva> estados);

    boolean existsByIdHuespedAndEstadoRegistroAndEstadoReservaIn(
            Long idHuesped, EstadoRegistro estadoRegistro, Collection<EstadoReserva> estados);

    boolean existsByIdHabitacionAndEstadoRegistroAndEstadoReservaInAndNumeroPersonasGreaterThan(
            Long idHabitacion, EstadoRegistro estadoRegistro,
            Collection<EstadoReserva> estados, Long capacidad);
}
