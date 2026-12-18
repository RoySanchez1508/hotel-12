package com.rojasu.auth.services;

import com.rojasu.auth.dto.UsuarioRequest;
import com.rojasu.auth.dto.UsuarioResponse;
import com.rojasu.auth.dto.UsuarioUpdateRequest;

import java.util.Set;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse obtenerPorId(Long id);

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse actualizar(String username, UsuarioUpdateRequest request);

    UsuarioResponse actualizarPorId(Long id, UsuarioUpdateRequest request);

    void eliminar(String username, String solicitante);

    void eliminarPorId(Long id, String solicitante);
}
