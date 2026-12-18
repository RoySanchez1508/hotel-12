package com.rojasu.auth.services;

import com.rojasu.auth.dto.UsuarioRequest;
import com.rojasu.auth.dto.UsuarioResponse;
import com.rojasu.auth.dto.UsuarioUpdateRequest;
import com.rojasu.auth.entities.Rol;
import com.rojasu.auth.entities.Usuario;
import com.rojasu.auth.mapper.UsuarioMapper;
import com.rojasu.auth.repositories.RolRepository;
import com.rojasu.auth.repositories.UsuarioRepository;
import com.rojasu.commons.enums.EstadoRegistro;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.exceptions.RecursoNoEncontradoException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder; // bean BCrypt de SecurityConfig

    @Override
    @Transactional(readOnly = true)
    public Set<UsuarioResponse> listar() {
        log.info("Listado de usuarios activos solicitado");
        // §8.A: los listados normales solo devuelven ACTIVOS
        return usuarioRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(usuarioMapper::entityToResponse).collect(Collectors.toSet());
    }

    @Override
    public UsuarioResponse obtenerPorId(Long id) {
        return usuarioMapper.entityToResponse(buscarActivoPorId(id));
    }

    @Override
    public UsuarioResponse registrar(UsuarioRequest request) {
        // Normalizamos primero: validamos y guardamos exactamente el mismo valor
        String username = request.username().trim();

        log.info("Registrando usuario {}", username);
        // §8.B: unico entre ACTIVOS, sin distinguir mayusculas
        if (usuarioRepository.existsByUsernameIgnoreCaseAndEstadoRegistro(username, EstadoRegistro.ACTIVO)) {
            throw new ConflictoException("El usuario " + username + " ya está registrado");
        }

        Set<Rol> roles = resolverRoles(request.roles());

        Usuario usuario = usuarioMapper.requestToEntity(request,
                passwordEncoder.encode(request.password()), roles);
        usuario.setEstadoRegistro(EstadoRegistro.ACTIVO);

        usuario = usuarioRepository.save(usuario);
        return usuarioMapper.entityToResponse(usuario);
    }

    @Override
    public UsuarioResponse actualizar(String username, UsuarioUpdateRequest request) {
        log.info("Actualizando usuario {}", username);
        Usuario usuario = buscarActivo(username);

        usuario.setRoles(resolverRoles(request.roles()));

        // El password es opcional: solo se cambia si viene en la petición
        if (request.password() != null) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }

        usuario = usuarioRepository.save(usuario);
        return usuarioMapper.entityToResponse(usuario);
    }

    @Override
    public UsuarioResponse actualizarPorId(Long id, UsuarioUpdateRequest request) {
        log.info("Actualizando usuario id {}", id);
        Usuario usuario = buscarActivoPorId(id);

        usuario.setRoles(resolverRoles(request.roles()));

        if (request.password() != null) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }

        usuario = usuarioRepository.save(usuario);
        return usuarioMapper.entityToResponse(usuario);
    }

    @Override
    public void eliminar(String username, String solicitante) {
        log.info("Eliminando usuario {} (solicitado por {})", username, solicitante);
        Usuario usuario = buscarActivo(username);
        eliminarConReglas(usuario, solicitante);
    }

    @Override
    public void eliminarPorId(Long id, String solicitante) {
        log.info("Eliminando usuario id {} (solicitado por {})", id, solicitante);
        Usuario usuario = buscarActivoPorId(id);
        eliminarConReglas(usuario, solicitante);
    }

    /** Reglas §9.A/§5.1 compartidas por username e id. */
    private void eliminarConReglas(Usuario usuario, String solicitante) {
        // §9.A: no permitir eliminar al propio usuario
        if (solicitante != null && usuario.getUsername().equalsIgnoreCase(solicitante)) {
            throw new ConflictoException("No puedes eliminar tu propio usuario");
        }

        boolean esAdmin = usuario.getRoles().stream()
                .anyMatch(rol -> "ROLE_ADMIN".equals(rol.getNombre()));

        // §9.A: no permitir eliminar al ultimo ADMIN activo
        if (esAdmin
                && usuarioRepository.countByRoles_NombreAndEstadoRegistro("ROLE_ADMIN", EstadoRegistro.ACTIVO) <= 1) {
            throw new ConflictoException("No se puede eliminar al ultimo ADMIN activo");
        }

        // §5.1: borrado logico; el historial se conserva y su username queda libre
        usuario.setEstadoRegistro(EstadoRegistro.ELIMINADO);
        usuarioRepository.save(usuario);
    }

    /** Usuario ACTIVO por username (sin distinguir mayusculas); 404 si no existe. */
    private Usuario buscarActivo(String username) {
        return usuarioRepository.findByUsernameIgnoreCaseAndEstadoRegistro(username, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario: " + username));
    }

    /** Usuario ACTIVO por id; un ELIMINADO o inexistente responde 404 (§5.1/§6.1). */
    private Usuario buscarActivoPorId(Long id) {
        return usuarioRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario con id: " + id));
    }

    /**
     * Convierte los nombres de rol recibidos en entidades.
     * Cada nombre debe existir en BD; si uno falla, no se guarda nada.
     */
    private Set<Rol> resolverRoles(Set<String> nombres) {
        return nombres.stream().map(nombre ->
                rolRepository.findByNombre(nombre).orElseThrow(() ->
                        // 400: el cliente envió un rol que no existe
                        new DatoInvalidoException("El rol " + nombre + " no existe"))
        ).collect(Collectors.toSet());
    }
}
