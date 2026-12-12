package com.rojasu.habitacion.repository;

import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.habitacion.entity.Habitacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HabitacionRepository extends JpaRepository<Habitacion, Long> {

    List<Habitacion> findByEstadoRegistro(EstadoRegistro estadoRegistro);

    Optional<Habitacion> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);

    Optional<Habitacion> findByNumeroAndEstadoRegistro(Integer numero, EstadoRegistro estadoRegistro);
}
