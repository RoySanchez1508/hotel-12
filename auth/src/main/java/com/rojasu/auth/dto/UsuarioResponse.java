package com.rojasu.auth.dto;

import java.util.Set;
import com.rojasu.commons.enums.EstadoRegistro;

public record UsuarioResponse(
        Long id,
        String username,
        Set<String> roles,
        EstadoRegistro estadoRegistro
) {
}
