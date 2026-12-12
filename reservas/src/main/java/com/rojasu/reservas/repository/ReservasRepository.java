package com.rojasu.reservas.repository;

import com.rojasu.reservas.entity.Reservas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservasRepository extends JpaRepository<Reservas, Long> {

    // Solapamiento de fechas: inicio < finAjena && fin > inicioAjeno
    boolean existsByHabitacionIdAndEstadoNotAndFechaInicioLessThanAndFechaFinGreaterThan(
            Long habitacionId, String estado, LocalDate fechaFin, LocalDate fechaInicio);

    List<Reservas> findByHuespedId(Long huespedId);
}
