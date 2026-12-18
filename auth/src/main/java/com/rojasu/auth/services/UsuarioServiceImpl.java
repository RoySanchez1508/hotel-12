package com.rojasu.auth.services;

import com.rojasu.auth.dto.UsuarioRequest;
import com.rojasu.auth.dto.UsuarioResponse;
import com.rojasu.auth.dto.UsuarioUpdateRequest;
import com.rojasu.auth.entities.Rol;
import com.rojasu.auth.entities.Usuario;
import com.rojasu.auth.mapper.UsuarioMapper;
import com.rojasu.auth.repositories.RolRepository;
import com.rojasu.auth.repositories.UsuarioRepository;
import com.rojasu.commons.exceptions.ConflictoException;
import com.rojasu.commons.exceptions.DatoInvalidoException;
import com.rojasu.commons.exceptions.RecursoNoEncontradoException;
import com.rojasu.commons.enums.EstadoRegistro;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;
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
        log.info("Listado de todos los usuarios solicitado");
        return usuarioRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(usuarioMapper::entityToResponse).collect(Collectors.toSet());
    }

    @Override
    public UsuarioResponse registrar(UsuarioRequest request) {
        // Normalizamos primero: validamos y guardamos exactamente el mismo valor
        String username = request.username().trim();
        validarUsernameNormalizado(username);

        log.info("Buscando usuario {}", username);
        if (usuarioRepository.existsByUsernameIgnoreCaseAndEstadoRegistro(username, EstadoRegistro.ACTIVO)) {
            // 409: viola una regla de negocio (username único)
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
    public UsuarioResponse obtener(Long id) {
        return usuarioMapper.entityToResponse(buscarActivoPorId(id));
    }

    @Override
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = buscarActivoPorId(id);
        String username = request.username().trim();
        validarUsernameNormalizado(username);
        if (usuarioRepository.existsByUsernameIgnoreCaseAndEstadoRegistroAndIdNot(
                username, EstadoRegistro.ACTIVO, id)) {
            throw new ConflictoException("El username " + username + " ya está registrado");
        }
        log.info("Actualizando usuario {}", id);
        usuario.setUsername(username);

        usuario.setRoles(resolverRoles(request.roles()));

        // El password es opcional: solo se cambia si viene en la petición
        if (request.password() != null) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }

        usuario = usuarioRepository.save(usuario);
        return usuarioMapper.entityToResponse(usuario);
    }

    @Override
    public void eliminar(Long id) {
        Usuario usuario = buscarActivoPorId(id);
        String operador = SecurityContextHolder.getContext().getAuthentication().getName();
        if (usuario.getUsername().equalsIgnoreCase(operador)) {
            throw new ConflictoException("No puedes eliminar tu propio usuario");
        }
        if (usuario.getRoles().stream().anyMatch(rol -> "ROLE_ADMIN".equals(rol.getNombre()))) {
            throw new ConflictoException("No se permite eliminar cuentas con rol ADMIN");
        }
        log.info("Eliminando lógicamente usuario {}", id);
        usuario.setEstadoRegistro(EstadoRegistro.ELIMINADO);
        usuarioRepository.save(usuario);
    }

    /** Busca un usuario por username o lanza 404 si no existe. */
    private Usuario buscarActivoPorId(Long id) {
        return usuarioRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario activo: " + id));
    }

    private void validarUsernameNormalizado(String username) {
        if (username.length() < 5 || username.length() > 20
                || !username.matches("^[A-Za-z0-9._-]+$")) {
            throw new DatoInvalidoException("Username debe tener 5 a 20 caracteres y usar letras, números, punto, guion o guion bajo");
        }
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
