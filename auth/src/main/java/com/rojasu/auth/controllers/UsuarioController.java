package com.rojasu.auth.controllers;

import com.rojasu.auth.dto.UsuarioRequest;
import com.rojasu.auth.dto.UsuarioResponse;
import com.rojasu.auth.dto.UsuarioUpdateRequest;
import com.rojasu.auth.services.UsuarioService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/admin/usuarios")
@AllArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<Set<UsuarioResponse>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.registrar(request));
    }

    // PDF §6.1: endpoints por ID (el patron \d+ es mas especifico que {username},
    // asi coexisten sin romper a quien ya consume por username)
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<UsuarioResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    @PutMapping("/{id:\\d+}")
    public ResponseEntity<UsuarioResponse> actualizarPorId(@PathVariable Long id,
                                                           @Valid @RequestBody UsuarioUpdateRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarPorId(id, request));
    }

    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<Void> eliminarPorId(@PathVariable Long id, java.security.Principal solicitante) {
        usuarioService.eliminarPorId(id, solicitante != null ? solicitante.getName() : null);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{username}")
    public ResponseEntity<UsuarioResponse> actualizar(@PathVariable String username,
                                                      @Valid @RequestBody UsuarioUpdateRequest request) {
        return ResponseEntity.ok(usuarioService.actualizar(username, request));
    }

    @DeleteMapping("/{username}")
    public ResponseEntity<Void> eliminar(@PathVariable String username, java.security.Principal solicitante) {
        // El subject del JWT es el username de quien solicita (para las reglas §9.A)
        usuarioService.eliminar(username, solicitante != null ? solicitante.getName() : null);
        // 204 No Content: se eliminó y no hay nada que devolver
        return ResponseEntity.noContent().build();
    }
}
