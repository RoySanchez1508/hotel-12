package com.rojasu.habitacion.entity;

import com.rojasu.commons.enums.EstadoHabitacion;
import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.enums.TipoHabitacion;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "HABITACION")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
public class Habitacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HABITACION", precision = 10)
    private Long id;

    @NotNull(message = "El numero de habitacion es obligatorio")
    @Positive(message = "El numero de habitacion debe ser mayor a 0")
    @Column(name = "NUMERO", nullable = false, precision = 10)
    private Integer numero;

    @NotNull(message = "El tipo de habitacion es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO", nullable = false, length = 20)
    private TipoHabitacion tipoHabitacion;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a 0")
    @DecimalMin(value = "0.01", message = "El precio minimo permitido es 0.01")
    @Digits(integer = 8, fraction = 2, message = "El precio admite maximo 8 digitos enteros y 2 decimales")
    @Column(name = "PRECIO", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @NotNull(message = "La capacidad es obligatoria")
    @Min(value = 1, message = "La capacidad minima es 1 persona")
    @Column(name = "CAPACIDAD", nullable = false, precision = 10)
    private Integer capacidad;

    @NotNull(message = "El estado de la habitacion es obligatorio")
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO", nullable = false, length = 20)
    private EstadoHabitacion estadoHabitacion = EstadoHabitacion.DISPONIBLE;

    @NotNull(message = "El estado de registro es obligatorio")
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO_REGISTRO", nullable = false, length = 20)
    private EstadoRegistro estadoRegistro = EstadoRegistro.ACTIVO;

    public boolean estaDisponible() {
        return EstadoHabitacion.DISPONIBLE == this.estadoHabitacion;
    }
}
