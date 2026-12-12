package com.rojasu.huesped.mapper;

import com.rojasu.commons.dto.HuespedRequest;
import com.rojasu.commons.dto.HuespedResponse;
import com.rojasu.commons.mapper.CommonMapper;
import com.rojasu.huesped.entity.Huesped;
import org.springframework.stereotype.Component;

@Component
public class HuespedMapper implements CommonMapper<HuespedRequest, HuespedResponse, Huesped> {

    @Override
    public Huesped requestAEntidad(HuespedRequest request) {
        return Huesped.builder()
                .nombres(request.nombres())
                .apellidos(request.apellidos())
                .dni(request.dni())
                .correo(request.correo())
                .telefono(request.telefono())
                .fechaNacimiento(request.fechaNacimiento())
                .build();
    }

    @Override
    public HuespedResponse entidadAResponse(Huesped entidad) {
        return new HuespedResponse(
                entidad.getId(),
                entidad.getNombres(),
                entidad.getApellidos(),
                entidad.getDni(),
                entidad.getCorreo(),
                entidad.getTelefono(),
                entidad.getFechaNacimiento()
        );
    }
}
