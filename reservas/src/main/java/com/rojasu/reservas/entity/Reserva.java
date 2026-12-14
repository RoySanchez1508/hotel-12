package com.rojasu.reservas.entity;

import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.enums.EstadoReserva;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "RESERVAS")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class Reserva {

    @Id
    @SequenceGenerator(name = "reserva_seq_gen", sequenceName = "SEQ_RESERVAS", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "reserva_seq_gen")
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "HUESPED_ID", nullable = false)
    private Long idHuesped;

    @Column(name = "HABITACION_ID", nullable = false)
    private Long idHabitacion;

    @Column(name = "FECHA_ENTRADA", nullable = false)
    private LocalDate fechaEntrada;

    @Column(name = "FECHA_SALIDA", nullable = false)
    private LocalDate fechaSalida;

    @Column(name = "NUMERO_PERSONAS", nullable = false)
    private Long numeroPersonas;

    @Column(name = "PRECIO_NOCHE", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioNoche;

    @Column(name = "PRECIO_TOTAL", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO_RESERVA", nullable = false, length = 20)
    private EstadoReserva estadoReserva;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO_REGISTRO", nullable = false, length = 20)
    private EstadoRegistro estadoRegistro;

    public static Reserva crear(Long idHuesped, Long idHabitacion,
                                LocalDate fechaEntrada, LocalDate fechaSalida,
                                Long numeroPersonas, BigDecimal precioNoche) {
        validarIds(idHuesped, idHabitacion);
        validarFechas(fechaEntrada, fechaSalida);
        validarNumeroPersonas(numeroPersonas);
        validarPrecioNoche(precioNoche);

        return Reserva.builder()
                .idHuesped(idHuesped)
                .idHabitacion(idHabitacion)
                .fechaEntrada(fechaEntrada)
                .fechaSalida(fechaSalida)
                .numeroPersonas(numeroPersonas)
                .precioNoche(precioNoche)
                .precioTotal(calcularPrecioTotal(fechaEntrada, fechaSalida, precioNoche))
                .estadoReserva(EstadoReserva.CONFIRMADA)
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }

    public void actualizar(Long idHuesped, Long idHabitacion,
                           LocalDate nuevaFechaEntrada, LocalDate nuevaFechaSalida) {
        validarActivo();
        validarRelacionesInmutables(idHuesped, idHabitacion);

        switch (estadoReserva) {
            case CONFIRMADA -> {
                validarFechas(nuevaFechaEntrada, nuevaFechaSalida);
                this.fechaEntrada = nuevaFechaEntrada;
                this.fechaSalida = nuevaFechaSalida;
            }
            case EN_CURSO -> {
                if (!this.fechaEntrada.equals(nuevaFechaEntrada)) {
                    throw new ConflictoException(
                            "No se puede modificar la fecha de entrada después del check-in");
                }
                if (nuevaFechaSalida == null || !nuevaFechaSalida.isAfter(this.fechaEntrada)) {
                    throw new DatoInvalidoException(
                            "La fecha de salida debe ser posterior a la fecha de entrada");
                }
                this.fechaSalida = nuevaFechaSalida;
            }
            case FINALIZADA, CANCELADA -> throw new ConflictoException(
                    "No se puede modificar una reserva en estado " + estadoReserva);
        }

        this.precioTotal = calcularPrecioTotal(this.fechaEntrada, this.fechaSalida, this.precioNoche);
    }

    public void actualizarEstado(EstadoReserva nuevoEstado) {
        validarActivo();
        validarTransicionA(nuevoEstado);
        this.estadoReserva = nuevoEstado;
    }

    public void validarTransicionA(EstadoReserva nuevoEstado) {
        validarActivo();
        if (nuevoEstado == null)
            throw new DatoInvalidoException("El nuevo estado de la reserva es requerido");

        boolean transicionValida = switch (estadoReserva) {
            case CONFIRMADA -> nuevoEstado == EstadoReserva.EN_CURSO
                    || nuevoEstado == EstadoReserva.CANCELADA;
            case EN_CURSO -> nuevoEstado == EstadoReserva.FINALIZADA;
            case FINALIZADA, CANCELADA -> false;
        };

        if (!transicionValida) {
            throw new ConflictoException("Transición de estado no permitida: "
                    + estadoReserva + " -> " + nuevoEstado);
        }
    }

    public void eliminar() {
        validarActivo();
        if (estadoReserva != EstadoReserva.FINALIZADA && estadoReserva != EstadoReserva.CANCELADA) {
            throw new ConflictoException("Solo se pueden eliminar reservas FINALIZADAS o CANCELADAS");
        }
        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    private void validarActivo() {
        if (estadoRegistro == EstadoRegistro.ELIMINADO)
            throw new ConflictoException("La reserva ya está eliminada");
    }

    private void validarRelacionesInmutables(Long nuevoIdHuesped, Long nuevoIdHabitacion) {
        if (nuevoIdHuesped == null || nuevoIdHabitacion == null)
            throw new DatoInvalidoException("El huésped y la habitación son requeridos");
        if (!idHuesped.equals(nuevoIdHuesped) || !idHabitacion.equals(nuevoIdHabitacion)) {
            throw new ConflictoException(
                    "El huésped y la habitación no pueden cambiar después de crear la reserva");
        }
    }

    private static void validarIds(Long idHuesped, Long idHabitacion) {
        if (idHuesped == null || idHuesped <= 0)
            throw new DatoInvalidoException("El id del huésped debe ser positivo");
        if (idHabitacion == null || idHabitacion <= 0)
            throw new DatoInvalidoException("El id de la habitación debe ser positivo");
    }

    private static void validarFechas(LocalDate fechaEntrada, LocalDate fechaSalida) {
        if (fechaEntrada == null || fechaSalida == null)
            throw new DatoInvalidoException("Las fechas de entrada y salida son requeridas");
        if (!fechaEntrada.isBefore(fechaSalida))
            throw new DatoInvalidoException("La fecha de entrada debe ser anterior a la fecha de salida");
    }

    private static void validarNumeroPersonas(Long numeroPersonas) {
        if (numeroPersonas == null || numeroPersonas < 1)
            throw new DatoInvalidoException("El número de personas debe ser al menos 1");
    }

    private static void validarPrecioNoche(BigDecimal precioNoche) {
        if (precioNoche == null || precioNoche.compareTo(BigDecimal.ZERO) <= 0)
            throw new DatoInvalidoException("El precio por noche debe ser mayor a cero");
    }

    private static BigDecimal calcularPrecioTotal(LocalDate entrada, LocalDate salida, BigDecimal precioNoche) {
        long noches = ChronoUnit.DAYS.between(entrada, salida);
        return precioNoche.multiply(BigDecimal.valueOf(noches));
    }
}
