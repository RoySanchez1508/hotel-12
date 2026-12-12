package com.rojasu.commons.enums;

<<<<<<< HEAD
public enum EstadoHabitacion {
    DISPONIBLE,
    OCUPADA,
    LIMPIEZA,
    MANTENIMIENTO
=======
import com.rojasu.commons.exceptions.DatoInvalidoException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
@Getter
public enum EstadoHabitacion {
    DISPONIBLE(1L, "Disponible"),
    OCUPADA(2L, "Ocupada"),
    LIMPIEZA(3L, "Limpieza"),
    MANTENIMIENTO(3L, "Mantenimiento");

    private final Long codigo;
    private final String descripcion;

    public static EstadoHabitacion obtenerEstadoHabitacion(Long codigo){
        for(EstadoHabitacion e : values()){
            if (Objects.equals(e.codigo, codigo)){
                return e;
            }
        }
        throw new DatoInvalidoException("Codigo de habitacion no valido: " + codigo);
    }
>>>>>>> 9bac2cd5beb3c1bf8359b9162e9478cb9a5bc024
}
