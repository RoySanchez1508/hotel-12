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
    @Transactional(readOnly = true) // solo lectura: más ligero, no abre escritura
    public Set<UsuarioResponse> listar() {
        log.info("Listado de usuarios activos solicitado");
        // §8.A: los listados normales solo devuelven registros ACTIVOS
        return usuarioRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(usuarioMapper::entityToResponse).collect(Collectors.toSet());
    }

    @Override
    public UsuarioResponse registrar(UsuarioRequest request) {
        // Normalizamos primero: validamos y guardamos exactamente el mismo valor
        String username = request.username().trim();

        log.info("Buscando usuario {}", username);
        // §8.B: unicidad sin distinguir mayusculas y solo entre ACTIVOS
        if (usuarioRepository.existsByUsernameIgnoreCaseAndEstadoRegistro(username, EstadoRegistro.ACTIVO)) {
            // 409: viola una regla de negocio (username único)
            throw new ConflictoException("El usuario " + username + " ya está registrado");
        }

        Set<Rol> roles = resolverRoles(request.roles());

        Usuario usuario = usuarioMapper.requestToEntity(request,
                passwordEncoder.encode(request.password()), roles);

        usuario = usuarioRepository.save(usuario);
        return usuarioMapper.entityToResponse(usuario);
    }

    @Override
    public UsuarioResponse actualizar(String username, UsuarioUpdateRequest request) {
        log.info("Actualizando usuario {}", username);
        Usuario usuario = buscarPorUsername(username);

        usuario.setRoles(resolverRoles(request.roles()));

        // El password es opcional: solo se cambia si viene en la petición
        if (request.password() != null) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }

        usuario = usuarioRepository.save(usuario);
        return usuarioMapper.entityToResponse(usuario);
    }

    @Override
    public void eliminar(String username, String solicitante) {
        log.info("Eliminando usuario {} (solicitado por {})", username, solicitante);
        Usuario usuario = buscarPorUsername(username);

        // §9.A: no permitir eliminar al propio usuario
        if (usuario.getUsername().equalsIgnoreCase(solicitante)) {
            throw new ConflictoException("No puedes eliminar tu propio usuario");
        }

        boolean esAdmin = usuario.getRoles().stream()
                .anyMatch(rol -> "ROLE_ADMIN".equals(rol.getNombre()));

        // §9.A: no permitir eliminar al ultimo ADMIN activo
        if (esAdmin && usuarioRepository.countByRoles_NombreAndEstadoRegistro("ROLE_ADMIN", EstadoRegistro.ACTIVO) <= 1) {
            throw new ConflictoException("No se puede eliminar al ultimo ADMIN activo");
        }

        // §8.A: borrado logico, el registro historico se conserva
        usuario.setEstadoRegistro(EstadoRegistro.ELIMINADO);
        usuarioRepository.save(usuario);
    }

    /** Busca un usuario ACTIVO por username (sin distinguir mayusculas) o lanza 404 si no existe. */
    private Usuario buscarPorUsername(String username) {
        return usuarioRepository.findByUsernameIgnoreCaseAndEstadoRegistro(username, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario: " + username));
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
