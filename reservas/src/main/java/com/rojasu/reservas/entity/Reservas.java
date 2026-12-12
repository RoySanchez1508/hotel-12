package com.rojasu.reservas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "RESERVAS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservas {

    public static final String ESTADO_RESERVADA = "RESERVADA";
    public static final String ESTADO_EN_CURSO = "EN_CURSO";
    public static final String ESTADO_FINALIZADA = "FINALIZADA";
    public static final String ESTADO_CANCELADA = "CANCELADA";

    @Id
    @SequenceGenerator(name = "seqReservas", sequenceName = "SEQ_RESERVAS", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqReservas")
    @Column(name = "ID")
    private Long id;

    @Column(name = "HUESPED_ID", nullable = false)
    private Long huespedId;

    @Column(name = "HABITACION_ID", nullable = false)
    private Long habitacionId;

    @Column(name = "FECHA_INICIO", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "FECHA_FIN", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado;
}
