package com.rojasu.habitacion.entity;

import com.rojasu.commons.enums.EstadoHabitacion;
import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.enums.TipoHabitacion;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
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
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Entity
@Table(name = "HABITACION")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
public class Habitacion {

    // Cambios manuales permitidos (prompt: DISPONIBLE<->LIMPIEZA<->MANTENIMIENTO; OCUPADA cerrada)
    private static final Map<EstadoHabitacion, Set<EstadoHabitacion>> TRANSICIONES_MANUALES =
            new EnumMap<>(EstadoHabitacion.class);

    // Cambios automaticos provocados por reservas (prompt: integridad reserva <-> habitacion)
    private static final Map<EstadoHabitacion, Set<EstadoHabitacion>> TRANSICIONES_RESERVA =
            new EnumMap<>(EstadoHabitacion.class);

    static {
        TRANSICIONES_MANUALES.put(EstadoHabitacion.DISPONIBLE, EnumSet.of(EstadoHabitacion.LIMPIEZA, EstadoHabitacion.MANTENIMIENTO));
        TRANSICIONES_MANUALES.put(EstadoHabitacion.LIMPIEZA, EnumSet.of(EstadoHabitacion.DISPONIBLE, EstadoHabitacion.MANTENIMIENTO));
        TRANSICIONES_MANUALES.put(EstadoHabitacion.MANTENIMIENTO, EnumSet.of(EstadoHabitacion.DISPONIBLE, EstadoHabitacion.LIMPIEZA));
        TRANSICIONES_MANUALES.put(EstadoHabitacion.OCUPADA, EnumSet.noneOf(EstadoHabitacion.class));

        TRANSICIONES_RESERVA.put(EstadoHabitacion.DISPONIBLE, EnumSet.of(EstadoHabitacion.OCUPADA));
        TRANSICIONES_RESERVA.put(EstadoHabitacion.OCUPADA, EnumSet.of(EstadoHabitacion.LIMPIEZA, EstadoHabitacion.DISPONIBLE));
        TRANSICIONES_RESERVA.put(EstadoHabitacion.LIMPIEZA, EnumSet.noneOf(EstadoHabitacion.class));
        TRANSICIONES_RESERVA.put(EstadoHabitacion.MANTENIMIENTO, EnumSet.noneOf(EstadoHabitacion.class));
    }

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

    public static Habitacion crear(Integer numero, TipoHabitacion tipoHabitacion,
                                   BigDecimal precio, Integer capacidad) {
        validarDatos(numero, tipoHabitacion, precio, capacidad);

        return Habitacion.builder()
                .numero(numero)
                .tipoHabitacion(tipoHabitacion)
                .precio(precio)
                .capacidad(capacidad)
                .estadoHabitacion(EstadoHabitacion.DISPONIBLE)
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }

    public void actualizar(Integer numero, TipoHabitacion tipoHabitacion,
                           BigDecimal precio, Integer capacidad) {
        validarActiva();
        validarDatos(numero, tipoHabitacion, precio, capacidad);

        // PUT ignora el estado: solo se modifican datos operativos
        this.numero = numero;
        this.tipoHabitacion = tipoHabitacion;
        this.precio = precio;
        this.capacidad = capacidad;
    }

    public void eliminar() {
        validarActiva();
        if (EstadoHabitacion.OCUPADA == this.estadoHabitacion) {
            throw new ConflictoException("No se puede eliminar una habitacion OCUPADA");
        }
        // Borrado logico: nunca se elimina fisicamente
        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    // PATCH manual (solo ADMIN): aplica la matriz de transiciones manuales del prompt
    public void cambiarEstadoManual(EstadoHabitacion destino) {
        validarActiva();
        if (destino == this.estadoHabitacion) {
            throw new ConflictoException("La habitacion ya esta en estado " + destino);
        }
        if (EstadoHabitacion.OCUPADA == destino) {
            throw new ConflictoException("El estado OCUPADA solo se asigna automaticamente por una reserva");
        }
        if (!TRANSICIONES_MANUALES.get(this.estadoHabitacion).contains(destino)) {
            throw new ConflictoException(
                    "Transicion manual no permitida: " + this.estadoHabitacion + " -> " + destino);
        }
        this.estadoHabitacion = destino;
    }

    // Cambio automatico provocado por Reservas: ignorado el rol, validado contra la tabla de integridad.
    // Idempotente si ya esta en el estado destino (usa la compensacion de Reservas).
    public void cambiarEstadoReserva(EstadoHabitacion destino) {
        validarActiva();
        if (destino == this.estadoHabitacion) {
            return;
        }
        Set<EstadoHabitacion> permitidos = TRANSICIONES_RESERVA.get(this.estadoHabitacion);
        if (!permitidos.contains(destino)) {
            throw new ConflictoException(
                    "Transicion automatica no permitida: " + this.estadoHabitacion + " -> " + destino);
        }
        this.estadoHabitacion = destino;
    }

    public boolean estaDisponible() {
        return EstadoHabitacion.DISPONIBLE == this.estadoHabitacion;
    }

    private void validarActiva() {
        if (EstadoRegistro.ELIMINADO == this.estadoRegistro) {
            throw new ConflictoException("La habitacion ya esta eliminada");
        }
    }

    private static void validarDatos(Integer numero, TipoHabitacion tipoHabitacion,
                                     BigDecimal precio, Integer capacidad) {
        if (numero == null || numero <= 0)
            throw new DatoInvalidoException("El numero de habitacion debe ser mayor a 0");
        if (tipoHabitacion == null)
            throw new DatoInvalidoException("El tipo de habitacion es requerido");
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0)
            throw new DatoInvalidoException("El precio debe ser mayor a 0");
        if (capacidad == null || capacidad < 1)
            throw new DatoInvalidoException("La capacidad minima es 1 persona");
    }
}
