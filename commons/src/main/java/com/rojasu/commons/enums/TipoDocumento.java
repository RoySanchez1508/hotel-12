package com.rojasu.commons.enums;

import com.rojasu.commons.exceptions.DatoInvalidoException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
@Getter
public enum TipoDocumento {
    INE(1L, "Ine"),
    LICENCIA(2L, "Licencia"),
    PASAPORTE(3L, "Pasaporte");

    private final Long codigo;
    private final String descripcion;

    public static TipoDocumento obtenerTipoDocumento(Long codigo){
        for(TipoDocumento e : values()){
            if (Objects.equals(e.codigo, codigo)){
                return e;
            }
        }
        throw new DatoInvalidoException("Codigo de documento no valido: " + codigo);
    }
}
