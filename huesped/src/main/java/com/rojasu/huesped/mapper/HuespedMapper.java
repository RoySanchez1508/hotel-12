package com.rojasu.huesped.mapper;

import com.rojasu.commons.dto.huesped.HuespedRequest;
import com.rojasu.commons.dto.huesped.HuespedResponse;
import com.rojasu.commons.enums.TipoDocumento;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.mapper.CommonMapper;
import com.rojasu.huesped.entity.Huesped;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class HuespedMapper implements CommonMapper<HuespedRequest, HuespedResponse, Huesped> {

    @Override
    public Huesped requestAEntidad(HuespedRequest request) {
        if (request == null)
            return null;

        return Huesped.crear(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.email(),
                request.telefono(),
                convertirTipoDocumento(request.tipoDeDocumento()),
                request.numeroDeDocumento(),
                request.nacionalidad());
    }

    @Override
    public HuespedResponse entidadAResponse(Huesped entidad) {
        return entidad == null
                ? null
                : new HuespedResponse(
                        entidad.getId(),
                        entidad.getNombre(),
                        entidad.getApellidoPaterno(),
                        entidad.getApellidoMaterno(),
                        entidad.getEmail(),
                        entidad.getTelefono(),
                        entidad.getTipoDocumento().name(),
                        entidad.getNumeroDocumento(),
                        entidad.getNacionalidad(),
                        entidad.getEstadoRegistro().name());
    }

    private TipoDocumento convertirTipoDocumento(String tipoDocumento) {
        if (tipoDocumento == null || tipoDocumento.isBlank())
            throw new DatoInvalidoException("El tipo de documento es requerido");

        try {
            return TipoDocumento.valueOf(tipoDocumento.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new DatoInvalidoException("Tipo de documento no válido: " + tipoDocumento);
        }
    }
}
