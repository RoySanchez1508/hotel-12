package com.rojasu.auth.dto;

import java.util.Set;

public record UsuarioResponse(
        Long id,
        String username,
        Set<String> roles
) {
}
