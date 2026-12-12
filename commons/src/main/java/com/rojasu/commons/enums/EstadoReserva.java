
package com.rojasu.commons.enums;

import com.rojasu.commons.exceptions.DatoInvalidoException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
@Getter
public enum EstadoReserva {

    CONFIRMADA(1L, "Confirmada"),
    EN_CURSO(2L, "En curso"),
    FINALIZADA(3L, "Finalizada"),
    CANCELADA(4L, "Cancelada");

    private final Long codigo;
    private final String descripcion;

    public static EstadoReserva obtenerEstadoReserva(Long codigo) {
        for (EstadoReserva e : values()) {
            if (Objects.equals(e.codigo, codigo)) {
                return e;
            }
        }

        throw new DatoInvalidoException(
                "Codigo de reserva no valido: " + codigo
        );
    }
}
