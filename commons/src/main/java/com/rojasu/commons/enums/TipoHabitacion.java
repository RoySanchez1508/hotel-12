package com.rojasu.commons.enums;

import com.rojasu.commons.exceptions.DatoInvalidoException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
@Getter
public enum TipoHabitacion {
    SENCILLA(1L, "Ine"),
    DOBLE(2L, "Licencia"),
    SUITE(3L, "Pasaporte");

    private final Long codigo;
    private final String descripcion;

    public static TipoHabitacion obtenerTipoHabitacion(Long codigo){
        for(TipoHabitacion e : values()){
            if (Objects.equals(e.codigo, codigo)){
                return e;
            }
        }
        throw new DatoInvalidoException("Codigo de habitacion no valido: " + codigo);

    }
}
